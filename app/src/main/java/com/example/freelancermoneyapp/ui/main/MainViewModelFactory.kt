package com.example.freelancermoneyapp.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.freelancermoneyapp.data.repository.TransactionRepository

/**
 * Factory for MainViewModel. Same pattern as AddTransactionViewModelFactory — the
 * repository is injected via constructor so the ViewModel stays Android-framework-free
 * and unit-testable.
 */
class MainViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}