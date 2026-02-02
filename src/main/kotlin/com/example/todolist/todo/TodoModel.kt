package com.example.todolist.todo

import java.time.LocalDateTime

data class Todo(
    val id: Long,
    var title: String,
    var completed: Boolean = false,
    var completionDate: LocalDateTime? = null
)
data class CreateTodoRequest(val title: String)
