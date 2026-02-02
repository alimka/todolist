package com.example.todolist.todo

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/todos")
class TodoController(private val todoService: TodoService) {

    @GetMapping
    fun list(): List<Todo> = todoService.list()

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ResponseEntity<Todo> =
        todoService.get(id)?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()

    @PostMapping
    fun create(@RequestBody req: CreateTodoRequest): ResponseEntity<Todo> =
        ResponseEntity.status(201).body(todoService.create(req.title))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody updated: Todo): ResponseEntity<Todo> =
        todoService.update(id, updated)?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> =
        if (todoService.delete(id)) ResponseEntity.noContent().build() else ResponseEntity.notFound().build()
}
