package com.uth.todo.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import retrofit2.HttpException
import java.io.IOException

/**
 * Kho dữ liệu dùng chung cho mọi màn hình.
 * Mock API không lưu thay đổi, nên mọi thêm, sửa, xóa thành công đều được ghi vào đây
 * để Trang chủ, Danh sách, Chi tiết luôn thấy cùng một dữ liệu.
 */
object TaskStore {
    private val _tasks = MutableStateFlow<List<TaskItem>?>(null)
    val tasks: StateFlow<List<TaskItem>?> = _tasks.asStateFlow()

    fun set(list: List<TaskItem>) {
        _tasks.value = list
    }

    fun upsert(task: TaskItem) = _tasks.update { cur ->
        when {
            cur == null -> null
            cur.any { it.id == task.id } -> cur.map { if (it.id == task.id) task else it }
            else -> cur + task
        }
    }

    fun remove(id: Int) = _tasks.update { cur -> cur?.filter { it.id != id } }

    fun nextId(): Int = (_tasks.value?.maxOfOrNull { it.id } ?: 0) + 1
}

/** Dữ liệu từ form "Việc mới" */
data class NewTask(
    val title: String,
    val note: String,
    val category: String,   // "study" hoặc "life"
    val date: String,       // yyyy-MM-dd
    val time: String,       // HH:mm
    val remind: Boolean,
    val priority: String    // "low", "medium", "high"
)

class TaskRepository(private val api: TaskApi = ApiClient.taskApi) {

    /** Lần đầu gọi API, các lần sau dùng dữ liệu đã có trong TaskStore */
    suspend fun fetchTasks(): Result<List<TaskItem>> {
        TaskStore.tasks.value?.let { return Result.success(it) }
        return safeCall { api.getTasks().map { it.toDomain() } }
            .onSuccess { TaskStore.set(it) }
    }

    /** GET /mock/teach/tasks/{id}: ưu tiên bản trong TaskStore vì mock luôn trả cùng một mẫu */
    suspend fun fetchTask(id: Int): Result<TaskItem> =
        safeCall { api.getTask(id).toDomain() }.map { remote ->
            TaskStore.tasks.value?.firstOrNull { it.id == id } ?: remote
        }

    /** POST /mock/teach/tasks */
    suspend fun createTask(draft: NewTask): Result<TaskItem> = safeCall {
        val body: Map<String, Any> = mapOf(
            "title" to draft.title,
            "note" to draft.note,
            "category" to draft.category,
            "date" to draft.date,
            "time" to draft.time,
            "priority" to draft.priority,
            "remind" to draft.remind,
            "done" to false,
            "subtasks" to emptyList<Any>()
        )
        val res = api.createTask(body)
        if (!res.isSuccessful) throw HttpException(res)

        val item = TaskItem(
            id = TaskStore.nextId(),
            title = draft.title,
            note = draft.note,
            category = draft.category,
            date = draft.date,
            time = draft.time,
            priority = draft.priority,
            remind = draft.remind,
            done = false,
            subtasks = emptyList()
        )
        TaskStore.upsert(item)
        item
    }

    /** PATCH /mock/teach/tasks/{id}: thành công thì ghi bản mới vào TaskStore */
    suspend fun updateTask(updated: TaskItem, fields: Map<String, Any>): Result<Unit> =
        safeCall<Unit> {
            val res = api.patchTask(updated.id, fields)
            if (!res.isSuccessful) throw HttpException(res)
            TaskStore.upsert(updated)
        }

    /** DELETE /mock/teach/tasks/{id} */
    suspend fun deleteTask(id: Int): Result<Unit> =
        safeCall<Unit> {
            val res = api.deleteTask(id)
            if (!res.isSuccessful) throw HttpException(res)
            TaskStore.remove(id)
        }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(Exception("Lỗi máy chủ (mã ${e.code()}). Vui lòng thử lại."))
    } catch (e: IOException) {
        Result.failure(Exception("Không có kết nối mạng hoặc quá thời gian chờ."))
    } catch (e: Exception) {
        Result.failure(Exception("Đã có lỗi: ${e.localizedMessage}"))
    }
}