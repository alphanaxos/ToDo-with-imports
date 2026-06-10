package com.example.todoapplication.data

enum class Priority {
    HIGH, MEDIUM, LOW
}

data class Todo(
    val id: String,
    val title: String,
    val description: String = "",
    val category: String = "Personal",
    val priority: Priority = Priority.MEDIUM,
    val dueDate: Long? = null, // timestamp
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
