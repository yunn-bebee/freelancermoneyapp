package com.example.freelancermoneyapp.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.freelancermoneyapp.data.repository.TransactionRepository

/**
 * Factory that supplies the Repository to the ViewModel constructor.
 *
 * WHY THIS EXISTS: Android's default ViewModelProvider can only instantiate ViewModels
 * with a no-argument constructor. Because AddTransactionViewModel depends on a
 * Repository, we need a factory to perform that injection. This is the minimal cost of
 * manual dependency injection and it keeps the ViewModel constructor explicit.
 */
class AddTransactionViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddTransactionViewModel::class.java)) {
            return AddTransactionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}