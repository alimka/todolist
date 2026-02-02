package com.example.todolist.todo

import org.springframework.stereotype.Service
import java.util.concurrent.atomic.AtomicLong

@Service
class TodoService {
    private val idCounter = AtomicLong(0)
    private val todos = mutableListOf<Todo>()

    init {
        // seeded data for development
        todos += Todo(idCounter.incrementAndGet(), "Buy milk")
        todos += Todo(idCounter.incrementAndGet(), "Write tests")
    }

    fun list(): List<Todo> = todos

    fun get(id: Long): Todo? = todos.find { it.id == id }

    fun create(title: String): Todo {
        val todo = Todo(idCounter.incrementAndGet(), title)
        todos += todo
        return todo
    }

    fun update(id: Long, updated: Todo): Todo? {
        val idx = todos.indexOfFirst { it.id == id }
        if (idx == -1) return null
        todos[idx].title = updated.title
        todos[idx].completed = updated.completed
        return todos[idx]
    }

    fun delete(id: Long): Boolean = todos.removeIf { it.id == id }
}
