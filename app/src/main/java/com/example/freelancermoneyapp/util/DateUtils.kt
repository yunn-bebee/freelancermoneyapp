package com.example.freelancermoneyapp.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Date and month helpers — API 24 compatible.
 *
 * Uses java.util.Calendar instead of java.time (which requires API 26+). All month-based
 * calculations route through MonthYear, so callers never touch Calendar directly.
 */
object DateUtils {

    private const val DATE_PATTERN = "dd MMM yyyy"
    private const val MONTH_PATTERN = "MMMM yyyy"

    /**
     * Formats an epoch timestamp as "03 Nov 2026".
     *
     * A new SimpleDateFormat is created on every call: the class is not thread-safe,
     * so a shared instance on this singleton would be a race if two threads formatted
     * a date at once. The locale is read at call time (defaulting to Locale.getDefault())
     * so a device locale change is honoured rather than frozen at class-init.
     */
    fun formatDate(epochMillis: Long, locale: Locale = Locale.getDefault()): String =
        SimpleDateFormat(DATE_PATTERN, locale).format(Date(epochMillis))

    /** Renders the given month as "November 2026". */
    fun formatMonth(monthYear: MonthYear, locale: Locale = Locale.getDefault()): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, monthYear.year)
            set(Calendar.MONTH, monthYear.month - 1) // Calendar months are 0-based
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat(MONTH_PATTERN, locale).format(cal.time)
    }

    /** First millisecond of the given month (inclusive). */
    fun getStartOfMonth(monthYear: MonthYear): Long = startOfMonth(monthYear).timeInMillis

    /** Last millisecond of the given month (inclusive). */
    fun getEndOfMonth(monthYear: MonthYear): Long =
        getStartOfMonth(monthYear.next()) - 1

    private fun startOfMonth(monthYear: MonthYear): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(monthYear.year, monthYear.month - 1, 1)
        }
}
