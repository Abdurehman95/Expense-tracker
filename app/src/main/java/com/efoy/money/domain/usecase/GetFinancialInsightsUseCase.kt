package com.efoy.money.domain.usecase

import com.efoy.money.domain.model.Transaction
import com.efoy.money.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetFinancialInsightsUseCase @Inject constructor(
    private val repository: FinanceRepository
) {
    operator fun invoke(): Flow<List<FinancialInsight>> {
        return repository.getAllTransactions().map { transactions ->
            val insights = mutableListOf<FinancialInsight>()
            
            if (transactions.isEmpty()) return@map emptyList<FinancialInsight>()

            // 1. Unusual Spending Detection
            val recentExpenses = transactions.filter { !it.isIncome }.take(10)
            val avgExpense = transactions.filter { !it.isIncome }.map { it.amount }.average()
            recentExpenses.firstOrNull()?.let { last ->
                if (last.amount > avgExpense * 2) {
                    insights.add(FinancialInsight(
                        title = "High Spending Alert",
                        description = "Your recent purchase of $${last.amount} is 2x higher than your average.",
                        type = InsightType.WARNING
                    ))
                }
            }

            // 2. Savings Potential
            val totalIncome = transactions.filter { it.isIncome }.sumOf { it.amount }
            val totalExpense = transactions.filter { !it.isIncome }.sumOf { it.amount }
            val savingsRate = if (totalIncome > 0) (totalIncome - totalExpense) / totalIncome else 0.0
            if (savingsRate < 0.1) {
                insights.add(FinancialInsight(
                    title = "Savings Tip",
                    description = "You are saving less than 10% of your income. Consider reducing 'Entertainment' costs.",
                    type = InsightType.TIP
                ))
            } else {
                insights.add(FinancialInsight(
                    title = "Great Job!",
                    description = "Your saving rate is healthy at ${(savingsRate * 100).toInt()}%. Keep it up!",
                    type = InsightType.SUCCESS
                ))
            }

            // 3. Recurring Expense Detection
            val recurringGroups = transactions.filter { !it.isIncome }
                .groupBy { it.title.lowercase() }
                .filter { it.value.size >= 2 }
            if (recurringGroups.isNotEmpty()) {
                val names = recurringGroups.keys.take(2).joinToString(", ")
                insights.add(FinancialInsight(
                    title = "Subscription Detected",
                    description = "We noticed recurring payments for $names. Manage them in the Recurring tab.",
                    type = InsightType.INFO
                ))
            }

            insights
        }
    }
}

data class FinancialInsight(
    val title: String,
    val description: String,
    val type: InsightType
)

enum class InsightType {
    INFO, TIP, WARNING, SUCCESS
}
