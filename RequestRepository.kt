package ru.bmz.zayavki.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import ru.bmz.zayavki.util.Rules

class RequestRepository(private val db: AppDatabase) {

    fun observe(status: String?): Flow<List<Request>> = db.requestDao().observe(status)
    fun observeRequest(id: Long): Flow<Request?> = db.requestDao().observeById(id)
    fun observeStats(): Flow<List<StatusCount>> = db.requestDao().observeStats()
    fun observeHistory(id: Long): Flow<List<StatusHistory>> = db.historyDao().observe(id)
    fun observeComments(id: Long): Flow<List<Comment>> = db.commentDao().observe(id)

    suspend fun create(request: Request): Long = db.withTransaction {
        val id = db.requestDao().insert(request)
        db.historyDao().insert(StatusHistory(requestId = id, status = request.status))
        id
    }

    /** Возвращает текст ошибки или null, если статус изменён. Всё выполняется в одной транзакции. */
    suspend fun changeStatus(id: Long, to: String, comment: String): String? = db.withTransaction {
        val from = db.requestDao().getStatus(id)
        val hasComment = comment.isNotBlank()
        when {
            from == null -> "Заявка не найдена"
            !Rules.canChange(from, to, hasComment) ->
                if (from == Rules.NEW && to == Rules.DONE) {
                    "Чтобы сразу закрыть новую заявку, добавьте комментарий"
                } else {
                    "Такой переход статуса недопустим"
                }
            else -> {
                if (hasComment) db.commentDao().insert(Comment(requestId = id, text = comment.trim()))
                db.requestDao().updateStatus(id, to)
                db.historyDao().insert(StatusHistory(requestId = id, status = to))
                null
            }
        }
    }

    suspend fun addComment(id: Long, text: String) {
        if (text.isNotBlank()) db.commentDao().insert(Comment(requestId = id, text = text.trim()))
    }

    suspend fun delete(id: Long) = db.requestDao().delete(id)

    suspend fun clear() = db.requestDao().clear()

    suspend fun addDemo(count: Int) = db.withTransaction {
        val titles = listOf(
            "Не включается компьютер", "Не печатает принтер", "Нет доступа к сети",
            "Не запускается программа", "Замена картриджа", "Медленно работает ПК"
        )
        val now = System.currentTimeMillis()
        for (i in 1..count) {
            val status = when (i % 3) {
                0 -> Rules.NEW
                1 -> Rules.IN_WORK
                else -> Rules.DONE
            }
            val time = now - i * 60_000L
            val id = db.requestDao().insert(
                Request(
                    title = titles[i % titles.size] + " №" + i,
                    description = "Тестовая заявка №" + i,
                    category = Rules.CATEGORIES[i % Rules.CATEGORIES.size],
                    priority = i % 3 + 1,
                    department = "Цех " + (i % 5 + 1) + ", каб. " + (100 + i % 20),
                    status = status,
                    createdAt = time
                )
            )
            db.historyDao().insert(StatusHistory(requestId = id, status = status, changedAt = time))
        }
    }
}
