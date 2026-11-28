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

    private val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val monthFormatter = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    fun formatDate(epochMillis: Long): String = dateFormatter.format(Date(epochMillis))

    /** Renders the given month as "November 2026". */
    fun formatMonth(monthYear: MonthYear): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, monthYear.year)
            set(Calendar.MONTH, monthYear.month - 1) // Calendar months are 0-based
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return monthFormatter.format(cal.time)
    }

    /** First millisecond of the given month (inclusive). */
    fun getStartOfMonth(monthYear: MonthYear): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, monthYear.year)
            set(Calendar.MONTH, monthYear.month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** Last millisecond of the given month (inclusive). */
    fun getEndOfMonth(monthYear: MonthYear): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, monthYear.year)
            set(Calendar.MONTH, monthYear.month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, 1)                 // jump to first of next month
            add(Calendar.MILLISECOND, -1)          // back 1 ms → last of current month
        }.timeInMillis
    }

    /** Convenience for AddTransactionActivity — start of the current calendar month. */
    fun getStartOfCurrentMonth(): Long = getStartOfMonth(MonthYear.now())
}