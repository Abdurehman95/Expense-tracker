package com.efoy.money.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efoy.money.data.local.entity.SavingsGoalEntity
import com.efoy.money.domain.repository.FinanceRepository
import com.efoy.money.domain.usecase.AddSavingsGoalUseCase
import com.efoy.money.domain.usecase.GetSavingsGoalsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavingsState(
    val goals: List<SavingsGoalEntity> = emptyList(),
    val totalSavings: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val isLoading: Boolean = false
)

@HiltViewModel
class SavingsViewModel @Inject constructor(
    private val getSavingsGoalsUseCase: GetSavingsGoalsUseCase,
    private val addSavingsGoalUseCase: AddSavingsGoalUseCase,
    private val repository: FinanceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SavingsState())
    val state = _state.asStateFlow()

    init {
        loadSavings()
    }

    private fun loadSavings() {
        viewModelScope.launch {
            combine(
                getSavingsGoalsUseCase(),
                repository.getTotalIncome()
            ) { goals, income ->
                val total = goals.sumOf { it.currentAmount }
                SavingsState(
                    goals = goals,
                    totalSavings = total,
                    monthlyIncome = income ?: 0.0
                )
            }.collect { newState ->
                _state.update { newState }
            }
        }
    }

    fun addGoal(title: String, target: Double) {
        viewModelScope.launch {
            addSavingsGoalUseCase(
                SavingsGoalEntity(
                    title = title,
                    targetAmount = target,
                    currentAmount = 0.0
                )
            )
        }
    }

    fun depositToGoal(goal: SavingsGoalEntity, amount: Double) {
        viewModelScope.launch {
            addSavingsGoalUseCase(goal.copy(currentAmount = goal.currentAmount + amount))
        }
    }

    fun updateGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            addSavingsGoalUseCase(goal)
        }
    }

    fun deleteGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(goal)
        }
    }
}
