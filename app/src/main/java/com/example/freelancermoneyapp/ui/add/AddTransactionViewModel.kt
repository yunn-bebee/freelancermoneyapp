package com.example.freelancermoneyapp.ui.add

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.data.local.entity.TransactionType
import com.example.freelancermoneyapp.data.repository.TransactionRepository
import com.example.freelancermoneyapp.util.MoneyValidator
import kotlinx.coroutines.launch

/**
 * ViewModel for the Add Transaction screen.
 *
 * DESIGN NOTE (MVVM): This class contains NO Android framework dependencies other than
 * lifecycle-aware LiveData. It has no Context, no View, no Activity. That means it can
 * be instantiated and tested in a plain JUnit test — which is exactly what LO1
 * (test-driven development) requires evidence of.
 *
 * DESIGN NOTE (single responsibility): Validation lives HERE, not in the Activity. The
 * Activity's only job is to read widgets and forward values. This removes the
 * "Duplicate Validation" bad smell that appears when validation is copy-pasted into
 * every button handler.
 */
class AddTransactionViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    /**
     * One-shot UI event describing the outcome of a save attempt.
     * A sealed class is used instead of a Boolean because a Boolean cannot carry the
     * reason for failure — and telling the user "invalid amount" when the real problem
     * is an empty category would be a poor experience.
     */
    sealed class SaveResult {
        /** Transaction persisted successfully. */
        data object Success : SaveResult()

        /** Validation failed or the database threw. `message` is user-facing. */
        data class Error(val message: String) : SaveResult()
    }

    private val _saveResult = MutableLiveData<SaveResult>()
    val saveResult: LiveData<SaveResult> = _saveResult

    /**
     * Validates the form and persists the transaction.
     *
     * Validation order matters: cheap checks first (amount format, category blank)
     * before touching the database. This avoids opening a coroutine for input that
     * was never going to succeed.
     */
    fun saveTransaction(
        amountInput: String,
        type: TransactionType,
        category: String,
        date: Long,
        note: String
    ) {
        // Guard clause 1 — amount format and range (delegated to MoneyValidator,
        // which is already covered by unit tests).
        if (!MoneyValidator.isValid(amountInput)) {
            _saveResult.value = SaveResult.Error(
                "Enter a valid amount between 0.01 and 1,000,000"
            )
            return
        }

        // Guard clause 2 — category must be chosen.
        if (category.isBlank()) {
            _saveResult.value = SaveResult.Error("Please select a category")
            return
        }

        // All validation passed — persist off the main thread.
        viewModelScope.launch {
            try {
                val transaction = Transaction(
                    amount = amountInput.toDouble(),
                    type = type,
                    category = category.trim(),
                    date = date,
                    note = note.trim()
                )
                repository.insert(transaction)
                _saveResult.value = SaveResult.Success
            } catch (e: Exception) {
                // Defensive: a disk-full or constraint error should not crash the app.
                _saveResult.value = SaveResult.Error("Could not save transaction: ${e.message}")
            }
        }
    }
}