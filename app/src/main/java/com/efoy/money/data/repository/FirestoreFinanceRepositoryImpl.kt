package com.efoy.money.data.repository

import com.efoy.money.data.local.entity.BudgetEntity
import com.efoy.money.data.local.entity.SavingsGoalEntity
import com.efoy.money.domain.model.Transaction
import com.efoy.money.domain.repository.FinanceRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreFinanceRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : FinanceRepository {

    private val userId: String? get() = auth.currentUser?.uid
    private val userDoc get() = userId?.let { firestore.collection("users").document(it) }

    override fun getAllTransactions(): Flow<List<Transaction>> = callbackFlow {
        val doc = userDoc
        if (doc == null) {
            trySend(emptyList())
            return@callbackFlow
        }

        val subscription = doc.collection("transactions")
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val transactions = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(TransactionData::class.java)?.toDomain()
                } ?: emptyList()
                trySend(transactions)
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun insertTransaction(transaction: Transaction) {
        val collection = userDoc?.collection("transactions") ?: return
        val existingQuery = collection.whereEqualTo("date", transaction.date).get().await()
        if (!existingQuery.isEmpty) {
            existingQuery.documents.forEach { doc ->
                doc.reference.set(TransactionData.fromDomain(transaction)).await()
            }
        } else {
            collection.add(TransactionData.fromDomain(transaction)).await()
        }
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        val query = userDoc?.collection("transactions")
            ?.whereEqualTo("title", transaction.title)
            ?.whereEqualTo("amount", transaction.amount)
            ?.whereEqualTo("date", transaction.date)
            ?.get()?.await()
        query?.documents?.forEach { doc ->
            doc.reference.delete().await()
        }
    }

    override fun getTotalIncome(): Flow<Double?> {
        return getAllTransactions().map { transactions ->
            transactions.filter { it.isIncome }.sumOf { it.amount }
        }
    }

    override fun getTotalExpenses(): Flow<Double?> {
        return getAllTransactions().map { transactions ->
            transactions.filter { !it.isIncome }.sumOf { it.amount }
        }
    }

    override fun getAllBudgets(): Flow<List<BudgetEntity>> = callbackFlow {
        val doc = userDoc
        if (doc == null) {
            trySend(emptyList())
            return@callbackFlow
        }

        val subscription = doc.collection("budgets")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val budgets = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(BudgetData::class.java)?.toEntity()
                } ?: emptyList()
                trySend(budgets)
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun insertBudget(budget: BudgetEntity) {
        userDoc?.collection("budgets")?.add(BudgetData.fromEntity(budget))?.await()
    }

    override suspend fun deleteBudget(budget: BudgetEntity) {
        val query = userDoc?.collection("budgets")
            ?.whereEqualTo("category", budget.category)
            ?.whereEqualTo("month", budget.month)
            ?.whereEqualTo("year", budget.year)
            ?.get()?.await()
        query?.documents?.forEach { doc ->
            doc.reference.delete().await()
        }
    }

    override fun getAllSavingsGoals(): Flow<List<SavingsGoalEntity>> = callbackFlow {
        val doc = userDoc
        if (doc == null) {
            trySend(emptyList())
            return@callbackFlow
        }

        val subscription = doc.collection("savings_goals")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val goals = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(SavingsGoalData::class.java)?.toEntity()
                } ?: emptyList()
                trySend(goals)
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun insertSavingsGoal(goal: SavingsGoalEntity) {
        val collection = userDoc?.collection("savings_goals") ?: return
        val existing = collection.whereEqualTo("title", goal.title).get().await()
        if (!existing.isEmpty) {
            existing.documents.forEach { doc -> doc.reference.set(SavingsGoalData.fromEntity(goal)).await() }
        } else {
            collection.add(SavingsGoalData.fromEntity(goal)).await()
        }
    }

    override suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        val query = userDoc?.collection("savings_goals")
            ?.whereEqualTo("title", goal.title)
            ?.get()?.await()
        query?.documents?.forEach { doc -> doc.reference.delete().await() }
    }

    override fun getAllAchievements(): Flow<List<com.efoy.money.data.local.entity.AchievementEntity>> = callbackFlow {
        val doc = userDoc
        if (doc == null) {
            trySend(emptyList())
            return@callbackFlow
        }
        val subscription = doc.collection("achievements")
            .orderBy("dateEarned", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val achievements = snapshot?.documents?.mapNotNull { d ->
                    d.toObject(AchievementData::class.java)?.toEntity()
                } ?: emptyList()
                trySend(achievements)
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun insertAchievement(achievement: com.efoy.money.data.local.entity.AchievementEntity) {
        userDoc?.collection("achievements")?.document(achievement.id)?.set(AchievementData.fromEntity(achievement))?.await()
    }

    override fun getUserStats(): Flow<com.efoy.money.data.local.entity.UserStatsEntity?> = callbackFlow {
        val doc = userDoc
        if (doc == null) {
            trySend(null)
            return@callbackFlow
        }
        val subscription = doc.collection("stats").document("current")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.toObject(UserStatsData::class.java)?.toEntity())
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun updateUserStats(stats: com.efoy.money.data.local.entity.UserStatsEntity) {
        userDoc?.collection("stats")?.document("current")?.set(UserStatsData.fromEntity(stats))?.await()
    }

    override fun getTransactionsInRange(startDate: Long, endDate: Long): Flow<List<Transaction>> {
        return getAllTransactions().map { transactions ->
            transactions.filter { it.date in startDate..endDate }
        }
    }

    override fun getSpendingByCategoryInRange(startDate: Long, endDate: Long): Flow<List<com.efoy.money.data.local.dao.CategorySpending>> {
        return getAllTransactions().map { transactions ->
            transactions.filter { !it.isIncome && it.date in startDate..endDate }
                .groupBy { it.category }
                .map { (cat, list) -> com.efoy.money.data.local.dao.CategorySpending(cat, list.sumOf { it.amount }) }
        }
    }
}

data class AchievementData(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val dateEarned: Long = 0,
    val xpReward: Int = 0,
    val category: String = ""
) {
    fun toEntity() = com.efoy.money.data.local.entity.AchievementEntity(id, title, description, null, dateEarned, xpReward, category)
    companion object {
        fun fromEntity(a: com.efoy.money.data.local.entity.AchievementEntity) = AchievementData(a.id, a.title, a.description, a.dateEarned, a.xpReward, a.category)
    }
}

data class UserStatsData(
    val totalXp: Int = 0,
    val currentLevel: Int = 1,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val rankTitle: String = ""
) {
    fun toEntity() = com.efoy.money.data.local.entity.UserStatsEntity(totalXp = totalXp, currentLevel = currentLevel, currentStreak = currentStreak, longestStreak = longestStreak, rankTitle = rankTitle)
    companion object {
        fun fromEntity(s: com.efoy.money.data.local.entity.UserStatsEntity) = UserStatsData(s.totalXp, s.currentLevel, s.currentStreak, s.longestStreak, s.rankTitle)
    }
}

// Data classes for Firestore serialization
data class TransactionData(
    val title: String = "",
    val amount: Double = 0.0,
    val category: String = "",
    val date: Long = 0,
    val income: Boolean = false,
    val description: String = ""
) {
    fun toDomain() = Transaction(
        id = null,
        title = title,
        amount = amount,
        category = category,
        date = date,
        isIncome = income,
        description = description
    )
    companion object {
        fun fromDomain(t: Transaction) = TransactionData(
            t.title,
            t.amount,
            t.category,
            t.date,
            t.isIncome,
            t.description
        )
    }
}

data class BudgetData(
    val category: String = "",
    val limitAmount: Double = 0.0,
    val spentAmount: Double = 0.0,
    val month: Int = 0,
    val year: Int = 0
) {
    fun toEntity() = BudgetEntity(category = category, limitAmount = limitAmount, spentAmount = spentAmount, month = month, year = year)
    companion object {
        fun fromEntity(b: BudgetEntity) = BudgetData(b.category, b.limitAmount, b.spentAmount, b.month, b.year)
    }
}

data class SavingsGoalData(
    val title: String = "",
    val targetAmount: Double = 0.0,
    val currentAmount: Double = 0.0,
    val deadline: Long? = null,
    val category: String = ""
) {
    fun toEntity() = SavingsGoalEntity(title = title, targetAmount = targetAmount, currentAmount = currentAmount, deadline = deadline, category = category)
    companion object {
        fun fromEntity(s: SavingsGoalEntity) = SavingsGoalData(s.title, s.targetAmount, s.currentAmount, s.deadline, s.category)
    }
}
