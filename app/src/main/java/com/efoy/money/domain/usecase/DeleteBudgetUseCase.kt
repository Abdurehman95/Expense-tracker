package com.efoy.money.domain.usecase

import com.efoy.money.data.local.entity.BudgetEntity
import com.efoy.money.domain.repository.FinanceRepository
import javax.inject.Inject

class DeleteBudgetUseCase @Inject constructor(
    private val repository: FinanceRepository
) {
    suspend operator fun invoke(budget: BudgetEntity) {
        repository.deleteBudget(budget)
    }
}
