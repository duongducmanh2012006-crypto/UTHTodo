package com.uth.todo.ui.tasks

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksAddScreen(
    onCancel: () -> Unit,
    onSaved: () -> Unit,
    vm: TasksAddViewModel = viewModel()
) {
    val s by vm.state.collectAsState()
    val context = LocalContext.current
    var showTimePicker by remember { mutableStateOf(false) }

    // Nhận sự kiện từ ViewModel: báo lỗi hoặc đóng màn hình khi lưu xong
    LaunchedEffect(vm) {
        vm.events.collect { e ->
            when (e) {
                is TasksAddEvent.Message ->
                    Toast.makeText(context, e.text, Toast.LENGTH_SHORT).show()

                TasksAddEvent.Saved -> {
                    Toast.makeText(context, "Đã thêm công việc", Toast.LENGTH_SHORT).show()
                    onSaved()
                }
            }
        }
    }

    Scaffold(containerColor = TaskBg) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding()) {

            // Thanh trên: Hủy | Việc mới | Lưu
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onCancel) { Text("Hủy", color = TaskBlue) }
                Text(
                    "Việc mới", modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold, fontSize = 16.sp
                )
                TextButton(onClick = vm::save, enabled = s.canSave) {
                    Text("Lưu", color = if (s.canSave) TaskBlue else Color.Gray)
                }
            }

            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
            ) {
                // Tên công việc và ghi chú
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(top = 12.dp, bottom = 8.dp)) {
                        FieldLabel("Tên công việc")
                        PlainField(s.title, vm::onTitle, "Ví dụ: Ôn chương 4 – Giải thuật", singleLine = true)
                        HorizontalDivider(
                            color = Color(0xFFEDEEF3),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        FieldLabel("Ghi chú")
                        PlainField(s.note, vm::onNote, "Thêm ghi chú (không bắt buộc)", singleLine = false)
                    }
                }

                // Nhóm
                SectionTitle("Nhóm")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TaskGroup.entries.forEach { g ->
                        OptionBox(g.label, s.group == g, Modifier.weight(1f)) { vm.onGroup(g) }
                    }
                }

                // Ngày
                SectionTitle("Ngày")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DayOption.entries.forEach { d ->
                        OptionBox(d.label, s.day == d, Modifier.weight(1f)) { vm.onDay(d) }
                    }
                }

                // Giờ và Nhắc tôi
                Spacer(Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AccessTime, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Giờ", fontWeight = FontWeight.Medium)
                            Spacer(Modifier.weight(1f))
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFEDEEF3))
                                    .clickable { showTimePicker = true }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) { Text(s.timeText, fontWeight = FontWeight.Medium) }
                        }
                        HorizontalDivider(color = Color(0xFFEDEEF3))
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Notifications, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Nhắc tôi", fontWeight = FontWeight.Medium)
                                Text("Trước 15 phút", fontSize = 12.sp, color = Color.Gray)
                            }
                            Switch(
                                checked = s.remind,
                                onCheckedChange = vm::onRemind,
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = Color(0xFF34C759),
                                    checkedThumbColor = Color.White,
                                    checkedBorderColor = Color(0xFF34C759)
                                )
                            )
                        }
                    }
                }

                // Mức ưu tiên (3 lựa chọn)
                SectionTitle("Mức ưu tiên")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE9EAEF))
                        .padding(4.dp)
                ) {
                    TaskPriority.entries.forEach { p ->
                        val selected = p == s.priority
                        Box(
                            Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) Color.White else Color.Transparent)
                                .clickable { vm.onPriority(p) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                p.label,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) Color(0xFF111827) else Color.Gray
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Nút Lưu công việc (xám khi chưa nhập tên)
            Button(
                onClick = vm::save,
                enabled = s.canSave,
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TaskBlue,
                    disabledContainerColor = Color(0xFFE3E4E9),
                    disabledContentColor = Color(0xFF9AA0AC)
                )
            ) {
                if (s.saving) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text("Lưu công việc", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    // Hộp thoại chọn giờ
    if (showTimePicker) {
        val picker = rememberTimePickerState(initialHour = s.hour, initialMinute = s.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Chọn giờ") },
            text = { TimePicker(state = picker) },
            confirmButton = {
                TextButton(onClick = {
                    vm.onTime(picker.hour, picker.minute)
                    showTimePicker = false
                }) { Text("Xong") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Hủy") } }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
    )
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
private fun PlainField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean
) {
    TextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder, color = Color(0xFF9AA0AC)) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        modifier = Modifier.fillMaxWidth(),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun OptionBox(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0xFFE8EDFF) else Color.White)
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) TaskBlue else Color(0xFFE3E6EE),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, fontWeight = FontWeight.SemiBold,
            color = if (selected) TaskBlue else Color(0xFF111827)
        )
    }
}