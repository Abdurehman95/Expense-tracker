package com.efoy.money.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efoy.money.domain.model.Transaction
import com.efoy.money.domain.usecase.AddTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import com.efoy.money.domain.repository.FinanceRepository
import com.efoy.money.data.local.entity.SavingsGoalEntity

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val addTransactionUseCase: AddTransactionUseCase,
    private val repository: FinanceRepository
) : ViewModel() {

    fun addTransaction(
        title: String,
        amount: Double,
        category: String,
        isIncome: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            addTransactionUseCase(
                Transaction(
                    id = null,
                    title = title,
                    amount = amount,
                    category = category,
                    date = System.currentTimeMillis(),
                    isIncome = isIncome,
                    description = ""
                )
            )
            
            if (isIncome) {
                val savingsAmount = amount * 0.20
                val goals = repository.getAllSavingsGoals().firstOrNull() ?: emptyList()
                val autoGoal = goals.find { it.title == "Auto 20% Savings" }
                if (autoGoal != null) {
                    repository.insertSavingsGoal(autoGoal.copy(currentAmount = autoGoal.currentAmount + savingsAmount))
                } else {
                    repository.insertSavingsGoal(
                        SavingsGoalEntity(
                            title = "Auto 20% Savings",
                            targetAmount = amount * 10,
                            currentAmount = savingsAmount,
                            category = "Automatic",
                            note = "Automatically saves 20% of your income",
                            iconName = "auto_awesome"
                        )
                    )
                }
            }
            
            onSuccess()
        }
    }
}
