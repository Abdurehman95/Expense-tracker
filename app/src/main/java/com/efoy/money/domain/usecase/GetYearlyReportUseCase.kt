package com.efoy.money.domain.usecase

import com.efoy.money.domain.model.Transaction
import com.efoy.money.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject

class GetYearlyReportUseCase @Inject constructor(
    private val repository: FinanceRepository
) {
    operator fun invoke(year: Int): Flow<YearlyReport> {
        val calendar = Calendar.getInstance()
        calendar.set(year, Calendar.JANUARY, 1, 0, 0, 0)
        val start = calendar.timeInMillis
        calendar.set(year, Calendar.DECEMBER, 31, 23, 59, 59)
        val end = calendar.timeInMillis

        return repository.getTransactionsInRange(start, end).map { transactions ->
            val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
            val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
            val savings = totalIncome - totalExpense
            
            val monthlySpending = transactions.filter { !it.isIncome }
                .groupBy { 
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = it.date
                    cal.get(Calendar.MONTH)
                }
                .mapValues { it.value.sumOf { t -> t.amount } }

            YearlyReport(
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                totalSavings = savings,
                monthlySpending = monthlySpending
            )
        }
    }
}

data class YearlyReport(
    val totalIncome: Double,
    val totalExpense: Double,
    val totalSavings: Double,
    val monthlySpending: Map<Int, Double>
)
