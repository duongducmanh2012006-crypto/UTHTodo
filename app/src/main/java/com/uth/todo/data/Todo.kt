package com.uth.todo.data

// Giá trị mặc định ở mọi tham số để Firestore tạo được object (cần constructor rỗng)
data class Todo(
    val id: String = "",
    val title: String = "",
    val category: String = "Học tập",
    val time: String = "",
    val done: Boolean = false,
    val createdAt: Long = 0L
)