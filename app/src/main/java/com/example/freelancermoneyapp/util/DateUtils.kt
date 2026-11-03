package com.example.freelancermoneyapp.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Centralised date handling.
 *
 * REFACTORING NOTE: Extracting this into a utility class prevents "Duplicate Code"
 * bad smells. Date formatting will be needed in the list screen, the summary cards,
 * and the export feature. Without this class, the same SimpleDateFormat logic would
 * be copy-pasted in 3+ places and would drift out of sync over time.
 */
object DateUtils {

    /** Human-readable format used across the UI, e.g. "03 Nov 2026". */
    private val displayFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    /**
     * Converts epoch milliseconds into a readable date string.
     * @param epochMillis timestamp stored in the database
     */
    fun formatDate(epochMillis: Long): String = displayFormatter.format(Date(epochMillis))

    /**
     * Returns the epoch millis for 00:00:00 on the first day of the current month.
     * Used by the summary queries so "this month" is well-defined.
     */
    fun getStartOfCurrentMonth(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }
}