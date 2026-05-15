package com.efoy.money.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.efoy.money.domain.model.Transaction
import com.efoy.money.domain.usecase.AddTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val addTransactionUseCase: AddTransactionUseCase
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
            onSuccess()
        }
    }
}
