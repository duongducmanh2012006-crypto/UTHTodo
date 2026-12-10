package com.uth.todo.ui.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TasksSettingsScreen(
    onNavigate: (String) -> Unit = {},
    onAddClick: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenFirebaseHome: () -> Unit = {}
) {
    var remindDefault by remember { mutableStateOf(true) }

    Scaffold(
        containerColor = TaskBg,
        bottomBar = { TasksBottomBar(TasksDest.SETTINGS, onNavigate, onAddClick) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                "Cài đặt",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsNavRow(
                        icon = Icons.Default.Person,
                        title = "Hồ sơ cá nhân",
                        subtitle = "Thông tin tài khoản và thống kê",
                        onClick = onOpenProfile
                    )
                    HorizontalDivider(color = Color(0xFFEDEEF3))
                    SettingsNavRow(
                        icon = Icons.Default.Home,
                        title = "Trang chủ Firebase",
                        subtitle = "Quay về màn hình Todo đồng bộ Firestore",
                        onClick = onOpenFirebaseHome
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = null,
                        tint = TaskBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Nhắc nhở công việc", fontWeight = FontWeight.Medium)
                        Text("Nhắc trước 15 phút khi đến hạn", fontSize = 12.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = remindDefault,
                        onCheckedChange = { remindDefault = it },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Color(0xFF34C759),
                            checkedThumbColor = Color.White,
                            checkedBorderColor = Color(0xFF34C759)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = TaskBlue, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
    }
}
