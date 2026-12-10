package com.uth.todo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uth.todo.data.AppAnalytics
import com.uth.todo.ui.AppNavigation
import com.uth.todo.ui.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppAnalytics.init(this)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val vm: AuthViewModel = viewModel()
                AppNavigation(vm)
            }
        }
    }
}