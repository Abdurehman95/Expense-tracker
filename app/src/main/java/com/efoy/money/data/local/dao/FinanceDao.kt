package com.efoy.money.data.local.dao

import androidx.room.*
import com.efoy.money.data.local.entity.BudgetEntity
import com.efoy.money.data.local.entity.SavingsGoalEntity
import com.efoy.money.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("SELECT SUM(amount) FROM transactions WHERE isIncome = 1")
    fun getTotalIncome(): Flow<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE isIncome = 0")
    fun getTotalExpenses(): Flow<Double?>

    // Budgets
    @Query("SELECT * FROM budgets")
    fun getAllBudgets(): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: BudgetEntity)

    @Update
    suspend fun updateBudget(budget: BudgetEntity)

    @Delete
    suspend fun deleteBudget(budget: BudgetEntity)

    // Savings
    @Query("SELECT * FROM savings_goals")
    fun getAllSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(goal: SavingsGoalEntity)

    @Update
    suspend fun updateSavingsGoal(goal: SavingsGoalEntity)

    @Delete
    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity)

    // Achievements
    @Query("SELECT * FROM achievements ORDER BY dateEarned DESC")
    fun getAllAchievements(): Flow<List<com.efoy.money.data.local.entity.AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: com.efoy.money.data.local.entity.AchievementEntity)

    // User Stats
    @Query("SELECT * FROM user_stats WHERE userId = :userId")
    fun getUserStats(userId: String = "current_user"): Flow<com.efoy.money.data.local.entity.UserStatsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateUserStats(stats: com.efoy.money.data.local.entity.UserStatsEntity)

    // Reports & Filtering
    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getTransactionsInRange(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE isIncome = 0 AND date BETWEEN :startDate AND :endDate GROUP BY category")
    fun getSpendingByCategoryInRange(startDate: Long, endDate: Long): Flow<List<CategorySpending>>
}

data class CategorySpending(
    val category: String,
    val total: Double
)
