package ru.bmz.zayavki.ui.detail

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.bmz.zayavki.R
import ru.bmz.zayavki.data.Request
import ru.bmz.zayavki.databinding.FragmentDetailBinding
import ru.bmz.zayavki.util.Prefs
import ru.bmz.zayavki.util.Rules

class RequestDetailFragment : Fragment(R.layout.fragment_detail) {
    private var _b: FragmentDetailBinding? = null
    private val b get() = _b!!
    private val vm: RequestDetailViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentDetailBinding.bind(view)
        vm.setId(requireArguments().getLong("requestId"))

        val executor = Prefs.isExecutor(requireContext())
        b.executorPanel.visibility = if (executor) View.VISIBLE else View.GONE

        b.btnInWork.setOnClickListener { change(Rules.IN_WORK) }
        b.btnDone.setOnClickListener { change(Rules.DONE) }
        b.btnComment.setOnClickListener {
            val text = b.commentInput.text?.toString().orEmpty()
            if (text.isBlank()) {
                Toast.makeText(requireContext(), "Введите комментарий", Toast.LENGTH_SHORT).show()
            } else {
                vm.addComment(text)
                b.commentInput.text?.clear()
            }
        }
        b.btnDelete.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Удалить заявку?")
                .setMessage("Действие нельзя отменить.")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить") { _, _ -> vm.delete() }
                .show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.request.collect { r ->
                        if (r == null) findNavController().popBackStack() else render(r)
                    }
                }
                launch {
                    vm.history.collect { list ->
                        b.tvHistory.text = list.joinToString("\n") {
                            Rules.formatDate(it.changedAt) + " — " + it.status
                        }
                    }
                }
                launch {
                    vm.comments.collect { list ->
                        b.tvComments.text = if (list.isEmpty()) {
                            "Комментариев нет"
                        } else {
                            list.joinToString("\n\n") { Rules.formatDate(it.createdAt) + "\n" + it.text }
                        }
                    }
                }
            }
        }
    }

    private fun render(r: Request) {
        b.tvTitle.text = r.title
        b.tvMeta.text = "Статус: " + r.status +
            "\nПриоритет: " + Rules.PRIORITIES[(r.priority - 1).coerceIn(0, 2)] +
            "\nКатегория: " + r.category +
            "\nПодразделение: " + r.department +
            "\nСоздана: " + Rules.formatDate(r.createdAt)
        b.tvDescription.text = r.description.ifBlank { "Описание не указано" }
        b.btnInWork.isEnabled = r.status == Rules.NEW
        b.btnDone.isEnabled = r.status != Rules.DONE
    }

    private fun change(to: String) {
        val comment = b.commentInput.text?.toString().orEmpty()
        viewLifecycleOwner.lifecycleScope.launch {
            val error = vm.changeStatus(to, comment)
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            } else {
                b.commentInput.text?.clear()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
