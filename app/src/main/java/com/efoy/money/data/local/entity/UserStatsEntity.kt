package com.efoy.money.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey
    val userId: String = "current_user", // Single user for now
    val totalXp: Int = 0,
    val currentLevel: Int = 1,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastTransactionDate: Long = 0,
    val totalSavings: Double = 0.0,
    val budgetsMetCount: Int = 0,
    val rankTitle: String = "Financial Novice"
)
