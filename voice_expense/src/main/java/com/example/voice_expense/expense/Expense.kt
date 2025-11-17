package com.example.voice_expense.expense


import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "expenses")
data class Expense(
    @Id
    val id: String? = null,
    val amount: Double,
    val category: String,
    val description: String? = null,
    val date: String // ISO date string, e.g. "2025-09-04"
)
