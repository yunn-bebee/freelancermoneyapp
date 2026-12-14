package com.example.freelancermoneyapp.util

/**
 * Validates amounts typed by the user.
 *
 * The app is designed for Myanmar kyat, which has no practical decimal unit, so only whole
 * amounts are accepted. A Double holds whole numbers of this size exactly, so totals cannot
 * drift through rounding.
 */
object MoneyValidator {
    private const val MIN_AMOUNT = 1L
    private const val MAX_AMOUNT = 1_000_000_000L

    fun isValid(amountInput: String): Boolean {
        val value = amountInput.toLongOrNull() ?: return false
        return value in MIN_AMOUNT..MAX_AMOUNT
    }
}
