package com.efoy.money.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.efoy.money.data.local.dao.FinanceDao
import com.efoy.money.data.local.entity.BudgetEntity
import com.efoy.money.data.local.entity.SavingsGoalEntity
import com.efoy.money.data.local.entity.TransactionEntity

import com.efoy.money.data.local.entity.AchievementEntity
import com.efoy.money.data.local.entity.UserStatsEntity

@Database(
    entities = [
        TransactionEntity::class, 
        BudgetEntity::class, 
        SavingsGoalEntity::class,
        AchievementEntity::class,
        UserStatsEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class EfoyDatabase : RoomDatabase() {
    abstract val financeDao: FinanceDao
}
