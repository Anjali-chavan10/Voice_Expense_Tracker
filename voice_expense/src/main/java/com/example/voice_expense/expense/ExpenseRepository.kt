package com.example.voice_expense.expense

import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface ExpenseRepository : MongoRepository<Expense, String>