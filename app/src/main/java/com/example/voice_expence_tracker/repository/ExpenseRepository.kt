package com.example.voice_expence_tracker.repository


import com.example.voice_expence_tracker.data.remote.ExpenseDto
import com.example.voice_expence_tracker.data.remote.RetrofitInstance

class ExpenseRepository {
    suspend fun addExpense(dto: ExpenseDto): ExpenseDto {
        return RetrofitInstance.api.addExpense(dto)
    }
}


// use by both  buttons voice and munually
