package com.example.freelancermoneyapp.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Formats monetary values for display.
 *
 * REFACTORING NOTE: Extracted to a single class to prevent "Duplicate Code" — the list
 * screen, summary cards, and (later) the CSV exporter all need currency formatting.
 * Follows the same pattern as DateUtils: one source of truth for one concern.
 *
 * Locale is read at call time (defaulting to Locale.getDefault()) so a device locale
 * change is honoured rather than frozen at class-init. A fresh NumberFormat is created
 * each time because NumberFormat is not thread-safe.
 */
object CurrencyFormatter {

    /** Returns a locale-appropriate currency string, e.g. "£42.50". */
    fun format(amount: Double, locale: Locale = Locale.getDefault()): String =
        NumberFormat.getCurrencyInstance(locale).format(amount)

    /**
     * Two-decimal plain amount for form fields, always using a '.' decimal separator
     * so the value round-trips through MoneyValidator / String.toDouble().
     */
    fun formatPlain(amount: Double): String = String.format(Locale.US, "%.2f", amount)
}
