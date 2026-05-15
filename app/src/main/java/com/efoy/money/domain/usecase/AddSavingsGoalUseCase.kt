package com.efoy.money.domain.usecase

import com.efoy.money.data.local.entity.SavingsGoalEntity
import com.efoy.money.domain.repository.FinanceRepository
import javax.inject.Inject

class AddSavingsGoalUseCase @Inject constructor(
    private val repository: FinanceRepository
) {
    suspend operator fun invoke(goal: SavingsGoalEntity) {
        repository.insertSavingsGoal(goal)
    }
}
