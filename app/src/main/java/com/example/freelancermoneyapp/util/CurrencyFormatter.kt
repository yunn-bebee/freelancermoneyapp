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
 * Uses Locale.getDefault() so the app adapts to the device locale automatically
 * (e.g. "£1,000.00" on UK, "$1,000.00" on US) — no hardcoded currency symbols.
 */
object CurrencyFormatter {

    private val formatter: NumberFormat = NumberFormat.getCurrencyInstance(Locale.getDefault())

    /** Returns a locale-appropriate currency string, e.g. "£42.50". */
    fun format(amount: Double): String = formatter.format(amount)
}