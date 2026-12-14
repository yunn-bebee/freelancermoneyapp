package com.example.freelancermoneyapp

import com.example.freelancermoneyapp.util.CurrencyFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyFormatterTest {

    @Test
    fun `format shows whole kyat with no decimals`() {
        val formatted = CurrencyFormatter.format(42500.0, Locale.US)
        assertTrue(formatted.contains("42,500"))
        assertFalse(formatted.contains("."))
    }

    @Test
    fun `format zero amount has no decimals`() {
        val formatted = CurrencyFormatter.format(0.0, Locale.US)
        assertTrue(formatted.contains("0"))
        assertFalse(formatted.contains("."))
    }

    @Test
    fun `format groups thousands`() {
        assertTrue(CurrencyFormatter.format(1_000_000.0, Locale.US).contains("1,000,000"))
    }

    @Test
    fun `formatPlain writes a whole number with no grouping`() {
        assertEquals("10", CurrencyFormatter.formatPlain(10.0))
        assertEquals("1000", CurrencyFormatter.formatPlain(1000.0))
        assertEquals("1000000000", CurrencyFormatter.formatPlain(1_000_000_000.0))
    }

    @Test
    fun `whole amounts add up exactly`() {
        val total = (1..1000).sumOf { 100_000.0 + it }
        assertEquals(100_500_500.0, total, 0.0)
    }
}
