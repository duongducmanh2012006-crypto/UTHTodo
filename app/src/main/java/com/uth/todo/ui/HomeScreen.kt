package com.uth.todo.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF3B5BDB)

fun initialsOf(name: String?): String =
    name?.trim()?.split(" ")?.filter { it.isNotBlank() }
        ?.takeLast(2)?.joinToString("") { it.first().uppercase() }
        ?.ifEmpty { null } ?: "K"

@Composable
fun HomeScreen(vm: AuthViewModel, todoVm: TodoViewModel, onOpenProfile: () -> Unit) {
    val context = LocalContext.current
    val user by vm.user.collectAsState()
    val todos by todoVm.todos.collectAsState()
    val error by todoVm.error.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    // Mỗi khi user đổi thì nghe lại dữ liệu của user đó
    LaunchedEffect(user?.uid) { todoVm.bind(user?.uid) }

    // Có lỗi thì báo Toast
    LaunchedEffect(error) {
        error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            todoVm.clearError()
        }
    }

    val name = user?.displayName?.takeIf { it.isNotBlank() } ?: "Khách"
    val firstName = name.split(" ").last()
    val total = todos.size
    val done = todos.count { it.done }
    val progress = if (total == 0) 0f else done / total.toFloat()
    val percent = (progress * 100).toInt()
    val cheer = when {
        total == 0 -> "Hãy thêm việc đầu tiên nào!"
        done == total -> "Tuyệt vời, bạn đã xong hết!"
        progress >= 0.5f -> "Đã hơn nửa chặng, cố lên!"
        else -> "Cùng bắt đầu thôi!"
    }

    Scaffold(
        containerColor = Color(0xFFF5F6FA),
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = Blue) {
                Icon(Icons.Default.Add, "Thêm việc", tint = Color.White)
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).background(Color(0xFFDDE4FF), CircleShape)
                        .clickable { onOpenProfile() },
                    contentAlignment = Alignment.Center
                ) { Text(initialsOf(user?.displayName), color = Blue, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Hôm nay", fontSize = 12.sp, color = Color.Gray)
                    Text("Chào $firstName!", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Thẻ tiến độ
            Card(
                colors = CardDefaults.cardColors(containerColor = Blue),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Tiến độ hôm nay", color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                        Text("$done/$total việc", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text(cheer, color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                    }
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress },
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = .3f),
                            modifier = Modifier.size(56.dp)
                        )
                        Text("$percent%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 2 thẻ danh mục
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("Học tập", "Cuộc sống").forEach { cat ->
                    val left = todos.count { it.category == cat && !it.done }
                    Card(
                        Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(cat, fontWeight = FontWeight.SemiBold)
                            Text("$left việc còn lại", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Việc hôm nay", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))

            if (todos.isEmpty()) {
                Text("Chưa có công việc nào. Bấm nút + để thêm.", color = Color.Gray, fontSize = 13.sp)
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(todos, key = { it.id }) { todo ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = todo.done,
                                onCheckedChange = { todoVm.setDone(todo.id, it) }
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    todo.title,
                                    fontWeight = FontWeight.Medium,
                                    textDecoration = if (todo.done) TextDecoration.LineThrough else null,
                                    color = if (todo.done) Color.Gray else Color.Unspecified
                                )
                                val sub = if (todo.time.isBlank()) todo.category else "${todo.category} • ${todo.time}"
                                Text(sub, fontSize = 12.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { todoVm.delete(todo.id) }) {
                                Icon(Icons.Default.Delete, "Xóa", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddTodoDialog(
            onDismiss = { showDialog = false },
            onAdd = { title, category, time ->
                todoVm.add(title, category, time)
                showDialog = false
            }
        )
    }
}

@Composable
private fun AddTodoDialog(onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Học tập") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm công việc") },
        text = {
            Column {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Tên công việc") }, singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = time, onValueChange = { time = it },
                    label = { Text("Giờ (ví dụ 14:00)") }, singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Học tập", "Cuộc sống").forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = { onAdd(title.trim(), category, time.trim()) }
            ) { Text("Thêm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}