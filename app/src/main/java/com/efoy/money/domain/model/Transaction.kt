package com.efoy.money.domain.model

data class Transaction(
    val id: Int? = null,
    val title: String,
    val amount: Double,
    val category: String,
    val date: Long,
    val isIncome: Boolean,
    val description: String = "",
    val accountType: String = "Cash",
    val isRecurring: Boolean = false,
    val recurringType: String? = null,
    val tags: String = ""
)
