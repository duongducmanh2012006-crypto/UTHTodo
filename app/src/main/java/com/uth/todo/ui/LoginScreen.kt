package com.uth.todo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.todo.R

private val Blue = Color(0xFF3B5BDB)

@Composable
fun LoginScreen(vm: AuthViewModel) {
    val context = LocalContext.current
    val loading by vm.loading.collectAsState()
    // default_web_client_id do plugin google-services tự sinh từ google-services.json
    val webClientId = "1084486879646-80af549f4oc3odo2huon2da2enscm2pi.apps.googleusercontent.com"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Spacer(Modifier.weight(1f))

        // Logo
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(Blue, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Checklist, null, tint = Color.White, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(24.dp))

        Text("Chào mừng đến với\nUTH Todo", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Đăng nhập để lưu công việc và đồng bộ trên mọi thiết bị của bạn.",
            color = Color.Gray, fontSize = 14.sp
        )

        Spacer(Modifier.weight(1f))

        OutlinedButton(
            onClick = { vm.loginWithGoogle(context, webClientId) },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("G  Tiếp tục với Google", color = Color.Black)
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(Modifier.weight(1f))
            Text("  hoặc  ", color = Color.Gray, fontSize = 12.sp)
            HorizontalDivider(Modifier.weight(1f))
        }

        TextButton(
            onClick = { vm.loginAnonymously() },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Dùng thử không cần tài khoản", color = Blue, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Khi tiếp tục, bạn đồng ý với Điều khoản sử dụng và Chính sách quyền riêng tư của UTH Todo.",
            color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}