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
import kotlin.test.assertNotNull
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Todo Update Tests")
class TodoUpdateTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Nested
    @DisplayName("PUT /api/todos/{id} - Update Tests")
    inner class UpdateTodoController {
        @Test
        @DisplayName("should return 404 when updating non-existent todo")
        fun testUpdateNotFound() {
            val json = """{"id":9999,"title":"Test","completed":false}"""
            mockMvc.perform(put("/api/todos/9999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isNotFound)
        }
    }

    @Nested
    @DisplayName("PUT /api/todos/{id} - Contract Tests")
    inner class UpdateTodoContract {
        @Test
        @DisplayName("should accept JSON request for update")
        fun testUpdateTodoRequestFormat() {
            // Create a new todo first
            val createJson = """{"title":"To Update"}"""
            val createResponse = mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createJson))
                .andReturn()
                .response
                .contentAsString
            
            // Extract ID from response using regex
            val idMatch = "\"id\":(\\d+)".toRegex().find(createResponse)
            val id = idMatch?.groupValues?.get(1) ?: "1"
            
            val updateJson = """{"id":$id,"title":"Updated","completed":true}"""
            mockMvc.perform(put("/api/todos/$id")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        }

        @Test
        @DisplayName("should return 404 for non-existent todo")
        fun testUpdateNonExistentTodoStatus() {
            val json = """{"id":9999,"title":"Test","completed":false}"""
            mockMvc.perform(put("/api/todos/9999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isNotFound)
        }

        @Test
        @DisplayName("should return updated todo object")
        fun testUpdateTodoResponseStructure() {
            // Create a new todo first
            val createJson = """{"title":"To Update"}"""
            val createResponse = mockMvc.perform(post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createJson))
                .andReturn()
                .response
                .contentAsString
            
            // Extract ID from response using regex
            val idMatch = "\"id\":(\\d+)".toRegex().find(createResponse)
            val id = idMatch?.groupValues?.get(1) ?: "1"
            
            val updateJson = """{"id":$id,"title":"Updated","completed":true}"""
            val response = mockMvc.perform(put("/api/todos/$id")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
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
    @DisplayName("TodoService Update Tests")
    inner class UpdateTodoService {
        private lateinit var todoService: TodoService

        @org.junit.jupiter.api.BeforeEach
        fun setUp() {
            todoService = TodoService()
        }

        @Test
        @DisplayName("should update existing todo")
        fun testUpdate() {
            val updated = Todo(1, "Updated title", true)
            val result = todoService.update(1, updated)
            assertNotNull(result)
            assertEquals("Updated title", result.title)
            assertTrue(result.completed)
        }

        @Test
        @DisplayName("should return null when updating non-existent todo")
        fun testUpdateNotFound() {
            val updated = Todo(999, "Test", false)
            val result = todoService.update(999, updated)
            assertThat(result).isNull()
        }

        @Test
        @DisplayName("should preserve id when updating")
        fun testUpdatePreservesId() {
            val updated = Todo(1, "Updated title", false)
            val result = todoService.update(1, updated)
            assertThat(result?.id).isEqualTo(1)
        }
    }
}
