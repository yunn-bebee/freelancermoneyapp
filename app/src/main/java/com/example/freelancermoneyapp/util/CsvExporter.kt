package com.example.freelancermoneyapp.util

import com.example.freelancermoneyapp.data.local.entity.Transaction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Builds a CSV string from a list of transactions.
 * Handles notes that contain quotes or commas by wrapping them in quotes
 * and escaping internal quotes.
 */
object CsvExporter {

    private val dateFormat = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    fun toCsv(transactions: List<Transaction>): String {
        val sb = StringBuilder()
        sb.append("Date,Type,Category,Amount,Note\n")
        transactions.forEach { t ->
            val date = dateFormat.get()?.format(Date(t.date)) ?: ""
            val note = escapeCsv(t.note)
            sb.append("$date,${t.type},${t.category},${t.amount},$note\n")
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val cleaned = value.replace("\n", " ").replace("\r", " ")
        return if (cleaned.contains(',') || cleaned.contains('"') || cleaned.contains('\n')) {
            "\"${cleaned.replace("\"", "\"\"")}\""
        } else {
            cleaned
        }
    }
}
