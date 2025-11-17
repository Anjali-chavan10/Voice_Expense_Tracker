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

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _lastSavedId = MutableStateFlow<String?>(null)
    val lastSavedId: StateFlow<String?> = _lastSavedId

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun saveExpense(dto: ExpenseDto, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val resp = repo.addExpense(dto)
                _lastSavedId.value = resp.id
                _isLoading.value = false
                onComplete?.invoke()
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
                _isLoading.value = false
            }
        }
    }
}
