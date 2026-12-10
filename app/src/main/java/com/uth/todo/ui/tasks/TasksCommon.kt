package com.uth.todo.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val TaskBlue = Color(0xFF3B5BDB)
internal val TaskBg = Color(0xFFF5F6FA)

@Composable
internal fun TasksErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Không tải được dữ liệu", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(message, color = Color.Gray)
        Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = TaskBlue)) {
            Text("Thử lại")
        }
    }
}

/** Ô tick tròn giống slide: chưa xong là vòng xám, xong là tròn xanh có dấu tick */
@Composable
internal fun RoundCheck(checked: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .padding(8.dp)
            .size(24.dp)
            .clip(CircleShape)
            .background(if (checked) TaskBlue else Color.Transparent)
            .border(2.dp, if (checked) TaskBlue else Color(0xFFC7CAD1), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}