package ru.bmz.zayavki.ui.settings

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.bmz.zayavki.App
import ru.bmz.zayavki.R
import ru.bmz.zayavki.databinding.FragmentSettingsBinding
import ru.bmz.zayavki.util.Prefs

class SettingsFragment : Fragment(R.layout.fragment_settings) {
    private var _b: FragmentSettingsBinding? = null
    private val b get() = _b!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentSettingsBinding.bind(view)
        val ctx = requireContext()
        val repo = (ctx.applicationContext as App).repo

        b.roleGroup.check(if (Prefs.isExecutor(ctx)) R.id.radio_executor else R.id.radio_employee)
        b.roleGroup.setOnCheckedChangeListener { _, id ->
            Prefs.setExecutor(ctx, id == R.id.radio_executor)
        }

        b.btnDemo.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                repo.addDemo(500)
                Toast.makeText(ctx, "Добавлено 500 заявок", Toast.LENGTH_SHORT).show()
            }
        }
        b.btnClear.setOnClickListener {
            MaterialAlertDialogBuilder(ctx)
                .setTitle("Очистить данные?")
                .setMessage("Все заявки будут удалены.")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Очистить") { _, _ ->
                    viewLifecycleOwner.lifecycleScope.launch { repo.clear() }
                }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
