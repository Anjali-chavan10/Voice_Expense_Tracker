package com.example.voice_expence_tracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.voice_expence_tracker.data.remote.ExpenseDto
import com.example.voice_expence_tracker.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ExpenseViewModel(
    private val repo: ExpenseRepository = ExpenseRepository()
) : ViewModel() {

    // --- Save state ---
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _lastSavedId = MutableStateFlow<String?>(null)
    val lastSavedId: StateFlow<String?> = _lastSavedId

    // --- Expense list state (for OverviewScreen) ---
    private val _expenses = MutableStateFlow<List<ExpenseDto>>(emptyList())
    val expenses: StateFlow<List<ExpenseDto>> = _expenses

    private val _isLoadingList = MutableStateFlow(false)
    val isLoadingList: StateFlow<Boolean> = _isLoadingList

    // Auto-load expenses when ViewModel is created
    init {
        loadExpenses()
    }

    /**
     * Save a new expense to MongoDB via Spring Boot backend.
     * Called from AddManually screen and PulsingMicButton.
     */
    fun saveExpense(dto: ExpenseDto, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val saved = repo.addExpense(dto)
                _lastSavedId.value = saved.id
                // Refresh the list after saving
                loadExpenses()
                onComplete?.invoke()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to save expense"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Fetch all expenses from MongoDB via Spring Boot backend.
     * Called on init and after every save.
     */
    fun loadExpenses() {
        viewModelScope.launch {
            _isLoadingList.value = true
            try {
                _expenses.value = repo.getExpenses()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load expenses"
            } finally {
                _isLoadingList.value = false
            }
        }
    }

    /**
     * Computed: total amount spent across all expenses.
     */
    val totalExpenses: Double
        get() = _expenses.value.sumOf { it.amount }
}
