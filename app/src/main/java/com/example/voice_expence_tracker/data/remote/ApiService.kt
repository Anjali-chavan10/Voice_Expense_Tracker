package com.example.voice_expence_tracker.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @POST("api/expenses")
    suspend fun addExpense(@Body expense: ExpenseDto): ExpenseDto

    @GET("api/expenses")
    suspend fun getExpenses(): List<ExpenseDto>
}