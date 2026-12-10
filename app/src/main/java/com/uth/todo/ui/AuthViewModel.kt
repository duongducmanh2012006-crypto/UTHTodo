package com.uth.todo.ui

import android.content.Context
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseUser
import com.uth.todo.data.AppAnalytics
import com.uth.todo.data.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface AuthEvent {
    data class ShowMessage(val text: String) : AuthEvent
    data object NavigateHome : AuthEvent
    data object NavigateLogin : AuthEvent
}

class AuthViewModel(
    private val repo: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _user = MutableStateFlow(repo.currentUser)
    val user: StateFlow<FirebaseUser?> = _user.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val isLoggedIn: Boolean get() = repo.currentUser != null

    init {
        // Đã đăng nhập từ phiên trước: vẫn gắn uid cho báo cáo
        AppAnalytics.setUser(repo.currentUser?.uid)
    }

    fun loginWithGoogle(context: Context, webClientId: String) =
        launchAuth("google") { repo.signInWithGoogle(context, webClientId) }

    fun loginAnonymously() =
        launchAuth("anonymous") { repo.signInAnonymously() }

    private fun launchAuth(method: String, block: suspend () -> FirebaseUser) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val u = block()
                _user.value = u
                AppAnalytics.setUser(u.uid)
                AppAnalytics.log("login", "method" to method)
                _events.send(AuthEvent.ShowMessage("Đăng nhập thành công!"))
                _events.send(AuthEvent.NavigateHome)
            } catch (e: Exception) {
                AppAnalytics.log("login_failed", "method" to method)
                // Người dùng tự hủy thì không phải lỗi
                if (e !is GetCredentialCancellationException) AppAnalytics.recordError(e)
                _events.send(AuthEvent.ShowMessage(mapError(e)))
            } finally {
                _loading.value = false
            }
        }
    }

    fun logout(context: Context) {
        viewModelScope.launch {
            AppAnalytics.log("logout")
            AppAnalytics.setUser(null)
            repo.signOut(context)
            _user.value = null
            _events.send(AuthEvent.ShowMessage("Đã đăng xuất"))
            _events.send(AuthEvent.NavigateLogin)
        }
    }

    private fun mapError(e: Exception): String = when (e) {
        is GetCredentialCancellationException -> "Bạn đã hủy đăng nhập"
        is NoCredentialException -> "Thiết bị chưa có tài khoản Google nào"
        is FirebaseNetworkException -> "Không có kết nối mạng"
        else -> "Đăng nhập lỗi: ${e.localizedMessage ?: "không xác định"}"
    }
}