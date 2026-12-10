package com.uth.todo.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.todo.data.TaskItem
import com.uth.todo.data.TaskRepository
import com.uth.todo.data.TaskStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TaskFilter(val label: String) {
    ALL("Tất cả"), STUDY("Học tập"), LIFE("Cuộc sống")
}

data class TasksListUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val all: List<TaskItem> = emptyList(),
    val query: String = "",
    val filter: TaskFilter = TaskFilter.ALL
) {
    /** Kết quả sau khi áp bộ lọc danh mục và ô tìm kiếm */
    val visible: List<TaskItem>
        get() {
            val q = query.trim()
            return all.filter { t ->
                val okCategory = when (filter) {
                    TaskFilter.ALL -> true
                    TaskFilter.STUDY -> t.category == "study"
                    TaskFilter.LIFE -> t.category == "life"
                }
                val okQuery = q.isEmpty() ||
                        t.title.contains(q, ignoreCase = true) ||
                        t.note.contains(q, ignoreCase = true)
                okCategory && okQuery
            }
        }

    /** CẦN LÀM: sắp theo ngày rồi giờ */
    val todo: List<TaskItem>
        get() = visible.filter { !it.done }.sortedWith(compareBy({ it.date }, { it.time }))

    /** ĐÃ XONG */
    val done: List<TaskItem>
        get() = visible.filter { it.done }
}

class TasksListViewModel(
    private val repo: TaskRepository = TaskRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(TasksListUiState())
    val state: StateFlow<TasksListUiState> = _state.asStateFlow()

    init {
        load()
        // Việc được thêm, sửa, xóa ở màn khác thì danh sách cập nhật theo
        viewModelScope.launch {
            TaskStore.tasks.filterNotNull().collect { list ->
                _state.update { if (!it.loading && it.error == null) it.copy(all = list) else it }
            }
        }
    }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            repo.fetchTasks()
                .onSuccess { list -> _state.update { it.copy(loading = false, all = list) } }
                .onFailure { e ->
                    _state.update { it.copy(loading = false, error = e.message ?: "Đã có lỗi") }
                }
        }
    }

    fun onQueryChange(q: String) = _state.update { it.copy(query = q) }

    fun onFilterChange(f: TaskFilter) = _state.update { it.copy(filter = f) }

    /** Mock API không lưu thay đổi nên chỉ cập nhật trong TaskStore */
    fun toggleDone(id: Int) {
        val task = TaskStore.tasks.value?.firstOrNull { it.id == id } ?: return
        TaskStore.upsert(task.copy(done = !task.done))
    }
}