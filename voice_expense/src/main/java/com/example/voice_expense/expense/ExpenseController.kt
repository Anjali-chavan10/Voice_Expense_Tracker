package com.example.voice_expense.expense

import org.springframework.web.bind.annotation.*
import org.springframework.http.ResponseEntity

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = ["*"]) // dev only; restrict origin in production
class ExpenseController(private val repo: ExpenseRepository) {

    @GetMapping
    fun all(): List<Expense> = repo.findAll()

    @PostMapping
    fun create(@RequestBody expense: Expense): ResponseEntity<Expense> {
        val saved = repo.save(expense)
        return ResponseEntity.ok(saved)
    }

    @GetMapping("/{id}")
    fun one(@PathVariable id: String): ResponseEntity<Expense> =
        repo.findById(id).map { ResponseEntity.ok(it) }.orElse(ResponseEntity.notFound().build())

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: String) {
        repo.deleteById(id)
    }
}
