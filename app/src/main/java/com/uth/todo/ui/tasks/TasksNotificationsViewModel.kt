package com.uth.todo.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class NotificationType {
    SOON,
    OVERDUE,
    GREAT,
    REMINDER
}

data class NotificationItem(
    val id: Int,
    val title: String,
    val message: String,
    val timeLabel: String,
    val type: NotificationType,
    val unread: Boolean = true
)

data class TasksNotificationsUiState(
    val items: List<NotificationItem> = sampleNotifications()
) {
    val isEmpty: Boolean get() = items.isEmpty()
}

private fun sampleNotifications(): List<NotificationItem> = listOf(
    NotificationItem(
        id = 1,
        title = "Sắp đến hạn",
        message = "Ôn chương 3 - Cấu trúc dữ liệu lúc 14:00.",
        timeLabel = "13:45",
        type = NotificationType.SOON,
        unread = true
    ),
    NotificationItem(
        id = 2,
        title = "Đã quá hạn",
        message = "Bài đọc tham khảo môn Mạng máy tính chưa xong.",
        timeLabel = "10:10",
        type = NotificationType.OVERDUE,
        unread = true
    ),
    NotificationItem(
        id = 3,
        title = "Làm tốt lắm!",
        message = "Bạn đã xong 2 việc trong sáng nay.",
        timeLabel = "11:30",
        type = NotificationType.GREAT,
        unread = false
    ),
    NotificationItem(
        id = 4,
        title = "Nhắc việc",
        message = "Họp nhóm đồ án trong tuần này.",
        timeLabel = "Hôm qua",
        type = NotificationType.REMINDER,
        unread = false
    )
)

class TasksNotificationsViewModel : ViewModel() {
    private val _state = MutableStateFlow(TasksNotificationsUiState())
    val state: StateFlow<TasksNotificationsUiState> = _state.asStateFlow()

    private var clearJob: Job? = null

    init {
        scheduleAutoClear()
    }

    /** Sau 10 giây, đưa danh sách thông báo về rỗng để hiển thị emptyView theo yêu cầu MVVM */
    fun scheduleAutoClear() {
        clearJob?.cancel()
        clearJob = viewModelScope.launch {
            delay(10_000L)
            _state.update { it.copy(items = emptyList()) }
        }
    }

    fun markAllRead() {
        _state.update { s ->
            s.copy(items = s.items.map { it.copy(unread = false) })
        }
    }

    fun markRead(id: Int) {
        _state.update { s ->
            s.copy(items = s.items.map { if (it.id == id) it.copy(unread = false) else it })
        }
    }
}
