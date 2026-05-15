package com.efoy.money.domain.usecase

import com.efoy.money.domain.model.Transaction
import com.efoy.money.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AddTransactionUseCase @Inject constructor(
    private val repository: FinanceRepository
) {
    suspend operator fun invoke(transaction: Transaction) {
        repository.insertTransaction(transaction)
        
        // Gamification Logic
        val stats = repository.getUserStats().first() ?: com.efoy.money.data.local.entity.UserStatsEntity()
        val newXp = stats.totalXp + 10
        val newLevel = (newXp / 500) + 1
        
        repository.updateUserStats(stats.copy(
            totalXp = newXp,
            currentLevel = newLevel,
            currentStreak = stats.currentStreak + 1 // Simplified streak logic
        ))
    }
}
