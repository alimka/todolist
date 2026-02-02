package com.example.todolist.todo

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.DisplayName
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertNull
import kotlin.test.assertNotNull
import org.assertj.core.api.Assertions.assertThat
import com.example.todolist.common.ErrorResponse
import java.time.LocalDateTime

@DisplayName("Data Model Tests")
class TodoModelTest {

    @Test
    @DisplayName("should create Todo with all fields")
    fun testTodoCreation() {
        val todo = Todo(1, "Test", true)
        assertThat(todo.id).isEqualTo(1)
        assertThat(todo.title).isEqualTo("Test")
        assertTrue(todo.completed)
    }

    @Test
    @DisplayName("should create Todo with default completed value")
    fun testTodoDefaultCompleted() {
        val todo = Todo(1, "Test")
        assertThat(todo.id).isEqualTo(1)
        assertThat(todo.title).isEqualTo("Test")
        assertFalse(todo.completed)
    }

    @Test
    @DisplayName("should modify Todo fields")
    fun testTodoModification() {
        val todo = Todo(1, "Original", false)
        todo.title = "Modified"
        todo.completed = true
        assertThat(todo.title).isEqualTo("Modified")
        assertTrue(todo.completed)
    }

    @Test
    @DisplayName("should create Todo with completion date")
    fun testTodoWithCompletionDate() {
        val now = LocalDateTime.now()
        val todo = Todo(1, "Test", true, now)
        assertThat(todo.id).isEqualTo(1)
        assertThat(todo.title).isEqualTo("Test")
        assertTrue(todo.completed)
        assertThat(todo.completionDate).isEqualTo(now)
    }

    @Test
    @DisplayName("should have null completion date by default")
    fun testTodoDefaultCompletionDateNull() {
        val todo = Todo(1, "Test", false)
        assertNull(todo.completionDate)
    }

    @Test
    @DisplayName("should update completion date")
    fun testUpdateCompletionDate() {
        val todo = Todo(1, "Test", false)
        assertNull(todo.completionDate)
        
        val now = LocalDateTime.now()
        todo.completed = true
        todo.completionDate = now
        
        assertTrue(todo.completed)
        assertNotNull(todo.completionDate)
        assertThat(todo.completionDate).isEqualTo(now)
    }

    @Test
    @DisplayName("should create CreateTodoRequest")
    fun testCreateTodoRequest() {
        val request = CreateTodoRequest("New Todo")
        assertThat(request.title).isEqualTo("New Todo")
    }

    @Test
    @DisplayName("should create ErrorResponse")
    fun testErrorResponse() {
        val error = ErrorResponse(status = 400, error = "Bad Request", message = "error message")
        assertThat(error.status).isEqualTo(400)
        assertThat(error.error).isEqualTo("Bad Request")
        assertThat(error.message).isEqualTo("error message")
    }
}
