package com.efoy.money.data.repository

import com.efoy.money.data.local.dao.FinanceDao
import com.efoy.money.data.local.entity.BudgetEntity
import com.efoy.money.data.local.entity.SavingsGoalEntity
import com.efoy.money.data.local.entity.TransactionEntity
import com.efoy.money.domain.model.Transaction
import com.efoy.money.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FinanceRepositoryImpl @Inject constructor(
    private val dao: FinanceDao
) : FinanceRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> {
        return dao.getAllTransactions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertTransaction(transaction: Transaction) {
        dao.insertTransaction(transaction.toEntity())
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        dao.deleteTransaction(transaction.toEntity())
    }

    override fun getTotalIncome(): Flow<Double?> = dao.getTotalIncome()

    override fun getTotalExpenses(): Flow<Double?> = dao.getTotalExpenses()

    override fun getAllBudgets(): Flow<List<BudgetEntity>> = dao.getAllBudgets()

    override suspend fun insertBudget(budget: BudgetEntity) {
        dao.insertBudget(budget)
    }

    override suspend fun deleteBudget(budget: BudgetEntity) {
        dao.deleteBudget(budget)
    }

    override fun getAllSavingsGoals(): Flow<List<SavingsGoalEntity>> = dao.getAllSavingsGoals()

    override suspend fun insertSavingsGoal(goal: SavingsGoalEntity) {
        dao.insertSavingsGoal(goal)
    }

    override suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        dao.deleteSavingsGoal(goal)
    }

    override fun getAllAchievements(): Flow<List<com.efoy.money.data.local.entity.AchievementEntity>> = dao.getAllAchievements()

    override suspend fun insertAchievement(achievement: com.efoy.money.data.local.entity.AchievementEntity) {
        dao.insertAchievement(achievement)
    }

    override fun getUserStats(): Flow<com.efoy.money.data.local.entity.UserStatsEntity?> = dao.getUserStats()

    override suspend fun updateUserStats(stats: com.efoy.money.data.local.entity.UserStatsEntity) {
        dao.updateUserStats(stats)
    }

    override fun getTransactionsInRange(startDate: Long, endDate: Long): Flow<List<Transaction>> {
        return dao.getTransactionsInRange(startDate, endDate).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getSpendingByCategoryInRange(startDate: Long, endDate: Long): Flow<List<com.efoy.money.data.local.dao.CategorySpending>> {
        return dao.getSpendingByCategoryInRange(startDate, endDate)
    }
}

// Mappers
fun TransactionEntity.toDomain() = Transaction(
    id = id,
    title = title,
    amount = amount,
    category = category,
    date = date,
    isIncome = isIncome,
    description = description,
    accountType = accountType,
    isRecurring = isRecurring,
    recurringType = recurringType,
    tags = tags
)

fun Transaction.toEntity() = TransactionEntity(
    id = id ?: 0,
    title = title,
    amount = amount,
    category = category,
    date = date,
    isIncome = isIncome,
    description = description,
    accountType = accountType,
    isRecurring = isRecurring,
    recurringType = recurringType,
    tags = tags
)
