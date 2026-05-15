package com.efoy.money.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efoy.money.data.local.entity.SavingsGoalEntity
import com.efoy.money.domain.usecase.AddSavingsGoalUseCase
import com.efoy.money.domain.usecase.GetSavingsGoalsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavingsState(
    val goals: List<SavingsGoalEntity> = emptyList(),
    val totalSavings: Double = 0.0,
    val isLoading: Boolean = false
)

@HiltViewModel
class SavingsViewModel @Inject constructor(
    private val getSavingsGoalsUseCase: GetSavingsGoalsUseCase,
    private val addSavingsGoalUseCase: AddSavingsGoalUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SavingsState())
    val state = _state.asStateFlow()

    init {
        loadSavings()
    }

    private fun loadSavings() {
        viewModelScope.launch {
            getSavingsGoalsUseCase().collect { goals ->
                val total = goals.sumOf { it.currentAmount }
                _state.update { it.copy(goals = goals, totalSavings = total) }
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
}
