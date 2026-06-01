package com.efoy.money.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efoy.money.domain.model.Transaction
import com.efoy.money.domain.repository.FinanceRepository
import com.efoy.money.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryBalance(
    val category: String,
    val totalIncome: Double,
    val totalExpense: Double,
    val remaining: Double
)

data class HomeState(
    val transactions: List<Transaction> = emptyList(),
    val budgets: List<com.efoy.money.data.local.entity.BudgetEntity> = emptyList(),
    val savingsGoals: List<com.efoy.money.data.local.entity.SavingsGoalEntity> = emptyList(),
    val totalBalance: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpenses: Double = 0.0,
    val healthScore: Int = 0,
    val healthStatus: String = "POOR",
    val healthInsight: String = "",
    val remainingBudget: Double = 0.0,
    val dailyAverage: Double = 0.0,
    val monthlySavings: Double = 0.0,
    val spendingTrend: String = "STABLE", // UP, DOWN, STABLE
    val financialInsights: List<String> = emptyList(),
    val categoryBalances: List<CategoryBalance> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val repository: FinanceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            
            combine(
                getTransactionsUseCase(),
                repository.getTotalIncome(),
                repository.getTotalExpenses(),
                repository.getAllBudgets(),
                repository.getAllSavingsGoals()
            ) { transactions, income, expenses, budgets, savings ->
                val incomeVal = income ?: 0.0
                val expensesVal = expenses ?: 0.0
                val balance = incomeVal - expensesVal

                // Dynamically calculate spent amount for each budget
                val calendar = java.util.Calendar.getInstance()
                val currentMonth = calendar.get(java.util.Calendar.MONTH) + 1
                val currentYear = calendar.get(java.util.Calendar.YEAR)

                val dynamicBudgets = budgets.map { budget ->
                    val spent = transactions.filter { tx ->
                        !tx.isIncome && 
                        tx.category.equals(budget.category, ignoreCase = true) &&
                        run {
                            val txCal = java.util.Calendar.getInstance()
                            txCal.timeInMillis = tx.date
                            (txCal.get(java.util.Calendar.MONTH) + 1) == budget.month &&
                            txCal.get(java.util.Calendar.YEAR) == budget.year
                        }
                    }.sumOf { it.amount }
                    budget.copy(spentAmount = spent)
                }

                // Calculate Health Score (Savings rate based)
                val savingsRate = if (incomeVal > 0) ((incomeVal - expensesVal) / incomeVal * 100).toInt() else 0
                val score = (savingsRate.coerceIn(0, 100) * 0.8 + 20).toInt()
                
                val status = when {
                    score >= 85 -> "EXCELLENT"
                    score >= 70 -> "GOOD"
                    score >= 40 -> "RISKY"
                    else -> "CRITICAL"
                }
                
                val healthInsight = when {
                    score >= 85 -> "Your financial health is top-notch! Keep saving."
                    score >= 70 -> "Looking good! You're building solid wealth."
                    score >= 40 -> "Your spending is getting close to your income limit."
                    else -> "Warning: You are spending more than you earn. Take action!"
                }

                // New Stats
                val totalBudget = dynamicBudgets.sumOf { it.limitAmount }
                val totalSpentOnBudgets = dynamicBudgets.sumOf { it.spentAmount }
                val remainingBudget = (totalBudget - totalSpentOnBudgets).coerceAtLeast(0.0)
                
                val currentDay = calendar.get(java.util.Calendar.DAY_OF_MONTH)
                val dailyAverage = if (currentDay > 0) expensesVal / currentDay else 0.0
                
                val monthlySavings = (incomeVal - expensesVal).coerceAtLeast(0.0)
                
                // Trend logic (Mocking for now)
                val spendingTrend = if (expensesVal > 5000) "UP" else if (expensesVal < 1000) "DOWN" else "STABLE"
                
                val financialInsights = mutableListOf<String>()
                if (expensesVal > incomeVal * 0.8) financialInsights.add("You spent 80% of your income this month.")
                if (totalSpentOnBudgets > totalBudget * 0.9) financialInsights.add("You are close to exceeding your total budget.")
                if (savingsRate > 20) financialInsights.add("Great job! You saved more than 20% of your income.")

                // Calculate Category Balances (Income - Expense for each category)
                val transactionCategories = transactions.map { it.category }.distinct()
                val allCategories = (transactionCategories + listOf("Grocery", "Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Salary", "Freelancing", "Investment", "Gift", "Other")).distinct()
                val categoryBalances = allCategories.map { cat ->
                    val catIncome = transactions.filter { it.category == cat && it.isIncome }.sumOf { it.amount }
                    val catExpense = transactions.filter { it.category == cat && !it.isIncome }.sumOf { it.amount }
                    CategoryBalance(
                        category = cat,
                        totalIncome = catIncome,
                        totalExpense = catExpense,
                        remaining = catIncome - catExpense
                    )
                }

                HomeState(
                    transactions = transactions,
                    budgets = dynamicBudgets,
                    savingsGoals = savings,
                    monthlyIncome = incomeVal,
                    monthlyExpenses = expensesVal,
                    totalBalance = balance,
                    healthScore = score,
                    healthStatus = status,
                    healthInsight = healthInsight,
                    remainingBudget = remainingBudget,
                    dailyAverage = dailyAverage,
                    monthlySavings = monthlySavings,
                    spendingTrend = spendingTrend,
                    financialInsights = financialInsights,
                    categoryBalances = categoryBalances,
                    isLoading = false
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }
    
    fun addSampleTransaction() {
        viewModelScope.launch {
            repository.insertTransaction(
                Transaction(
                    title = "Sample Income",
                    amount = 1000.0,
                    category = "Salary",
                    date = System.currentTimeMillis(),
                    isIncome = true
                )
            )
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun editTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }
}
