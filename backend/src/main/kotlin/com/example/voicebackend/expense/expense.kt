package com.example.voicebackend.expense

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "expenses")
data class Expense(
    @Id val id: String? = null,
    val amount: Double,
    val category: String,
    val description: String? = null,
    val date: String
)
