package com.example.todolist.common

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.DisplayName
import org.springframework.http.HttpStatus
import org.springframework.http.HttpHeaders
import org.springframework.web.servlet.NoHandlerFoundException
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTest {

    @Test
    @DisplayName("should handle generic exception with message")
    fun testHandleGenericException() {
        val handler = GlobalExceptionHandler()
        val response = handler.handleGenericException(Exception("Test error"))
        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.statusCode)
        assertNotNull(response.body)
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.body?.status)
        assertEquals("Test error", response.body?.message)
        assertEquals("Internal Server Error", response.body?.error)
    }

    @Test
    @DisplayName("should handle generic exception with null message")
    fun testHandleGenericExceptionNullMessage() {
        val handler = GlobalExceptionHandler()
        val response = handler.handleGenericException(Exception())
        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.statusCode)
        assertNotNull(response.body)
        assertEquals("An unexpected error occurred", response.body?.message)
    }

    @Test
    @DisplayName("should handle not found exception")
    fun testHandleNotFound() {
        val handler = GlobalExceptionHandler()
        val ex = NoHandlerFoundException("GET", "/notfound", HttpHeaders())
        val response = handler.handleNotFound(ex)
        
        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
        assertNotNull(response.body)
        assertEquals(HttpStatus.NOT_FOUND.value(), response.body?.status)
        assertEquals("Not Found", response.body?.error)
        assertEquals("The requested resource was not found", response.body?.message)
    }

    @Test
    @DisplayName("should create error response with timestamp")
    fun testErrorResponseTimestamp() {
        val error = ErrorResponse(status = 500, error = "Server Error", message = "Internal error")
        assertNotNull(error.timestamp)
    }
}
