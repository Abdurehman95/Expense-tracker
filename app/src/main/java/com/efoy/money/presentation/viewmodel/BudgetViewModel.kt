package com.efoy.money.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efoy.money.data.local.entity.BudgetEntity
import com.efoy.money.domain.repository.FinanceRepository
import com.efoy.money.domain.usecase.AddBudgetUseCase
import com.efoy.money.domain.usecase.DeleteBudgetUseCase
import com.efoy.money.domain.usecase.GetBudgetsUseCase
import com.efoy.money.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetState(
    val budgets: List<BudgetEntity> = emptyList(),
    val totalBudget: Double = 0.0,
    val totalSpent: Double = 0.0,
    val totalIncome: Double = 0.0,
    val remainingBalance: Double = 0.0,
    val dailyAverage: Double = 0.0,
    val daysLeft: Int = 0,
    val isOverIncome: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val getBudgetsUseCase: GetBudgetsUseCase,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val addBudgetUseCase: AddBudgetUseCase,
    private val deleteBudgetUseCase: DeleteBudgetUseCase,
    private val repository: FinanceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BudgetState())
    val state = _state.asStateFlow()

    init {
        loadBudgets()
    }

    private fun loadBudgets() {
        viewModelScope.launch {
            combine(
                getBudgetsUseCase(),
                getTransactionsUseCase(),
                repository.getTotalIncome()
            ) { budgets, transactions, incomeNullable ->
                val totalIncome = incomeNullable ?: 0.0
                val calendar = java.util.Calendar.getInstance()

                // Calculate spent amounts dynamically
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

                val totalBudget = dynamicBudgets.sumOf { it.limitAmount }
                val totalSpent = dynamicBudgets.sumOf { it.spentAmount }
                val remaining = totalBudget - totalSpent

                val currentDay = calendar.get(java.util.Calendar.DAY_OF_MONTH)
                val daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
                val daysLeft = daysInMonth - currentDay

                val dailyAvg = if (currentDay > 0) totalSpent / currentDay else 0.0

                BudgetState(
                    budgets = dynamicBudgets,
                    totalBudget = totalBudget,
                    totalSpent = totalSpent,
                    totalIncome = totalIncome,
                    remainingBalance = remaining,
                    dailyAverage = dailyAvg,
                    daysLeft = daysLeft,
                    isOverIncome = totalBudget > totalIncome && totalIncome > 0.0,
                    isLoading = false
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun addBudget(category: String, limit: Double) {
        val calendar = java.util.Calendar.getInstance()
        viewModelScope.launch {
            addBudgetUseCase(
                BudgetEntity(
                    category = category,
                    limitAmount = limit,
                    month = calendar.get(java.util.Calendar.MONTH) + 1,
                    year = calendar.get(java.util.Calendar.YEAR)
                )
            )
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            deleteBudgetUseCase(budget)
        }
    }
}
