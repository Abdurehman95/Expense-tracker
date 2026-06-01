package com.efoy.money.utils

object CurrencyUtils {
    fun formatCurrency(amount: Double, currency: String): String {
        val symbol = when (currency) {
            "EUR" -> "€"
            "GBP" -> "£"
            "JPY" -> "¥"
            "CNY" -> "元"
            else -> "$"
        }

        // Mock Conversion Rates (Base: USD / ETB is 1.0)
        val rate = when (currency) {
            "EUR" -> 0.92
            "GBP" -> 0.79
            "JPY" -> 156.2
            "CNY" -> 7.24
            else -> 1.0
        }

        val convertedAmount = amount * rate
        return if (currency == "JPY") {
            "$symbol${String.format("%.0f", convertedAmount)}"
        } else {
            "$symbol${String.format("%.2f", convertedAmount)}"
        }
    }
}
