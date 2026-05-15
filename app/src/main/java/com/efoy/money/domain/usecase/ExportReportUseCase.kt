package com.efoy.money.domain.usecase

import com.efoy.money.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ExportReportUseCase @Inject constructor(
    private val repository: FinanceRepository
) {
    suspend fun generateCsv(): String {
        val transactions = repository.getAllTransactions().first()
        val builder = StringBuilder()
        builder.append("Date,Title,Category,Amount,Type\n")
        
        transactions.forEach { t ->
            val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date(t.date))
            val type = if (t.isIncome) "Income" else "Expense"
            builder.append("$date,${t.title},${t.category},${t.amount},$type\n")
        }
        
        return builder.toString()
    }
    
    suspend fun generateSummaryText(): String {
        val transactions = repository.getAllTransactions().first()
        val income = transactions.filter { it.isIncome }.sumOf { it.amount }
        val expense = transactions.filter { !it.isIncome }.sumOf { it.amount }
        
        return """
            EFOY MONEY MANAGER - FINANCIAL SUMMARY
            Generated on: ${java.util.Date()}
            ------------------------------------
            Total Income: $income
            Total Expenses: $expense
            Net Savings: ${income - expense}
            ------------------------------------
            Total Transactions: ${transactions.size}
        """.trimIndent()
    }
}
