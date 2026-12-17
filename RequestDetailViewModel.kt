package ru.bmz.zayavki.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import ru.bmz.zayavki.App
import ru.bmz.zayavki.data.Comment
import ru.bmz.zayavki.data.Request
import ru.bmz.zayavki.data.StatusHistory

@OptIn(ExperimentalCoroutinesApi::class)
class RequestDetailViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as App).repo
    private val idFlow = MutableStateFlow<Long?>(null)

    fun setId(id: Long) {
        idFlow.value = id
    }

    val request: Flow<Request?> = idFlow.filterNotNull().flatMapLatest { repo.observeRequest(it) }
    val history: Flow<List<StatusHistory>> = idFlow.filterNotNull().flatMapLatest { repo.observeHistory(it) }
    val comments: Flow<List<Comment>> = idFlow.filterNotNull().flatMapLatest { repo.observeComments(it) }

    suspend fun changeStatus(to: String, comment: String): String? {
        val id = idFlow.value ?: return "Заявка не найдена"
        return repo.changeStatus(id, to, comment)
    }

    fun addComment(text: String) {
        val id = idFlow.value ?: return
        viewModelScope.launch { repo.addComment(id, text) }
    }

    fun delete() {
        val id = idFlow.value ?: return
        viewModelScope.launch { repo.delete(id) }
    }
}
