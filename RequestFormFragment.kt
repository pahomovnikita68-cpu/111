package ru.bmz.zayavki.ui.form

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import ru.bmz.zayavki.R
import ru.bmz.zayavki.databinding.FragmentFormBinding
import ru.bmz.zayavki.util.Rules

class RequestFormFragment : Fragment(R.layout.fragment_form) {
    private var _b: FragmentFormBinding? = null
    private val b get() = _b!!
    private val vm: RequestFormViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentFormBinding.bind(view)

        b.titleInput.setText(vm.title)
        b.descriptionInput.setText(vm.description)
        b.departmentInput.setText(vm.department)
        b.titleInput.doAfterTextChanged {
            vm.title = it?.toString().orEmpty()
            b.titleLayout.error = null
        }
        b.descriptionInput.doAfterTextChanged { vm.description = it?.toString().orEmpty() }
        b.departmentInput.doAfterTextChanged { vm.department = it?.toString().orEmpty() }

        b.categoryInput.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, Rules.CATEGORIES)
        )
        b.categoryInput.setText(Rules.CATEGORIES[vm.categoryIdx], false)
        b.categoryInput.setOnItemClickListener { _, _, pos, _ -> vm.categoryIdx = pos }

        b.priorityInput.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, Rules.PRIORITIES)
        )
        b.priorityInput.setText(Rules.PRIORITIES[vm.priorityIdx], false)
        b.priorityInput.setOnItemClickListener { _, _, pos, _ -> vm.priorityIdx = pos }

        b.btnSubmit.setOnClickListener {
            val error = vm.validate()
            if (error != null) {
                b.titleLayout.error = error
                return@setOnClickListener
            }
            b.btnSubmit.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                vm.save()
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
