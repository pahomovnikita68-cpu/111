package ru.bmz.zayavki.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Rules {
    const val NEW = "Новая"
    const val IN_WORK = "В работе"
    const val DONE = "Выполнена"

    val CATEGORIES = listOf("Компьютер", "Принтер", "Сеть", "Программа", "Другое")
    val PRIORITIES = listOf("Низкий", "Средний", "Высокий")

    /** Допустимые переходы статусов. Из «Новая» сразу в «Выполнена» — только с комментарием. */
    fun canChange(from: String, to: String, hasComment: Boolean): Boolean = when {
        from == NEW && to == IN_WORK -> true
        from == IN_WORK && to == DONE -> true
        from == NEW && to == DONE -> hasComment
        else -> false
    }

    fun validateTitle(title: String): String? = when {
        title.isBlank() -> "Введите тему"
        title.length > 100 -> "Тема не длиннее 100 символов"
        else -> null
    }

    fun formatDate(ms: Long): String =
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru")).format(Date(ms))
}
