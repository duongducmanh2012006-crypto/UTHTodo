package com.uth.todo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    vm: AuthViewModel,
    todoVm: TodoViewModel,
    onBack: () -> Unit,
    onOpenTasks: () -> Unit = {}
) {
    val context = LocalContext.current
    val user by vm.user.collectAsState()

    // Thống kê thật từ Firestore
    val todos by todoVm.todos.collectAsState()
    val doneCount = todos.count { it.done }
    val pendingCount = todos.size - doneCount
    val percent = if (todos.isEmpty()) 0 else doneCount * 100 / todos.size

    val isGoogle = user?.providerData?.any { it.providerId == "google.com" } == true
    val isAnonymous = user?.isAnonymous == true

    // Tài khoản ẩn danh trả về chuỗi rỗng (không phải null) nên phải kiểm tra isNotBlank
    val displayName = user?.displayName?.takeIf { it.isNotBlank() } ?: "Khách"
    val email = user?.email?.takeIf { it.isNotBlank() } ?: "Chưa đăng nhập bằng tài khoản"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hồ sơ") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(80.dp).background(Color(0xFFDDE4FF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    initialsOf(user?.displayName),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3B5BDB)
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(displayName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(email, color = Color.Gray, fontSize = 13.sp)

            Spacer(Modifier.height(8.dp))
            if (isGoogle) {
                AssistChip(onClick = {}, label = { Text("✓ Đã liên kết tài khoản Google") })
            } else if (isAnonymous) {
                AssistChip(onClick = {}, label = { Text("Tài khoản dùng thử (ẩn danh)") })
            }

            Spacer(Modifier.height(8.dp))
            Text("UID: ${user?.uid ?: "-"}", fontSize = 11.sp, color = Color.Gray)

            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("$doneCount", "Việc đã xong", Modifier.weight(1f))
                StatCard("$pendingCount", "Đang chờ", Modifier.weight(1f))
                StatCard("$percent%", "Hoàn thành", Modifier.weight(1f))
            }

            // Nút mở màn Tuần 04 (Trang chủ và Danh sách dùng API)
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onOpenTasks,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Tuần 04: Trang chủ và Danh sách (API)", color = Color(0xFF3B5BDB))
            }

            Spacer(Modifier.weight(1f))

            // NÚT TẠM: làm app crash cố ý để chụp ảnh Crashlytics. XÓA CẢ KHỐI NÀY TRƯỚC KHI NỘP.
            TextButton(onClick = { throw RuntimeException("Test Crashlytics") }) {
                Text("Test crash (xóa sau khi chụp ảnh)", color = Color.Gray)
            }

            OutlinedButton(
                onClick = { vm.logout(context) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color(0xFF3B5BDB))
                Spacer(Modifier.width(8.dp))
                Text("Đăng xuất", color = Color(0xFF3B5BDB))
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 11.sp, color = Color.Gray)
        }
    }
}