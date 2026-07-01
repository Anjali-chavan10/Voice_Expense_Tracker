package com.example.voice_expence_tracker.repository

import com.example.voice_expence_tracker.data.remote.ExpenseDto
import com.example.voice_expence_tracker.data.remote.RetrofitInstance

class ExpenseRepository {

    /** POST /api/expenses — save a new expense */
    suspend fun addExpense(dto: ExpenseDto): ExpenseDto {
        return RetrofitInstance.api.addExpense(dto)
    }

    /** GET /api/expenses — fetch all expenses from MongoDB */
    suspend fun getExpenses(): List<ExpenseDto> {
        return RetrofitInstance.api.getExpenses()
    }
}
