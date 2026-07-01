package com.example.voicebackend.expense

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = ["*"])  // allows Android app (any origin) to access backend
class ExpenseController(private val repo: ExpenseRepository) {

    /** POST /api/expenses — Add a new expense, returns the saved object with MongoDB _id */
    @PostMapping
    fun addExpense(@RequestBody expense: Expense): Expense {
        return repo.save(expense)
    }

    /** GET /api/expenses — Fetch all expenses from MongoDB */
    @GetMapping
    fun getExpenses(): List<Expense> {
        return repo.findAll()
    }

    /** DELETE /api/expenses/{id} — Delete an expense by its MongoDB _id */
    @DeleteMapping("/{id}")
    fun deleteExpense(@PathVariable id: String): ResponseEntity<Void> {
        return if (repo.existsById(id)) {
            repo.deleteById(id)
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /** GET /api/expenses/category/{category} — Filter expenses by category */
    @GetMapping("/category/{category}")
    fun getByCategory(@PathVariable category: String): List<Expense> {
        return repo.findAll().filter {
            it.category.equals(category, ignoreCase = true)
        }
    }
}
