package com.uth.todo.ui.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object TasksDest {
    const val HOME = "tasks_home"
    const val LIST = "tasks_list"
    const val NOTIFICATIONS = "tasks_notifications"
    const val SETTINGS = "tasks_settings"
}

/**
 * Thanh dưới giống slide: [Trang chủ] [Danh sách] [ + ] [Thông báo] [Cài đặt]
 * Nút + nằm giữa thanh và nổi lên phía trên.
 */
@Composable
fun TasksBottomBar(
    selected: String,
    onNavigate: (String) -> Unit,
    onAddClick: () -> Unit = {}
) {
    Box(Modifier.fillMaxWidth()) {
        // Nền trắng của thanh (chừa 22dp phía trên cho nút + nổi lên)
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                Modifier.navigationBarsPadding().height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BarItem("Trang chủ", Icons.Default.Home, selected == TasksDest.HOME) {
                    onNavigate(TasksDest.HOME)
                }
                BarItem("Danh sách", Icons.Default.Menu, selected == TasksDest.LIST) {
                    onNavigate(TasksDest.LIST)
                }

                // Ô trống ở giữa dành cho nút +
                Spacer(Modifier.weight(1f))

                BarItem("Thông báo", Icons.Default.Notifications, selected == TasksDest.NOTIFICATIONS) {
                    onNavigate(TasksDest.NOTIFICATIONS)
                }
                BarItem("Cài đặt", Icons.Default.Settings, selected == TasksDest.SETTINGS) {
                    onNavigate(TasksDest.SETTINGS)
                }
            }
        }

        // Nút + nằm giữa, nổi lên trên thanh
        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier.align(Alignment.TopCenter).size(56.dp),
            shape = CircleShape,
            containerColor = TaskBlue
        ) {
            Icon(Icons.Default.Add, "Thêm việc", tint = Color.White)
        }
    }
}

@Composable
private fun RowScope.BarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = if (selected) TaskBlue else Color.Gray
    Column(
        modifier = Modifier.weight(1f).fillMaxHeight().clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = color)
        Text(
            label, fontSize = 11.sp, color = color,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}