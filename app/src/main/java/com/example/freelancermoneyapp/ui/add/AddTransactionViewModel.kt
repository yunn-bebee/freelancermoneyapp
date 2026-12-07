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
 * ViewModel for the Add / Edit Transaction screen.
 *
 * Supports two modes, distinguished by the presence of `editingId`:
 *  - Add mode:  editingId == null → insert()
 *  - Edit mode: editingId != null → update() with the same id
 *
 * DESIGN NOTE (single screen for both operations): Add and Edit share the same fields,
 * the same validation, and the same layout — so they share the same ViewModel and
 * Activity. The only difference is which repository method is called at the end. That
 * eliminates "Duplicate Code" bad smell: two nearly-identical screens would be a
 * maintenance nightmare when the form changes.
 */
class AddTransactionViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    /**
     * Typed save errors so the ViewModel never hardcodes user-facing strings.
     * The Activity maps each variant to a string resource.
     */
    sealed class SaveError {
        data object InvalidAmount : SaveError()
        data object MissingCategory : SaveError()
        data class SaveFailed(val causeMessage: String?) : SaveError()
    }

    sealed class SaveResult {
        data object Success : SaveResult()
        data class Error(val error: SaveError) : SaveResult()
    }

    private val _saveResult = MutableLiveData<SaveResult>()
    val saveResult: LiveData<SaveResult> = _saveResult

    /** Populated in edit mode; observed by the Activity to pre-fill the form. */
    private val _loadedTransaction = MutableLiveData<Transaction?>()
    val loadedTransaction: LiveData<Transaction?> = _loadedTransaction

    /** null = add mode; non-null = edit mode. */
    private var editingId: Long? = null

    /** True when the screen is in edit mode — used by the Activity to set the title. */
    val isEditMode: Boolean
        get() = editingId != null

    /**
     * Loads an existing transaction for editing.
     * Called from the Activity's onCreate when the Intent carries an id.
     */
    fun loadForEdit(id: Long, restored: Boolean = false) {
        editingId = id
        if (restored) return // keep what the user has already typed
        viewModelScope.launch {
            _loadedTransaction.value = repository.getById(id)
        }
    }

    /** Stops a recreated Activity from re-applying the stored values. */
    fun onFormPopulated() {
        _loadedTransaction.value = null
    }

    fun saveTransaction(
        amountInput: String,
        type: TransactionType,
        category: String,
        date: Long,
        note: String
    ) {
        if (!MoneyValidator.isValid(amountInput)) {
            _saveResult.value = SaveResult.Error(SaveError.InvalidAmount)
            return
        }
        if (category.isBlank()) {
            _saveResult.value = SaveResult.Error(SaveError.MissingCategory)
            return
        }

        viewModelScope.launch {
            try {
                val transaction = Transaction(
                    id = editingId ?: 0,          // 0 triggers Room autoGenerate in add mode
                    amount = amountInput.toDouble(),
                    type = type,
                    category = category.trim(),
                    date = date,
                    note = note.trim()
                )

                // The branch that makes this class serve both screens.
                if (editingId != null) {
                    repository.update(transaction)
                } else {
                    repository.insert(transaction)
                }
                _saveResult.value = SaveResult.Success
            } catch (e: Exception) {
                _saveResult.value = SaveResult.Error(SaveError.SaveFailed(e.message))
            }
        }
    }
}