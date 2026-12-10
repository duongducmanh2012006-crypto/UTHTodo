package com.uth.todo.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uth.todo.data.TaskItem

/** Các giá trị priority được coi là "Gấp". Nếu JSON thật dùng chữ khác thì thêm vào đây. */
private val URGENT_PRIORITIES = setOf("high", "urgent")

@Composable
fun TasksListScreen(
    vm: TasksListViewModel = viewModel(),
    onNavigate: (String) -> Unit = {},
    onAddClick: () -> Unit = {},
    onTaskClick: (Int) -> Unit = {}
) {
    val s = vm.state.collectAsState().value
    val err = s.error

    Scaffold(
        containerColor = TaskBg,
        bottomBar = { TasksBottomBar(TasksDest.LIST, onNavigate, onAddClick) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)
        ) {
            // Tiêu đề + số việc chưa xong
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Danh sách", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("${s.todo.size} việc chưa xong", fontSize = 12.sp, color = Color.Gray)
            }

            Spacer(Modifier.height(12.dp))
            SearchField(s.query, vm::onQueryChange)
            Spacer(Modifier.height(12.dp))
            FilterRow(s.filter, vm::onFilterChange)
            Spacer(Modifier.height(8.dp))

            when {
                s.loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }

                err != null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    TasksErrorView(err, onRetry = vm::load)
                }

                else -> TaskList(s, vm::toggleDone, onTaskClick)
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onChange,
        placeholder = { Text("Tìm công việc") },
        leadingIcon = { Icon(Icons.Default.Search, null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onChange("") }) { Icon(Icons.Default.Close, "Xóa") }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFEDEEF3),
            unfocusedContainerColor = Color(0xFFEDEEF3),
            unfocusedBorderColor = Color.Transparent,
            focusedBorderColor = TaskBlue
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun FilterRow(selected: TaskFilter, onSelect: (TaskFilter) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskFilter.entries.forEach { f ->
            FilterChip(
                selected = f == selected,
                onClick = { onSelect(f) },
                label = { Text(f.label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF111827),
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun TaskList(s: TasksListUiState, onToggle: (Int) -> Unit, onTaskClick: (Int) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (s.visible.isEmpty()) {
            item {
                Text(
                    "Không có công việc phù hợp.", color = Color.Gray, fontSize = 13.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
        if (s.todo.isNotEmpty()) {
            item { SectionLabel("CẦN LÀM") }
            items(s.todo, key = { it.id }) { TaskCard(it, onToggle, onTaskClick) }
        }
        if (s.done.isNotEmpty()) {
            item { SectionLabel("ĐÃ XONG") }
            items(s.done, key = { it.id }) { TaskCard(it, onToggle, onTaskClick) }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
        color = Color.Gray, letterSpacing = 1.sp,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun TaskCard(task: TaskItem, onToggle: (Int) -> Unit, onClick: (Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick(task.id) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 6.dp),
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
                if (!task.done) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CategoryChip(task.category)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            relativeDateLabel(task.date, task.time),
                            fontSize = 12.sp, color = Color.Gray
                        )
                    }
                }
            }

            if (!task.done && task.priority.lowercase() in URGENT_PRIORITIES) {
                Text(
                    "Gấp", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFD93025),
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .background(Color(0xFFFDE8E8), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            if (!task.done) {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFFB8BDC7),
                    modifier = Modifier.padding(end = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(category: String) {
    val study = category == "study"
    Text(
        if (study) "Học tập" else "Cuộc sống",
        fontSize = 11.sp, fontWeight = FontWeight.Medium,
        color = if (study) TaskBlue else Color(0xFFD9822B),
        modifier = Modifier
            .background(
                if (study) Color(0xFFE8EDFF) else Color(0xFFFFF0DC),
                RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}