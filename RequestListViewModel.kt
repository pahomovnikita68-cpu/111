package ru.bmz.zayavki.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import ru.bmz.zayavki.App
import ru.bmz.zayavki.data.Request

@OptIn(ExperimentalCoroutinesApi::class)
class RequestListViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as App).repo

    val statusFilter = MutableStateFlow<String?>(null)
    val query = MutableStateFlow("")

    val items: StateFlow<List<Request>> = combine(
        statusFilter.flatMapLatest { repo.observe(it) },
        query
    ) { list, q ->
        val s = q.trim().lowercase()
        if (s.isEmpty()) list else list.filter { it.title.lowercase().contains(s) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
