package com.uth.todo.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TodoRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private fun col(uid: String) =
        db.collection("users").document(uid).collection("todos")

    /** Lắng nghe realtime: có thay đổi trên server là danh sách tự cập nhật */
    fun observeTodos(uid: String): Flow<List<Todo>> = callbackFlow {
        val registration = col(uid)
            .orderBy("createdAt")
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(Todo::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun add(uid: String, title: String, category: String, time: String) {
        val data = hashMapOf(
            "title" to title,
            "category" to category,
            "time" to time,
            "done" to false,
            "createdAt" to System.currentTimeMillis()
        )
        col(uid).add(data).await()
    }

    suspend fun setDone(uid: String, id: String, done: Boolean) {
        col(uid).document(id).update("done", done).await()
    }

    suspend fun delete(uid: String, id: String) {
        col(uid).document(id).delete().await()
    }
}