package ru.bmz.zayavki.ui.list

import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.MenuProvider
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import ru.bmz.zayavki.R
import ru.bmz.zayavki.databinding.FragmentListBinding
import ru.bmz.zayavki.util.Rules

class RequestListFragment : Fragment(R.layout.fragment_list) {
    private var _b: FragmentListBinding? = null
    private val b get() = _b!!
    private val vm: RequestListViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentListBinding.bind(view)

        val adapter = RequestAdapter { r ->
            findNavController().navigate(R.id.detailFragment, bundleOf("requestId" to r.id))
        }
        b.recycler.layoutManager = LinearLayoutManager(requireContext())
        b.recycler.adapter = adapter
        b.fab.setOnClickListener { findNavController().navigate(R.id.formFragment) }

        // Восстановление состояния фильтра и поиска из ViewModel (например, после поворота экрана)
        b.searchInput.setText(vm.query.value)
        b.chipGroup.check(
            when (vm.statusFilter.value) {
                Rules.NEW -> R.id.chip_new
                Rules.IN_WORK -> R.id.chip_work
                Rules.DONE -> R.id.chip_done
                else -> R.id.chip_all
            }
        )
        b.searchInput.doAfterTextChanged { vm.query.value = it?.toString().orEmpty() }
        b.chipGroup.setOnCheckedStateChangeListener { _, ids ->
            vm.statusFilter.value = when (ids.firstOrNull()) {
                R.id.chip_new -> Rules.NEW
                R.id.chip_work -> Rules.IN_WORK
                R.id.chip_done -> Rules.DONE
                else -> null
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.items.collect { list ->
                    adapter.submitList(list)
                    b.empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_list, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean = when (menuItem.itemId) {
                R.id.action_stats -> {
                    findNavController().navigate(R.id.statsFragment)
                    true
                }
                R.id.action_settings -> {
                    findNavController().navigate(R.id.settingsFragment)
                    true
                }
                else -> false
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
