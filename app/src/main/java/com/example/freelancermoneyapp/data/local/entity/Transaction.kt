package com.example.freelancermoneyapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val date: Long, // Stored as epoch milliseconds
    val note: String = ""
)

enum class TransactionType {
    INCOME,
    EXPENSE
}