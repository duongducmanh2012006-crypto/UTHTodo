package com.uth.todo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.uth.todo.data.AppAnalytics
import com.uth.todo.data.Todo
import com.uth.todo.data.TodoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class TodoViewModel(
    private val repo: TodoRepository = TodoRepository()
) : ViewModel() {

    private val _todos = MutableStateFlow<List<Todo>>(emptyList())
    val todos: StateFlow<List<Todo>> = _todos.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var job: Job? = null

    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid

    /** Gọi khi user đổi (đăng nhập/đăng xuất): hủy lắng nghe cũ, lắng nghe user mới */
    fun bind(uid: String?) {
        job?.cancel()
        _todos.value = emptyList()
        if (uid == null) return
        job = viewModelScope.launch {
            repo.observeTodos(uid)
                .catch {
                    AppAnalytics.recordError(it)
                    _error.value = "Lỗi tải dữ liệu: ${it.localizedMessage}"
                }
                .collect { _todos.value = it }
        }
    }

    fun add(title: String, category: String, time: String) = launchSafe { u ->
        repo.add(u, title, category, time)
        AppAnalytics.log("add_todo", "category" to category)
    }

    fun setDone(id: String, done: Boolean) = launchSafe { u ->
        repo.setDone(u, id, done)
        AppAnalytics.log(if (done) "complete_todo" else "uncomplete_todo")
    }

    fun delete(id: String) = launchSafe { u ->
        repo.delete(u, id)
        AppAnalytics.log("delete_todo")
    }

    fun clearError() { _error.value = null }

    private fun launchSafe(block: suspend (String) -> Unit) {
        val u = uid ?: return
        viewModelScope.launch {
            try {
                block(u)
            } catch (e: Exception) {
                AppAnalytics.recordError(e)
                _error.value = "Thao tác thất bại: ${e.localizedMessage}"
            }
        }
    }
}