package com.uth.todo.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.todo.data.Subtask
import com.uth.todo.data.TaskItem
import com.uth.todo.data.TaskRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface TasksDetailUiState {
    data object Loading : TasksDetailUiState
    data class Error(val message: String) : TasksDetailUiState
    data class Success(val task: TaskItem) : TasksDetailUiState
}

sealed interface TasksDetailEvent {
    data class Message(val text: String) : TasksDetailEvent
    data object Deleted : TasksDetailEvent
}

class TasksDetailViewModel(
    private val taskId: Int,
    private val repo: TaskRepository = TaskRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<TasksDetailUiState>(TasksDetailUiState.Loading)
    val state: StateFlow<TasksDetailUiState> = _state.asStateFlow()

    private val _events = Channel<TasksDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val current: TaskItem?
        get() = (_state.value as? TasksDetailUiState.Success)?.task

    init { load() }

    /** GET /mock/teach/tasks/{id}: mở khi bấm một việc */
    fun load() {
        _state.value = TasksDetailUiState.Loading
        viewModelScope.launch {
            repo.fetchTask(taskId)
                .onSuccess { _state.value = TasksDetailUiState.Success(it) }
                .onFailure { _state.value = TasksDetailUiState.Error(it.message ?: "Đã có lỗi") }
        }
    }

    // ===== PATCH: cập nhật ngay trên màn hình, gửi lên server, lỗi thì hoàn lại =====

    fun toggleDone() {
        val t = current ?: return
        save(t.copy(done = !t.done), mapOf("done" to !t.done))
    }

    fun editTask(title: String, note: String) {
        val t = current ?: return
        save(t.copy(title = title, note = note), mapOf("title" to title, "note" to note))
    }

    fun toggleSubtask(index: Int) {
        val t = current ?: return
        if (index !in t.subtasks.indices) return
        val list = t.subtasks.toMutableList()
        list[index] = list[index].copy(done = !list[index].done)
        saveSubtasks(t, list)
    }

    fun renameSubtask(index: Int, title: String) {
        val t = current ?: return
        if (index !in t.subtasks.indices) return
        val list = t.subtasks.toMutableList()
        list[index] = list[index].copy(title = title)
        saveSubtasks(t, list)
    }

    fun deleteSubtask(index: Int) {
        val t = current ?: return
        if (index !in t.subtasks.indices) return
        val list = t.subtasks.toMutableList()
        list.removeAt(index)
        saveSubtasks(t, list)
    }

    fun addSubtask(title: String) {
        val t = current ?: return
        saveSubtasks(t, t.subtasks + Subtask(id = 0, title = title, done = false))
    }

    private fun saveSubtasks(t: TaskItem, list: List<Subtask>) {
        val payload = list.map { mapOf("title" to it.title, "done" to it.done) }
        save(t.copy(subtasks = list), mapOf("subtasks" to payload))
    }

    private fun save(updated: TaskItem, fields: Map<String, Any>) {
        val old = current ?: return
        _state.value = TasksDetailUiState.Success(updated)
        viewModelScope.launch {
            repo.updateTask(updated, fields).onFailure {
                _state.value = TasksDetailUiState.Success(old)   // hoàn lại như cũ
                _events.send(TasksDetailEvent.Message(it.message ?: "Không lưu được thay đổi"))
            }
        }
    }

    // ===== DELETE =====

    fun deleteTask() {
        viewModelScope.launch {
            repo.deleteTask(taskId)
                .onSuccess { _events.send(TasksDetailEvent.Deleted) }
                .onFailure { _events.send(TasksDetailEvent.Message(it.message ?: "Không xóa được")) }
        }
    }
}