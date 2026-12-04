package com.example.freelancermoneyapp

import com.example.freelancermoneyapp.util.DateUtils
import com.example.freelancermoneyapp.util.MonthYear
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class DateUtilsTest {

    private fun millisAt(year: Int, calendarMonth: Int, day: Int, hour: Int = 12): Long =
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, calendarMonth)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test
    fun `formatDate uses the supplied locale`() {
        val millis = millisAt(2026, Calendar.NOVEMBER, 3)
        assertEquals("03 Nov 2026", DateUtils.formatDate(millis, Locale.UK))
        assertEquals("03 Nov 2026", DateUtils.formatDate(millis, Locale.US))
    }

    @Test
    fun `formatMonth uses the supplied locale`() {
        val november = MonthYear(2026, 11)
        assertEquals("November 2026", DateUtils.formatMonth(november, Locale.UK))
        assertEquals("November 2026", DateUtils.formatMonth(november, Locale.US))
    }

    @Test
    fun `getStartOfMonth is midnight on the first day`() {
        val start = DateUtils.getStartOfMonth(MonthYear(2026, 11))
        val cal = Calendar.getInstance().apply { timeInMillis = start }
        assertEquals(2026, cal.get(Calendar.YEAR))
        assertEquals(Calendar.NOVEMBER, cal.get(Calendar.MONTH))
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
        assertEquals(0, cal.get(Calendar.SECOND))
        assertEquals(0, cal.get(Calendar.MILLISECOND))
    }

    @Test
    fun `getEndOfMonth is the last millisecond of the month`() {
        val end = DateUtils.getEndOfMonth(MonthYear(2026, 11))
        val cal = Calendar.getInstance().apply { timeInMillis = end }
        assertEquals(2026, cal.get(Calendar.YEAR))
        assertEquals(Calendar.NOVEMBER, cal.get(Calendar.MONTH))
        assertEquals(30, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(59, cal.get(Calendar.MINUTE))
        assertEquals(59, cal.get(Calendar.SECOND))
        assertEquals(999, cal.get(Calendar.MILLISECOND))
    }

    @Test
    fun `end of month plus one millisecond is start of next month`() {
        val end = DateUtils.getEndOfMonth(MonthYear(2026, 11))
        val nextStart = DateUtils.getStartOfMonth(MonthYear(2026, 12))
        assertEquals(nextStart, end + 1)
    }

    @Test
    fun `February in a leap year ends on the 29th`() {
        val end = DateUtils.getEndOfMonth(MonthYear(2024, 2))
        val cal = Calendar.getInstance().apply { timeInMillis = end }
        assertEquals(29, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(Calendar.FEBRUARY, cal.get(Calendar.MONTH))
    }

    @Test
    fun `February in a common year ends on the 28th`() {
        val end = DateUtils.getEndOfMonth(MonthYear(2025, 2))
        val cal = Calendar.getInstance().apply { timeInMillis = end }
        assertEquals(28, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(Calendar.FEBRUARY, cal.get(Calendar.MONTH))
    }

    @Test
    fun `getStartOfCurrentMonth matches start of MonthYear now`() {
        assertEquals(
            DateUtils.getStartOfMonth(MonthYear.now()),
            DateUtils.getStartOfCurrentMonth()
        )
    }

    @Test
    fun `start of month is before end of month`() {
        val month = MonthYear(2026, 4)
        assertTrue(DateUtils.getStartOfMonth(month) < DateUtils.getEndOfMonth(month))
    }
}
