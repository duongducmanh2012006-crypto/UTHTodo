package com.uth.todo.data

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    val currentUser: FirebaseUser? get() = auth.currentUser

    /** Đăng nhập Google: lấy ID token từ Credential Manager rồi đổi sang Firebase credential */
    suspend fun signInWithGoogle(context: Context, webClientId: String): FirebaseUser {
        val credentialManager = CredentialManager.create(context)

        val googleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        val result = credentialManager.getCredential(context, request)
        val credential = result.credential

        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            return auth.signInWithCredential(firebaseCredential).await().user
                ?: throw IllegalStateException("Không lấy được thông tin người dùng")
        }
        throw IllegalStateException("Loại credential không được hỗ trợ")
    }

    /** "Dùng thử không cần tài khoản" */
    suspend fun signInAnonymously(): FirebaseUser {
        return auth.signInAnonymously().await().user
            ?: throw IllegalStateException("Không lấy được thông tin người dùng")
    }

    suspend fun signOut(context: Context) {
        auth.signOut()
        // Xóa trạng thái đăng nhập Google để lần sau hiện lại hộp chọn tài khoản
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }
}