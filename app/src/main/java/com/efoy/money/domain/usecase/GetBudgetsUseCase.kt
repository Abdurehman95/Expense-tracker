package com.efoy.money.domain.usecase

import com.efoy.money.data.local.entity.BudgetEntity
import com.efoy.money.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBudgetsUseCase @Inject constructor(
    private val repository: FinanceRepository
) {
    operator fun invoke(): Flow<List<BudgetEntity>> {
        return repository.getAllBudgets()
    }
}
