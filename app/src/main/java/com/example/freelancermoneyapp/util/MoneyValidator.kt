package com.example.freelancermoneyapp.util

object MoneyValidator {
    private const val MIN_AMOUNT = 0.01
    private const val MAX_AMOUNT = 1_000_000.0

    fun isValid(amountInput: String): Boolean {
        val value = amountInput.toDoubleOrNull() ?: return false
        return value in MIN_AMOUNT..MAX_AMOUNT
    }
}