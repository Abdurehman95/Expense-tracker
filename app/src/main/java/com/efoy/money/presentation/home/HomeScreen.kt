package com.efoy.money.presentation.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efoy.money.presentation.components.*
import com.efoy.money.presentation.theme.PrimaryGreen
import com.efoy.money.presentation.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddTransaction: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        bottomBar = {
            EfoyBottomNav(currentRoute = "home", onNavigate = onNavigate)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTransaction,
                containerColor = PrimaryGreen,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Gray)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Efoy Money",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = PrimaryGreen,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Balance Card
            BalanceCard(
                totalBalance = String.format("%.2f", state.totalBalance),
                monthlyIncome = String.format("%.0f", state.monthlyIncome),
                monthlyExpenses = String.format("%.0f", state.monthlyExpenses),
                remainingBudget = String.format("%.0f", state.remainingBudget)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Financial Health
            FinancialHealthCard(
                score = state.healthScore,
                status = state.healthStatus,
                insight = state.healthInsight
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Stats
            QuickStatsSection(
                dailyAverage = state.dailyAverage,
                monthlySavings = state.monthlySavings,
                spendingTrend = state.spendingTrend
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Financial Insights
            InsightsSection(state.financialInsights)

            Spacer(modifier = Modifier.height(24.dp))

            // Charts
            ChartsSection(state.transactions, state.budgets)

            Spacer(modifier = Modifier.height(24.dp))

            // Budget Usage
            BudgetSection(state.budgets)

            Spacer(modifier = Modifier.height(24.dp))

            // Savings Goals
            SavingsSection(state.savingsGoals)

            Spacer(modifier = Modifier.height(24.dp))

            // Recent Transactions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = "Filter",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (state.transactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(text = "No transactions yet", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            } else {
                state.transactions.take(5).forEach { transaction ->
                    TransactionItem(
                        title = transaction.title,
                        category = transaction.category,
                        date = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(transaction.date)),
                        amount = String.format("%.2f", transaction.amount),
                        isIncome = transaction.isIncome,
                        icon = if (transaction.isIncome) Icons.Default.Payments else Icons.Default.Restaurant,
                        iconBackgroundColor = if (transaction.isIncome) Color(0xFF66BB6A).copy(alpha = 0.1f) else Color(0xFFFF8A65).copy(alpha = 0.1f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun BudgetSection(budgets: List<com.efoy.money.data.local.entity.BudgetEntity>) {
    Column {
        val totalUsed = budgets.sumOf { it.spentAmount }
        val totalLimit = budgets.sumOf { it.limitAmount }
        val percent = if (totalLimit > 0) (totalUsed / totalLimit * 100).toInt() else 0
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Budget Usage",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "$percent% Used",
                style = MaterialTheme.typography.labelMedium,
                color = PrimaryGreen
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        if (budgets.isEmpty()) {
            Text(text = "No budgets set", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), style = MaterialTheme.typography.bodySmall)
        } else {
            budgets.take(3).forEach { budget ->
                BudgetBar(
                    label = budget.category,
                    used = budget.spentAmount.toFloat(),
                    total = budget.limitAmount.toFloat(),
                    color = if (budget.spentAmount > budget.limitAmount) Color(0xFFEF5350) else PrimaryGreen
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun SavingsSection(goals: List<com.efoy.money.data.local.entity.SavingsGoalEntity>) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Savings Goals",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "VIEW ALL",
                style = MaterialTheme.typography.labelMedium,
                color = PrimaryGreen
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        if (goals.isEmpty()) {
            Text(text = "No savings goals", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), style = MaterialTheme.typography.bodySmall)
        } else {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                goals.forEach { goal ->
                    SavingsCard(
                        title = goal.title,
                        saved = goal.currentAmount.toFloat(),
                        goal = goal.targetAmount.toFloat(),
                        icon = Icons.Default.AutoAwesome,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                }
            }
        }
    }
}

@Composable
fun QuickStatsSection(dailyAverage: Double, monthlySavings: Double, spendingTrend: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard(
            label = "Daily Avg",
            value = String.format("$%.0f", dailyAverage),
            icon = Icons.Filled.ArrowUpward,
            color = Color(0xFF64B5F6),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Savings",
            value = String.format("$%.0f", monthlySavings),
            icon = Icons.Filled.Add,
            color = Color(0xFF81C784),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Trend",
            value = spendingTrend,
            icon = if (spendingTrend == "UP") Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
            color = if (spendingTrend == "UP") Color(0xFFE57373) else Color(0xFF81C784),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InsightsSection(insights: List<String>) {
    Column {
        Text(text = "Smart Insights", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        if (insights.isEmpty()) {
            Text(text = "No insights available yet.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), style = MaterialTheme.typography.bodySmall)
        } else {
            insights.forEach { insight ->
                Surface(
                    color = PrimaryGreen.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = insight, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun ChartsSection(transactions: List<com.efoy.money.domain.model.Transaction>, budgets: List<com.efoy.money.data.local.entity.BudgetEntity>) {
    Column {
        Text(text = "Analytics Overview", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // Mock Pie Chart Area
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(80.dp)) {
                        drawArc(color = PrimaryGreen, startAngle = 0f, sweepAngle = 240f, useCenter = true)
                        drawArc(color = Color(0xFF64B5F6), startAngle = 240f, sweepAngle = 80f, useCenter = true)
                        drawArc(color = Color(0xFFE57373), startAngle = 320f, sweepAngle = 40f, useCenter = true)
                    }
                    Text("Spending", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 100.dp))
                }
            }
            // Mock Line Chart Area
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        val points = listOf(0.8f, 0.4f, 0.6f, 0.3f, 0.7f)
                        val width = size.width / (points.size - 1)
                        for (i in 0 until points.size - 1) {
                            drawLine(
                                color = PrimaryGreen,
                                start = androidx.compose.ui.geometry.Offset(i * width, size.height * (1 - points[i])),
                                end = androidx.compose.ui.geometry.Offset((i + 1) * width, size.height * (1 - points[i + 1])),
                                strokeWidth = 3.dp.toPx()
                            )
                        }
                    }
                    Text("Trend", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 100.dp))
                }
            }
        }
    }
}
