package com.example.todolist.common

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HomeController {

    @GetMapping("/")
    fun home(): Map<String, String> = mapOf(
        "message" to "Todo API",
        "endpoints" to "GET /api/todos, POST /api/todos, PUT /api/todos/{id}, DELETE /api/todos/{id}"
    )
}
