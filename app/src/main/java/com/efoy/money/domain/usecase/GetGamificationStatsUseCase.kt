package com.efoy.money.domain.usecase

import com.efoy.money.data.local.entity.AchievementEntity
import com.efoy.money.data.local.entity.UserStatsEntity
import com.efoy.money.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetGamificationStatsUseCase @Inject constructor(
    private val repository: FinanceRepository
) {
    operator fun invoke(): Flow<GamificationData> {
        return combine(
            repository.getUserStats(),
            repository.getAllAchievements(),
            repository.getAllTransactions()
        ) { stats, achievements, transactions ->
            // If stats is null, create initial stats
            val currentStats = stats ?: UserStatsEntity()
            
            // Calculate Rank based on level
            val rank = when {
                currentStats.currentLevel >= 10 -> "Wealth Master"
                currentStats.currentLevel >= 7 -> "Budget Guru"
                currentStats.currentLevel >= 4 -> "Smart Saver"
                else -> "Financial Novice"
            }

            GamificationData(
                stats = currentStats.copy(rankTitle = rank),
                achievements = achievements,
                nextLevelXp = currentStats.currentLevel * 500,
                progressToNextLevel = (currentStats.totalXp % 500) / 500f
            )
        }
    }
}

data class GamificationData(
    val stats: UserStatsEntity,
    val achievements: List<AchievementEntity>,
    val nextLevelXp: Int,
    val progressToNextLevel: Float
)
