package ru.bmz.zayavki.ui.stats

import android.app.Application
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import ru.bmz.zayavki.App
import ru.bmz.zayavki.R
import ru.bmz.zayavki.databinding.FragmentStatsBinding
import ru.bmz.zayavki.util.Rules

class StatsViewModel(app: Application) : AndroidViewModel(app) {
    val counts: Flow<Map<String, Int>> =
        (app as App).repo.observeStats().map { list -> list.associate { it.status to it.count } }
}

class StatsFragment : Fragment(R.layout.fragment_stats) {
    private var _b: FragmentStatsBinding? = null
    private val b get() = _b!!
    private val vm: StatsViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentStatsBinding.bind(view)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.counts.collect { m ->
                    val n = m[Rules.NEW] ?: 0
                    val w = m[Rules.IN_WORK] ?: 0
                    val d = m[Rules.DONE] ?: 0
                    b.tvNew.text = "Новые: $n"
                    b.tvWork.text = "В работе: $w"
                    b.tvDone.text = "Выполнены: $d"
                    b.tvTotal.text = "Всего заявок: ${n + w + d}"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
