package com.uth.todo.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.todo.data.NewTask
import com.uth.todo.data.TaskRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TaskGroup(val label: String, val api: String) {
    STUDY("Học tập", "study"),
    LIFE("Cuộc sống", "life")
}

/** offsetDays: lệch bao nhiêu ngày so với "hôm nay" */
enum class DayOption(val label: String, val offsetDays: Long) {
    TODAY("Hôm nay", 0),
    TOMORROW("Ngày mai", 1),
    THIS_WEEK("Tuần này", 3)
}

enum class TaskPriority(val label: String, val api: String) {
    LOW("Thấp", "low"),
    MEDIUM("Vừa", "medium"),
    HIGH("Cao", "high")
}

/** Toàn bộ trạng thái của form: View chỉ việc vẽ lại theo state này */
data class TasksAddUiState(
    val title: String = "",
    val note: String = "",
    val group: TaskGroup = TaskGroup.STUDY,
    val day: DayOption = DayOption.TODAY,
    val hour: Int = 19,
    val minute: Int = 0,
    val remind: Boolean = true,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val saving: Boolean = false
) {
    /** Nút Lưu chỉ bật khi đã nhập tên và không đang lưu */
    val canSave: Boolean get() = title.isNotBlank() && !saving
    val timeText: String get() = "%02d:%02d".format(hour, minute)
}

sealed interface TasksAddEvent {
    data class Message(val text: String) : TasksAddEvent
    data object Saved : TasksAddEvent
}

class TasksAddViewModel(
    private val repo: TaskRepository = TaskRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(TasksAddUiState())
    val state: StateFlow<TasksAddUiState> = _state.asStateFlow()

    private val _events = Channel<TasksAddEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onTitle(v: String) = _state.update { it.copy(title = v) }
    fun onNote(v: String) = _state.update { it.copy(note = v) }
    fun onGroup(v: TaskGroup) = _state.update { it.copy(group = v) }
    fun onDay(v: DayOption) = _state.update { it.copy(day = v) }
    fun onTime(h: Int, m: Int) = _state.update { it.copy(hour = h, minute = m) }
    fun onRemind(v: Boolean) = _state.update { it.copy(remind = v) }
    fun onPriority(v: TaskPriority) = _state.update { it.copy(priority = v) }

    /** Lưu công việc: gọi POST, thành công thì báo màn hình đóng lại */
    fun save() {
        val s = _state.value
        if (!s.canSave) return

        _state.update { it.copy(saving = true) }
        val date = DemoClock.today().plusDays(s.day.offsetDays).toString()

        viewModelScope.launch {
            repo.createTask(
                NewTask(
                    title = s.title.trim(),
                    note = s.note.trim(),
                    category = s.group.api,
                    date = date,
                    time = s.timeText,
                    remind = s.remind,
                    priority = s.priority.api
                )
            )
                .onSuccess { _events.send(TasksAddEvent.Saved) }
                .onFailure { _events.send(TasksAddEvent.Message(it.message ?: "Không lưu được công việc")) }
            _state.update { it.copy(saving = false) }
        }
    }
}