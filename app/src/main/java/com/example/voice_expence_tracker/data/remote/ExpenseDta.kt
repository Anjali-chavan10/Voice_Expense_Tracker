package com.example.voice_expence_tracker.data.remote

data class ExpenseDto(
    val id: String? = null,
    val amount: Double,
    val category: String,
    val description: String? = null,
    val date: String // "yyyy-MM-dd"
)