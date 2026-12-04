package com.example.freelancermoneyapp

import com.example.freelancermoneyapp.util.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class CurrencyFormatterTest {

    @Test
    fun `format uses the US currency symbol and two decimals`() {
        assertEquals("$42.50", CurrencyFormatter.format(42.5, Locale.US))
    }

    @Test
    fun `format zero amount`() {
        assertEquals("$0.00", CurrencyFormatter.format(0.0, Locale.US))
    }

    @Test
    fun `format groups thousands in the US locale`() {
        assertEquals("$1,000.00", CurrencyFormatter.format(1000.0, Locale.US))
    }

    @Test
    fun `format uses the UK pound symbol`() {
        val formatted = CurrencyFormatter.format(42.5, Locale.UK)
        assertTrue(formatted.contains("42.50"))
        assertTrue(formatted.contains("£"))
    }

    @Test
    fun `formatPlain always uses two decimal places`() {
        assertEquals("10.50", CurrencyFormatter.formatPlain(10.5))
        assertEquals("10.00", CurrencyFormatter.formatPlain(10.0))
        assertEquals("0.01", CurrencyFormatter.formatPlain(0.01))
        assertEquals("1000.00", CurrencyFormatter.formatPlain(1000.0))
    }
}
