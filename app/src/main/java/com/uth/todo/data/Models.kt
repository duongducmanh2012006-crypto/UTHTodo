package com.uth.todo.data

// DTO: đúng như JSON trả về, mọi trường cho phép null để không crash khi thiếu
data class SubtaskDto(
    val id: Int? = null,
    val title: String? = null,
    val done: Boolean? = null
)

data class TaskDto(
    val id: Int? = null,
    val title: String? = null,
    val note: String? = null,
    val category: String? = null,
    val date: String? = null,
    val time: String? = null,
    val priority: String? = null,
    val remind: Boolean? = null,
    val done: Boolean? = null,
    val subtasks: List<SubtaskDto>? = null
)

// Model dùng trong app: không null, dễ dùng
data class Subtask(val id: Int, val title: String, val done: Boolean)

data class TaskItem(
    val id: Int,
    val title: String,
    val note: String,
    val category: String,   // "study" hoặc "life"
    val date: String,
    val time: String,
    val priority: String,
    val remind: Boolean,
    val done: Boolean,
    val subtasks: List<Subtask>
)

fun TaskDto.toDomain() = TaskItem(
    id = id ?: 0,
    title = title.orEmpty(),
    note = note.orEmpty(),
    category = category ?: "life",
    date = date.orEmpty(),
    time = time.orEmpty(),
    priority = priority ?: "medium",
    remind = remind ?: false,
    done = done ?: false,
    subtasks = subtasks.orEmpty().map { Subtask(it.id ?: 0, it.title.orEmpty(), it.done ?: false) }
)