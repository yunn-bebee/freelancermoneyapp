package com.example.freelancermoneyapp.util

import java.util.Calendar

/**
 * Lightweight (year, month) value class — API 24 compatible.
 *
 * Why this exists: java.time.YearMonth requires API 26, but the project's minSdk is 24.
 * Rather than enabling core library desugaring (which adds a runtime dependency and a
 * Gradle flag), we use this small immutable class that mirrors the two operations the
 * app needs: previous() and next(), both handling year rollover correctly.
 */
data class MonthYear(val year: Int, val month: Int) {

    /** Returns the previous month. Rolls over from January (1) to December of year-1. */
    fun previous(): MonthYear =
        if (month == 1) MonthYear(year - 1, 12) else MonthYear(year, month - 1)

    /** Returns the next month. Rolls over from December (12) to January of year+1. */
    fun next(): MonthYear =
        if (month == 12) MonthYear(year + 1, 1) else MonthYear(year, month + 1)

    companion object {
        /** Today's month, using Calendar.MONTH (0-based) → MonthYear.month (1-based). */
        fun now(): MonthYear {
            val cal = Calendar.getInstance()
            return MonthYear(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        }
    }
}