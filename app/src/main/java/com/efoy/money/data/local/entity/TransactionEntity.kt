package com.efoy.money.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val date: Long, // Timestamp
    val isIncome: Boolean,
    val description: String = "",
    val accountType: String = "Cash", // Cash, Bank, Telebirr, etc.
    val isRecurring: Boolean = false,
    val recurringType: String? = null, // Daily, Weekly, Monthly
    val tags: String = "" // Comma separated tags
)
