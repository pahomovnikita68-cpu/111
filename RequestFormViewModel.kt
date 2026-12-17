package ru.bmz.zayavki.ui.form

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import ru.bmz.zayavki.App
import ru.bmz.zayavki.data.Request
import ru.bmz.zayavki.util.Rules

class RequestFormViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as App).repo

    // Состояние формы хранится здесь и не теряется при повороте экрана
    var title = ""
    var description = ""
    var department = ""
    var categoryIdx = 0
    var priorityIdx = 1

    fun validate(): String? = Rules.validateTitle(title)

    suspend fun save(): Long = repo.create(
        Request(
            title = title.trim(),
            description = description.trim(),
            category = Rules.CATEGORIES[categoryIdx],
            priority = priorityIdx + 1,
            department = department.trim()
        )
    )
}
