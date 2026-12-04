package com.example.freelancermoneyapp

import com.example.freelancermoneyapp.util.MonthYear
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class MonthYearTest {

    @Test
    fun `previous month stays in the same year`() {
        assertEquals(MonthYear(2026, 2), MonthYear(2026, 3).previous())
    }

    @Test
    fun `previous month rolls from January to December of the prior year`() {
        assertEquals(MonthYear(2025, 12), MonthYear(2026, 1).previous())
    }

    @Test
    fun `next month stays in the same year`() {
        assertEquals(MonthYear(2026, 12), MonthYear(2026, 11).next())
    }

    @Test
    fun `next month rolls from December to January of the next year`() {
        assertEquals(MonthYear(2027, 1), MonthYear(2026, 12).next())
    }

    @Test
    fun `now reflects the current calendar month`() {
        val cal = Calendar.getInstance()
        val expected = MonthYear(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        assertEquals(expected, MonthYear.now())
    }

    @Test
    fun `previous then next returns the original month`() {
        val original = MonthYear(2026, 1)
        assertEquals(original, original.previous().next())
    }
}
