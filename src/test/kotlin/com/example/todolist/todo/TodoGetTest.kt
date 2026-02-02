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
import org.assertj.core.api.Assertions.assertThat
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Todo Get Tests")
class TodoGetTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Nested
    @DisplayName("GET /api/todos - Get All Tests")
    inner class GetAllTodosController {
        @Test
        @DisplayName("should list all todos")
        fun testList() {
            mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk)
        }
    }

    @Nested
    @DisplayName("GET /api/todos/{id} - Get by ID Tests")
    inner class GetTodoByIdController {
        @Test
        @DisplayName("should return 404 when todo not found")
        fun testGetNotFound() {
            mockMvc.perform(get("/api/todos/9999"))
                .andExpect(status().isNotFound)
        }
    }

    @Nested
    @DisplayName("GET /api/todos - Contract Tests")
    inner class ListTodosContract {
        @Test
        @DisplayName("should return 200 OK with JSON content type")
        fun testListResponseFormat() {
            mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        }

        @Test
        @DisplayName("should return array response")
        fun testListResponseIsArray() {
            val response = mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk)
                .andReturn()
                .response
                .contentAsString

            assertThat(response).startsWith("[")
        }
    }

    @Nested
    @DisplayName("GET /api/todos/{id} - Contract Tests")
    inner class GetTodoContract {
        @Test
        @DisplayName("should return 200 OK with JSON for existing todo")
        fun testGetExistingTodoFormat() {
            // Get the first todo from list
            val list = mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk)
                .andReturn()
                .response
                .contentAsString
            
            // Extract first ID from list using regex
            val idMatch = "\"id\":(\\d+)".toRegex().find(list)
            val id = idMatch?.groupValues?.get(1) ?: "1"
            
            mockMvc.perform(get("/api/todos/$id"))
                .andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        }

        @Test
        @DisplayName("should return 404 NOT FOUND for non-existent todo")
        fun testGetNonExistentTodoStatus() {
            mockMvc.perform(get("/api/todos/9999"))
                .andExpect(status().isNotFound)
        }

        @Test
        @DisplayName("should return todo object with required fields")
        fun testGetTodoResponseStructure() {
            // Get the first todo from list
            val list = mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk)
                .andReturn()
                .response
                .contentAsString
            
            // Extract first ID from list using regex
            val idMatch = "\"id\":(\\d+)".toRegex().find(list)
            val id = idMatch?.groupValues?.get(1) ?: "1"
            
            val response = mockMvc.perform(get("/api/todos/$id"))
                .andExpect(status().isOk)
                .andReturn()
                .response
                .contentAsString

            assertThat(response).contains("\"id\"")
            assertThat(response).contains("\"title\"")
            assertThat(response).contains("\"completed\"")
        }
    }

    @Nested
    @DisplayName("TodoService Get Tests")
    inner class GetTodoService {
        private lateinit var todoService: TodoService

        @org.junit.jupiter.api.BeforeEach
        fun setUp() {
            todoService = TodoService()
        }

        @Test
        @DisplayName("should list all todos")
        fun testList() {
            val todos = todoService.list()
            assertEquals(2, todos.size)
            assertEquals("Buy milk", todos[0].title)
            assertEquals("Write tests", todos[1].title)
        }

        @Test
        @DisplayName("should get todo by id")
        fun testGet() {
            val todo = todoService.get(1)
            assertNotNull(todo)
            assertEquals("Buy milk", todo.title)
        }

        @Test
        @DisplayName("should return null for non-existent id")
        fun testGetNotFound() {
            val todo = todoService.get(999)
            assertNull(todo)
        }

        @Test
        @DisplayName("should get todo with null completion date")
        fun testGetTodoWithNullCompletionDate() {
            val todo = todoService.get(1)
            assertNotNull(todo)
            assertNull(todo.completionDate)
        }
    }
}
