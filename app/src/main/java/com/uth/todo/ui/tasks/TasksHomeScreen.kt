package com.uth.todo.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uth.todo.data.TaskItem

@Composable
fun TasksHomeScreen(
    vm: TasksHomeViewModel = viewModel(),
    onAddClick: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    onTaskClick: (Int) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val state by vm.state.collectAsState()

    Scaffold(
        containerColor = TaskBg,
        bottomBar = { TasksBottomBar(TasksDest.HOME, onNavigate, onAddClick) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (val s = state) {
                TasksHomeUiState.Loading ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                is TasksHomeUiState.Error ->
                    TasksErrorView(s.message, onRetry = vm::load, modifier = Modifier.align(Alignment.Center))

                is TasksHomeUiState.Success ->
                    HomeContent(
                        allTasks = s.tasks,
                        onToggle = vm::toggleDone,
                        onTaskClick = onTaskClick,
                        onSeeAllClick = { onNavigate(TasksDest.LIST) },
                        onProfileClick = onProfileClick,
                        onNotificationsClick = onNotificationsClick
                    )
            }
        }
    }
}

@Composable
private fun HomeContent(
    allTasks: List<TaskItem>,
    onToggle: (Int) -> Unit,
    onTaskClick: (Int) -> Unit,
    onSeeAllClick: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    // Tiến độ và "Việc hôm nay": chỉ tính việc của hôm nay
    val todayIso = DemoClock.today().toString()
    val tasks = allTasks.filter { it.date == todayIso }

    val total = tasks.size
    val done = tasks.count { it.done }
    val progress = if (total == 0) 0f else done / total.toFloat()
    val percent = (progress * 100).toInt()

    // Hai thẻ danh mục: đếm trên toàn bộ việc chưa xong
    val studyLeft = allTasks.count { it.category == "study" && !it.done }
    val lifeLeft = allTasks.count { it.category == "life" && !it.done }

    val cheer = when {
        total == 0 -> "Hôm nay chưa có việc nào"
        done == total -> "Tuyệt vời, bạn đã xong hết!"
        progress >= 0.5f -> "Đã hơn nửa chặng, cố lên!"
        else -> "Cùng bắt đầu thôi!"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(44.dp)
                        .background(Color(0xFFDDE4FF), CircleShape)
                        .clickable(onClick = onProfileClick),
                    contentAlignment = Alignment.Center
                ) { Text("K", color = TaskBlue, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(formatDateVi(todayIso), fontSize = 12.sp, color = Color.Gray)
                    Text("Chào bạn!", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onNotificationsClick) {
                    Icon(Icons.Default.Notifications, "Thông báo", tint = Color.Gray)
                }
            }
        }

        // Thẻ tiến độ
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TaskBlue),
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
        }

        // 2 thẻ danh mục
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CategoryCard("Học tập", studyLeft, Modifier.weight(1f))
                CategoryCard("Cuộc sống", lifeLeft, Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Việc hôm nay", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    "Xem tất cả",
                    color = TaskBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(onClick = onSeeAllClick)
                )
            }
        }

        if (tasks.isEmpty()) {
            item { Text("Hôm nay chưa có công việc nào.", color = Color.Gray, fontSize = 13.sp) }
        }

        items(tasks, key = { it.id }) { task ->
            TaskRow(task, onToggle = onToggle, onClick = { onTaskClick(task.id) })
        }
    }
}

@Composable
private fun CategoryCard(label: String, left: Int, modifier: Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(label, fontWeight = FontWeight.SemiBold)
            Text("$left việc còn lại", fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun TaskRow(task: TaskItem, onToggle: (Int) -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundCheck(task.done) { onToggle(task.id) }
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (task.done) TextDecoration.LineThrough else null,
                    color = if (task.done) Color.Gray else Color.Unspecified
                )
                val label = if (task.category == "study") "Học tập" else "Cuộc sống"
                val sub = if (task.time.isBlank()) label else "$label • ${task.time}"
                Text(sub, fontSize = 12.sp, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFFB8BDC7))
        }
    }
}