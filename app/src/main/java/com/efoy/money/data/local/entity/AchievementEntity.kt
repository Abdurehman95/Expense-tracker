package com.efoy.money.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    val id: String, // Unique ID like "7_days_under_budget"
    val title: String,
    val description: String,
    val iconResId: Int? = null,
    val dateEarned: Long,
    val xpReward: Int,
    val category: String // "Savings", "Budget", "Streak", etc.
)
