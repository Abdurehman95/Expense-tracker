package com.efoy.money.domain.usecase

import com.efoy.money.data.local.entity.SavingsGoalEntity
import com.efoy.money.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSavingsGoalsUseCase @Inject constructor(
    private val repository: FinanceRepository
) {
    operator fun invoke(): Flow<List<SavingsGoalEntity>> {
        return repository.getAllSavingsGoals()
    }
}
