package com.uth.todo.ui.tasks

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.uth.todo.data.TaskItem

private val Danger = Color(0xFFD93025)

@Composable
fun TasksDetailScreen(
    taskId: Int,
    backLabel: String = "Trang chủ",
    onBack: () -> Unit,
    onDeleted: () -> Unit
) {
    // Mỗi việc có một ViewModel riêng (key theo id)
    val vm: TasksDetailViewModel = viewModel(
        key = "task_detail_$taskId",
        factory = viewModelFactory { initializer { TasksDetailViewModel(taskId) } }
    )
    val state by vm.state.collectAsState()
    val context = LocalContext.current

    var showEdit by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var renameIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(vm) {
        vm.events.collect { e ->
            when (e) {
                is TasksDetailEvent.Message ->
                    Toast.makeText(context, e.text, Toast.LENGTH_SHORT).show()

                TasksDetailEvent.Deleted -> {
                    Toast.makeText(context, "Đã xóa công việc", Toast.LENGTH_SHORT).show()
                    onDeleted()
                }
            }
        }
    }

    val task = (state as? TasksDetailUiState.Success)?.task

    Scaffold(containerColor = TaskBg) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Thanh trên: ‹ Trang chủ ... Sửa
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TaskBlue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(backLabel, color = TaskBlue)
                }
                Spacer(Modifier.weight(1f))
                if (task != null) {
                    TextButton(onClick = { showEdit = true }) {
                        Text("Sửa", color = TaskBlue, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (val s = state) {
                    TasksDetailUiState.Loading ->
                        CircularProgressIndicator(Modifier.align(Alignment.Center))

                    is TasksDetailUiState.Error ->
                        TasksErrorView(s.message, onRetry = vm::load, modifier = Modifier.align(Alignment.Center))

                    is TasksDetailUiState.Success ->
                        DetailContent(
                            task = s.task,
                            onToggleDone = vm::toggleDone,
                            onToggleSub = vm::toggleSubtask,
                            onRenameSub = { renameIndex = it },
                            onDeleteSub = vm::deleteSubtask,
                            onAddSub = vm::addSubtask,
                            onDeleteTask = { confirmDelete = true }
                        )
                }
            }
        }
    }

    // ===== Các hộp thoại =====
    if (showEdit && task != null) {
        EditTaskDialog(
            initialTitle = task.title,
            initialNote = task.note,
            onDismiss = { showEdit = false },
            onSave = { t, n ->
                vm.editTask(t, n)
                showEdit = false
            }
        )
    }

    val idx = renameIndex
    if (idx != null && task != null && idx in task.subtasks.indices) {
        TextInputDialog(
            title = "Sửa việc nhỏ",
            initial = task.subtasks[idx].title,
            onDismiss = { renameIndex = null },
            onConfirm = {
                vm.renameSubtask(idx, it)
                renameIndex = null
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Xóa công việc?") },
            text = { Text("Công việc này sẽ bị xóa. Bạn có chắc không?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.deleteTask()
                }) { Text("Xóa", color = Danger) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Hủy") } }
        )
    }
}

@Composable
private fun DetailContent(
    task: TaskItem,
    onToggleDone: () -> Unit,
    onToggleSub: (Int) -> Unit,
    onRenameSub: (Int) -> Unit,
    onDeleteSub: (Int) -> Unit,
    onAddSub: (String) -> Unit,
    onDeleteTask: () -> Unit
) {
    val doneSub = task.subtasks.count { it.done }
    val totalSub = task.subtasks.size
    val progress = if (totalSub == 0) 0f else doneSub / totalSub.toFloat()
    val study = task.category == "study"

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        // Nhãn danh mục + ưu tiên
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Badge(
                if (study) "Học tập" else "Cuộc sống",
                if (study) TaskBlue else Color(0xFFD9822B),
                if (study) Color(0xFFE8EDFF) else Color(0xFFFFF0DC)
            )
            Badge(priorityLabel(task.priority), Color(0xFF4B5563), Color(0xFFE9EAEF))
        }

        Spacer(Modifier.height(12.dp))
        Text(task.title, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(16.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                InfoRow(Icons.Default.DateRange, "Hạn chót", relativeDateLabel(task.date, task.time))
                HorizontalDivider(color = Color(0xFFEDEEF3))
                InfoRow(
                    Icons.Default.Notifications, "Nhắc nhở",
                    if (task.remind) "Trước 15 phút" else "Không nhắc"
                )
            }
        }

        // Ghi chú
        Spacer(Modifier.height(20.dp))
        Text("Ghi chú", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
        Spacer(Modifier.height(8.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                task.note.ifBlank { "Chưa có ghi chú" },
                color = if (task.note.isBlank()) Color.Gray else Color.Unspecified,
                modifier = Modifier.padding(16.dp)
            )
        }

        // Việc nhỏ
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Việc nhỏ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
            Spacer(Modifier.weight(1f))
            Text("$doneSub/$totalSub", fontSize = 13.sp, color = Color.Gray)
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = TaskBlue,
            trackColor = Color(0xFFE3E6EE),
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.height(8.dp))
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                task.subtasks.forEachIndexed { index, sub ->
                    SubtaskRow(
                        title = sub.title,
                        done = sub.done,
                        onToggle = { onToggleSub(index) },
                        onEdit = { onRenameSub(index) },
                        onDelete = { onDeleteSub(index) }
                    )
                    HorizontalDivider(color = Color(0xFFEDEEF3))
                }
                AddSubtaskRow(onAddSub)
            }
        }

        // Hai nút dưới
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onToggleDone,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TaskBlue)
        ) {
            Text(
                if (task.done) "Đánh dấu chưa xong" else "Đánh dấu hoàn thành",
                fontWeight = FontWeight.SemiBold
            )
        }
        TextButton(onClick = onDeleteTask, modifier = Modifier.fillMaxWidth()) {
            Text("Xóa công việc", color = Danger)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = Color(0xFF4B5563))
        Spacer(Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Badge(text: String, textColor: Color, bg: Color) {
    Text(
        text, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = textColor,
        modifier = Modifier
            .background(bg, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

private fun priorityLabel(priority: String): String = when (priority.lowercase()) {
    "high", "urgent" -> "Ưu tiên cao"
    "low" -> "Ưu tiên thấp"
    else -> "Ưu tiên vừa"
}

@Composable
private fun SubtaskRow(
    title: String,
    done: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = done, onCheckedChange = { onToggle() })
        Text(
            title,
            modifier = Modifier.weight(1f),
            textDecoration = if (done) TextDecoration.LineThrough else null,
            color = if (done) Color.Gray else Color.Unspecified
        )
        IconButton(onClick = onEdit) {
            Icon(Icons.Default.Edit, "Sửa", tint = Color.Gray, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, "Xóa", tint = Danger, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun AddSubtaskRow(onAdd: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Row(Modifier.fillMaxWidth().padding(end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Default.Add, null, tint = Color.Gray,
            modifier = Modifier.padding(start = 14.dp).size(20.dp)
        )
        TextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text("Thêm việc nhỏ") },
            singleLine = true,
            modifier = Modifier.weight(1f),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
        TextButton(
            enabled = text.isNotBlank(),
            onClick = {
                onAdd(text.trim())
                text = ""
            }
        ) { Text("Thêm", color = TaskBlue) }
    }
}

@Composable
private fun TextInputDialog(
    title: String,
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true) },
        confirmButton = {
            TextButton(enabled = text.isNotBlank(), onClick = { onConfirm(text.trim()) }) { Text("Lưu") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}

@Composable
private fun EditTaskDialog(
    initialTitle: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var note by remember { mutableStateOf(initialNote) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sửa công việc") },
        text = {
            Column {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Tên công việc") }, singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note, onValueChange = { note = it },
                    label = { Text("Ghi chú") }, minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(enabled = title.isNotBlank(), onClick = { onSave(title.trim(), note.trim()) }) {
                Text("Lưu")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}