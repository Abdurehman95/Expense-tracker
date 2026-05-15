package com.efoy.money.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efoy.money.data.local.entity.BudgetEntity
import com.efoy.money.domain.usecase.AddBudgetUseCase
import com.efoy.money.domain.usecase.GetBudgetsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetState(
    val budgets: List<BudgetEntity> = emptyList(),
    val totalBudget: Double = 0.0,
    val totalSpent: Double = 0.0,
    val remainingBalance: Double = 0.0,
    val dailyAverage: Double = 0.0,
    val daysLeft: Int = 0,
    val isLoading: Boolean = false
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val getBudgetsUseCase: GetBudgetsUseCase,
    private val addBudgetUseCase: AddBudgetUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(BudgetState())
    val state = _state.asStateFlow()

    init {
        loadBudgets()
    }

    private fun loadBudgets() {
        viewModelScope.launch {
            getBudgetsUseCase().collect { budgets ->
                val totalBudget = budgets.sumOf { it.limitAmount }
                val totalSpent = budgets.sumOf { it.spentAmount }
                val remaining = totalBudget - totalSpent
                
                val calendar = java.util.Calendar.getInstance()
                val currentDay = calendar.get(java.util.Calendar.DAY_OF_MONTH)
                val daysInMonth = calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
                val daysLeft = daysInMonth - currentDay
                
                val dailyAvg = if (currentDay > 0) totalSpent / currentDay else 0.0

                _state.update { it.copy(
                    budgets = budgets,
                    totalBudget = totalBudget,
                    totalSpent = totalSpent,
                    remainingBalance = remaining,
                    dailyAverage = dailyAvg,
                    daysLeft = daysLeft
                ) }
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
}
