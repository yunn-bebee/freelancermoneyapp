package com.example.freelancermoneyapp

import com.example.freelancermoneyapp.data.local.entity.Transaction
import com.example.freelancermoneyapp.data.local.entity.TransactionType
import com.example.freelancermoneyapp.util.CsvExporter
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvExporterTest {

    @Test
    fun emptyListProducesHeaderOnly() {
        val csv = CsvExporter.toCsv(emptyList())
        assertTrue(csv.startsWith("Date,Type,Category,Amount,Note"))
        assertTrue(csv.lines().size <= 2) // header + possible empty line
    }

    @Test
    fun simpleTransaction() {
        val t = Transaction(
            id = 1,
            amount = 100.0,
            type = TransactionType.INCOME,
            category = "Client",
            date = 0L,
            note = "Simple note"
        )
        val csv = CsvExporter.toCsv(listOf(t))
        assertTrue(csv.contains("INCOME,Client,100.0,Simple note"))
    }

    @Test
    fun noteWithCommaIsQuoted() {
        val t = Transaction(
            id = 1,
            amount = 50.0,
            type = TransactionType.EXPENSE,
            category = "Travel",
            date = 0L,
            note = "Taxi, hotel"
        )
        val csv = CsvExporter.toCsv(listOf(t))
        assertTrue(csv.contains("\"Taxi, hotel\""))
    }

    @Test
    fun noteWithQuoteIsEscaped() {
        val t = Transaction(
            id = 1,
            amount = 25.0,
            type = TransactionType.EXPENSE,
            category = "Other",
            date = 0L,
            note = "Said \"hello\""
        )
        val csv = CsvExporter.toCsv(listOf(t))
        assertTrue(csv.contains("\"Said \"\"hello\"\"\""))
    }
}
