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
import kotlin.test.assertFalse
import kotlin.test.assertNull

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Todo Create Tests")
class TodoCreateTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Nested
    @DisplayName("POST /api/todos - Create Tests")
    inner class CreateTodoController {
        @Test
        @DisplayName("should create new todo")
        fun testCreate() {
            val json = """{"title":"New Todo"}"""
            mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated)
        }

        @Test
        @DisplayName("should return 201 status code")
        fun testCreateReturnsCreatedStatus() {
            val json = """{"title":"Another Task"}"""
            mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        }
    }

    @Nested
    @DisplayName("POST /api/todos - Contract Tests")
    inner class CreateTodoContract {
        @Test
        @DisplayName("should accept JSON request with title field")
        fun testCreateTodoRequestFormat() {
            val json = """{"title":"New Todo"}"""
            mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated)
        }

        @Test
        @DisplayName("should return 201 CREATED status")
        fun testCreateTodoResponseStatus() {
            val json = """{"title":"New Todo"}"""
            mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        }

        @Test
        @DisplayName("should return created todo with id")
        fun testCreateTodoResponseStructure() {
            val json = """{"title":"New Todo"}"""
            val response = mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated)
                .andReturn()
                .response
                .contentAsString

            assertThat(response).contains("\"id\"")
            assertThat(response).contains("\"title\"")
            assertThat(response).contains("\"completed\"")
        }


    }

    @Nested
    @DisplayName("TodoService Create Tests")
    inner class CreateTodoService {
        private lateinit var todoService: TodoService

        @org.junit.jupiter.api.BeforeEach
        fun setUp() {
            todoService = TodoService()
        }

        @Test
        @DisplayName("should create new todo")
        fun testCreate() {
            val newTodo = todoService.create("Learn Kotlin")
            assertNotNull(newTodo)
            assertEquals("Learn Kotlin", newTodo.title)
            assertFalse(newTodo.completed)
            assertEquals(3, todoService.list().size)
        }

        @Test
        @DisplayName("should create todo with null completion date by default")
        fun testCreateWithNullCompletionDate() {
            val newTodo = todoService.create("Task with no completion date")
            assertNotNull(newTodo)
            assertNull(newTodo.completionDate)
            assertFalse(newTodo.completed)
        }
    }
}
