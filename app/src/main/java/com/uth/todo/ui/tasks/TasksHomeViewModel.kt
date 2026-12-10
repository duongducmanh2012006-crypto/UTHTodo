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
import kotlinx.coroutines.launch

sealed interface TasksHomeUiState {
    data object Loading : TasksHomeUiState
    data class Error(val message: String) : TasksHomeUiState
    data class Success(val tasks: List<TaskItem>) : TasksHomeUiState
}

class TasksHomeViewModel(
    private val repo: TaskRepository = TaskRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<TasksHomeUiState>(TasksHomeUiState.Loading)
    val state: StateFlow<TasksHomeUiState> = _state.asStateFlow()

    init {
        load()
        // Việc được thêm, sửa, xóa ở màn khác thì màn này cập nhật theo
        viewModelScope.launch {
            TaskStore.tasks.filterNotNull().collect { list ->
                if (_state.value is TasksHomeUiState.Success) {
                    _state.value = TasksHomeUiState.Success(list)
                }
            }
        }
    }

    /** Gọi API lần đầu (dùng cho cả nút "Thử lại") */
    fun load() {
        _state.value = TasksHomeUiState.Loading
        viewModelScope.launch {
            repo.fetchTasks()
                .onSuccess { _state.value = TasksHomeUiState.Success(it) }
                .onFailure { _state.value = TasksHomeUiState.Error(it.message ?: "Đã có lỗi") }
        }
    }

    /** Mock API không lưu thay đổi nên chỉ cập nhật trong TaskStore */
    fun toggleDone(id: Int) {
        val task = TaskStore.tasks.value?.firstOrNull { it.id == id } ?: return
        TaskStore.upsert(task.copy(done = !task.done))
    }
}