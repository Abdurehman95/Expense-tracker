package com.efoy.money.domain.repository

import com.efoy.money.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface FinanceRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    suspend fun insertTransaction(transaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)
    fun getTotalIncome(): Flow<Double?>
    fun getTotalExpenses(): Flow<Double?>

    // Budgets
    fun getAllBudgets(): Flow<List<com.efoy.money.data.local.entity.BudgetEntity>>
    suspend fun insertBudget(budget: com.efoy.money.data.local.entity.BudgetEntity)
    suspend fun deleteBudget(budget: com.efoy.money.data.local.entity.BudgetEntity)

    // Savings
    fun getAllSavingsGoals(): Flow<List<com.efoy.money.data.local.entity.SavingsGoalEntity>>
    suspend fun insertSavingsGoal(goal: com.efoy.money.data.local.entity.SavingsGoalEntity)
    suspend fun deleteSavingsGoal(goal: com.efoy.money.data.local.entity.SavingsGoalEntity)

    // Gamification
    fun getAllAchievements(): Flow<List<com.efoy.money.data.local.entity.AchievementEntity>>
    suspend fun insertAchievement(achievement: com.efoy.money.data.local.entity.AchievementEntity)
    fun getUserStats(): Flow<com.efoy.money.data.local.entity.UserStatsEntity?>
    suspend fun updateUserStats(stats: com.efoy.money.data.local.entity.UserStatsEntity)

    // Reports
    fun getTransactionsInRange(startDate: Long, endDate: Long): Flow<List<Transaction>>
    fun getSpendingByCategoryInRange(startDate: Long, endDate: Long): Flow<List<com.efoy.money.data.local.dao.CategorySpending>>
}
