package com.example.todolist.todo

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import java.time.LocalDateTime

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Todo Delete Tests")
class TodoDeleteTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Nested
    @DisplayName("DELETE /api/todos/{id} - Contract Tests")
    inner class DeleteTodoContract {
        @Test
        @DisplayName("should return 204 NO CONTENT on successful delete")
        fun testDeleteTodoResponseStatus() {
            // Create a new todo first, then delete it
            val json = """{"title":"To Delete"}"""
            val createResponse = mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andReturn()
                .response
                .contentAsString

            // Extract ID from response using regex
            val idMatch = "\"id\":(\\d+)".toRegex().find(createResponse)
            val id = idMatch?.groupValues?.get(1) ?: "3"
            
            mockMvc.perform(delete("/api/todos/$id"))
                .andExpect(status().isNoContent)
        }

        @Test
        @DisplayName("should return 404 for non-existent todo")
        fun testDeleteNonExistentTodoStatus() {
            mockMvc.perform(delete("/api/todos/9999"))
                .andExpect(status().isNotFound)
        }
    }

    @Nested
    @DisplayName("TodoService Delete Tests")
    inner class DeleteTodoService {
        private lateinit var todoService: TodoService

        @org.junit.jupiter.api.BeforeEach
        fun setUp() {
            todoService = TodoService()
        }

        @Test
        @DisplayName("should delete existing todo")
        fun testDelete() {
            val result = todoService.delete(1)
            assertTrue(result)
            assertEquals(1, todoService.list().size)
        }

        @Test
        @DisplayName("should return false when deleting non-existent todo")
        fun testDeleteNotFound() {
            val result = todoService.delete(999)
            assertFalse(result)
        }

        @Test
        @DisplayName("should delete todo with completion date")
        fun testDeleteTodoWithCompletionDate() {
            val completedTodo = todoService.create("Completed task")
            val todo = todoService.get(completedTodo.id)
            assertNotNull(todo)
            
            todo.completed = true
            todo.completionDate = LocalDateTime.now()
            todoService.update(todo.id, todo)
            
            val result = todoService.delete(completedTodo.id)
            assertTrue(result)
        }
    }
}

fun assertEquals(expected: Int, actual: Int) {
    if (expected != actual) {
        throw AssertionError("Expected $expected but got $actual")
    }
}
