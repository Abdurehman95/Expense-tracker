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
import androidx.compose.ui.graphics.drawscope.Stroke
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.efoy.money.R
import androidx.compose.ui.text.input.KeyboardType
import com.efoy.money.domain.model.Transaction
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.text.style.TextAlign

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddTransaction: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel,
    settingsViewModel: com.efoy.money.presentation.viewmodel.SettingsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val settingsState by settingsViewModel.state.collectAsState()
    val currency = settingsState.currency

    var selectedCategoryForDetails by remember { mutableStateOf<com.efoy.money.presentation.viewmodel.CategoryBalance?>(null) }
    var selectedCategoryIsIncome by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<Transaction?>(null) }
    var showAllTransactions by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }

    val transactionsForCategory = remember(selectedCategoryForDetails, state.transactions) {
        selectedCategoryForDetails?.let { cb ->
            state.transactions.filter {
                it.category.equals(cb.category, ignoreCase = true) &&
                it.isIncome == selectedCategoryIsIncome
            }
        } ?: emptyList()
    }

    if (editingTransaction != null) {
        EditTransactionDialog(
            transaction = editingTransaction!!,
            onDismiss = { editingTransaction = null },
            onSave = { updatedTx ->
                viewModel.editTransaction(updatedTx)
                editingTransaction = null
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "Efoy Money Logo",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.size(80.dp).clip(CircleShape)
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

                // Balance Card — currency-aware
                BalanceCard(
                    totalBalance = com.efoy.money.utils.CurrencyUtils.formatCurrency(state.totalBalance, currency),
                    monthlyIncome = com.efoy.money.utils.CurrencyUtils.formatCurrency(state.monthlyIncome, currency),
                    monthlyExpenses = com.efoy.money.utils.CurrencyUtils.formatCurrency(state.monthlyExpenses, currency),
                    remainingBudget = com.efoy.money.utils.CurrencyUtils.formatCurrency(state.remainingBudget, currency)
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
                    spendingTrend = state.spendingTrend,
                    currency = currency
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Financial Insights
                InsightsSection(state.financialInsights)

                Spacer(modifier = Modifier.height(24.dp))

                // Charts - clicking a category sets selectedCategoryForDetails
                ChartsSection(
                    categoryBalances = state.categoryBalances,
                    currency = currency,
                    onCategoryClick = { categoryBalance, isIncome ->
                        selectedCategoryForDetails = categoryBalance
                        selectedCategoryIsIncome = isIncome
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Budget Usage
                BudgetSection(budgets = state.budgets, currency = currency)

                Spacer(modifier = Modifier.height(24.dp))

                // Savings Goals
                SavingsSection(goals = state.savingsGoals, currency = currency)

                Spacer(modifier = Modifier.height(24.dp))

                // Recent Transactions header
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
                    IconButton(onClick = { showAllTransactions = !showAllTransactions }) {
                        Icon(
                            imageVector = if (showAllTransactions) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Toggle Transactions",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (state.transactions.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(text = "No transactions yet", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                } else {
                    // When collapsed show first 4; when expanded show all
                    val visibleTransactions = if (showAllTransactions) state.transactions else state.transactions.take(4)

                    visibleTransactions.forEach { transaction ->
                        TransactionItem(
                            title = transaction.title,
                            category = transaction.category,
                            date = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(transaction.date)),
                            amount = com.efoy.money.utils.CurrencyUtils.formatCurrency(transaction.amount, currency),
                            isIncome = transaction.isIncome,
                            icon = getCategoryIcon(transaction.category, transaction.isIncome),
                            iconBackgroundColor = getCategoryColor(transaction.category)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (state.transactions.size > 4) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAllTransactions = !showAllTransactions }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (showAllTransactions) "Show Less" else "View All (${state.transactions.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (showAllTransactions) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        // Full-screen animated overlay for category analytics details
        AnimatedVisibility(
            visible = selectedCategoryForDetails != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            selectedCategoryForDetails?.let { cb ->
                CategoryDetailFullScreen(
                    category = cb.category,
                    isIncome = selectedCategoryIsIncome,
                    transactions = transactionsForCategory,
                    currency = currency,
                    onClose = { selectedCategoryForDetails = null },
                    onDeleteTransaction = { tx ->
                        transactionToDelete = tx
                    },
                    onEditTransaction = { tx ->
                        editingTransaction = tx
                        selectedCategoryForDetails = null
                    }
                )
            }
        }

        if (transactionToDelete != null) {
            AlertDialog(
                onDismissRequest = { transactionToDelete = null },
                title = { Text("Delete Transaction", fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to delete this transaction for \"${transactionToDelete!!.title}\" of \$${String.format("%.2f", transactionToDelete!!.amount)}?") },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteTransaction(transactionToDelete!!)
                            transactionToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Delete", color = Color.White) }
                },
                dismissButton = {
                    TextButton(onClick = { transactionToDelete = null }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }
            )
        }
    }
}


@Composable
fun BudgetSection(budgets: List<com.efoy.money.data.local.entity.BudgetEntity>, currency: String = "USD / ETB") {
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
fun SavingsSection(goals: List<com.efoy.money.data.local.entity.SavingsGoalEntity>, currency: String = "USD / ETB") {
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
fun QuickStatsSection(dailyAverage: Double, monthlySavings: Double, spendingTrend: String, currency: String = "USD / ETB") {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard(
            label = "Daily Avg",
            value = com.efoy.money.utils.CurrencyUtils.formatCurrency(dailyAverage, currency),
            icon = Icons.Filled.ArrowUpward,
            color = Color(0xFF64B5F6),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Savings",
            value = com.efoy.money.utils.CurrencyUtils.formatCurrency(monthlySavings, currency),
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
fun ChartsSection(
    categoryBalances: List<com.efoy.money.presentation.viewmodel.CategoryBalance>,
    currency: String = "USD / ETB",
    onCategoryClick: (com.efoy.money.presentation.viewmodel.CategoryBalance, Boolean) -> Unit
) {
    var selectedTab by remember { mutableStateOf("Income") } // "Income" or "Expense"
    
    val isShowingIncome = selectedTab == "Income"
    
    val activeBalances = if (isShowingIncome) {
        categoryBalances.filter { it.totalIncome > 0 }.sortedByDescending { it.totalIncome }
    } else {
        categoryBalances.filter { it.totalExpense > 0 }.sortedByDescending { it.totalExpense }
    }
    
    val totalDisplay = if (isShowingIncome) {
        activeBalances.sumOf { it.totalIncome }
    } else {
        activeBalances.sumOf { it.totalExpense }
    }
    
    Column {
        Text(
            text = "Analytics Overview",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Segmented Toggle Control for Income vs Expense
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val tabs = listOf("Income", "Expense")
                    tabs.forEach { tab ->
                        val isSelected = selectedTab == tab
                        val background = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                        val contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(background)
                                .clickable { selectedTab = tab }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = contentColor
                            )
                        }
                    }
                }
                
                // Large Doughnut Chart
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 32.dp.toPx() // Thick visual representation like in mockup image
                        if (totalDisplay > 0) {
                            var currentStartAngle = -90f
                            activeBalances.forEach { balance ->
                                val amount = if (isShowingIncome) balance.totalIncome else balance.totalExpense
                                val sweep = (amount / totalDisplay * 360f).toFloat()
                                drawArc(
                                    color = getCategoryColor(balance.category),
                                    startAngle = currentStartAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth)
                                )
                                currentStartAngle += sweep
                            }
                        } else {
                            // Empty State fallback grey circle
                            drawCircle(
                                color = Color.Gray.copy(alpha = 0.2f),
                                radius = size.minDimension / 2 - strokeWidth / 2,
                                style = Stroke(width = strokeWidth)
                            )
                        }
                    }
                    
                    // Display current remaining net total in the center
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = com.efoy.money.utils.CurrencyUtils.formatCurrency(totalDisplay, currency),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 28.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isShowingIncome) "Total Income" else "Total Expenses",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Dynamic category list items underneath
                if (activeBalances.isEmpty()) {
                    Text(
                        text = if (isShowingIncome) "No income transactions recorded yet." else "No expense transactions recorded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    var showAll by remember(selectedTab) { mutableStateOf(false) }
                    val visibleBalances = if (showAll) activeBalances else activeBalances.take(3)

                    visibleBalances.forEach { balance ->
                        val amount = if (isShowingIncome) balance.totalIncome else balance.totalExpense
                        val percentage = if (totalDisplay > 0) (amount / totalDisplay * 100).toInt() else 0
                        
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { onCategoryClick(balance, isShowingIncome) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(getCategoryColor(balance.category)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getCategoryIcon(balance.category, isShowingIncome),
                                            contentDescription = balance.category,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(
                                        text = balance.category,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$percentage%",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(end = 24.dp)
                                    )
                                    Text(
                                        text = com.efoy.money.utils.CurrencyUtils.formatCurrency(amount, currency),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // View All / Show Less toggle
                    if (activeBalances.size > 3) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAll = !showAll }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (showAll) "Show Less" else "View All (${activeBalances.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (showAll) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getCategoryIcon(category: String, isIncome: Boolean): ImageVector {
    return when (category) {
        // Income-specific icons
        "Paycheck"    -> Icons.Default.AccountBalance
        "Salary"      -> Icons.Default.Payments
        "Freelancing" -> Icons.Default.Work
        "Gift"        -> Icons.Default.Redeem
        "Investment"  -> Icons.Default.ShowChart
        "Interest"    -> Icons.Default.TrendingUp
        // Expense-specific icons
        "Grocery"       -> Icons.Default.ShoppingCart
        "Food"          -> Icons.Default.Restaurant
        "Transport"     -> Icons.Default.DirectionsBus
        "Shopping"      -> Icons.Default.ShoppingBag
        "Bills"         -> Icons.Default.Receipt
        "Entertainment" -> Icons.Default.Movie
        "Health"        -> Icons.Default.Favorite
        else -> if (isIncome) Icons.Default.Payments else Icons.Default.Category
    }
}

fun getCategoryColor(category: String): Color {
    return when (category) {
        // Income colors
        "Paycheck"    -> Color(0xFF26A69A) // Teal
        "Salary"      -> Color(0xFF4DB6AC) // Teal-light
        "Freelancing" -> Color(0xFF7986CB) // Indigo
        "Gift"        -> Color(0xFFF06292) // Pink
        "Investment"  -> Color(0xFF9CCC65) // Light Green
        "Interest"    -> Color(0xFF26C6DA) // Cyan
        // Expense colors
        "Grocery"       -> Color(0xFF4CAF50) // Green
        "Food"          -> Color(0xFFFF8A65) // Coral
        "Transport"     -> Color(0xFFE91E63) // Magenta
        "Shopping"      -> Color(0xFFBA68C8) // Lavender
        "Bills"         -> Color(0xFFE57373) // Red
        "Entertainment" -> Color(0xFFFFD54F) // Gold
        "Health"        -> Color(0xFF81C784) // Green
        else -> Color(0xFF90A4AE) // Blue grey
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailFullScreen(
    category: String,
    isIncome: Boolean,
    transactions: List<Transaction>,
    currency: String = "USD / ETB",
    onClose: () -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onEditTransaction: (Transaction) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "$category Details",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Box(modifier = Modifier.size(48.dp)) // Spacer to balance back button
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No transactions in this category yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(transactions) { tx ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tx.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date(tx.date)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (tx.isIncome) "+${com.efoy.money.utils.CurrencyUtils.formatCurrency(tx.amount, currency)}" else "-${com.efoy.money.utils.CurrencyUtils.formatCurrency(tx.amount, currency)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (tx.isIncome) PrimaryGreen else MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Edit Button
                                    IconButton(
                                        onClick = { onEditTransaction(tx) },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(PrimaryGreen.copy(alpha = 0.15f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = PrimaryGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    
                                    // Delete Button
                                    IconButton(
                                        onClick = { onDeleteTransaction(tx) },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionDialog(
    transaction: Transaction,
    onDismiss: () -> Unit,
    onSave: (Transaction) -> Unit
) {
    var title by remember { mutableStateOf(transaction.title) }
    var amountStr by remember { mutableStateOf(transaction.amount.toString()) }
    var isIncome by remember { mutableStateOf(transaction.isIncome) }
    var category by remember { mutableStateOf(transaction.category) }

    val incomeCategories = listOf("Paycheck", "Gift", "Salary", "Freelancing", "Interest", "Other")
    val expenseCategories = listOf("Grocery", "Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Other")
    val categories = if (isIncome) incomeCategories else expenseCategories

    var categoryExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Transaction",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Description Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                )

                // Amount Input
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amountStr = it },
                    label = { Text("Amount ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                )

                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = category,
                        onValueChange = {},
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = PrimaryGreen,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(16.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(text = selectionOption, color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    category = selectionOption
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountVal = amountStr.toDoubleOrNull() ?: 0.0
                    if (title.isNotEmpty() && amountVal > 0) {
                        onSave(
                            transaction.copy(
                                title = title,
                                amount = amountVal,
                                category = category,
                                isIncome = isIncome
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Save", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllTransactionsDialog(
    transactions: List<Transaction>,
    onDismiss: () -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onEditTransaction: (Transaction) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "All Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f)
            ) {
                if (transactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No transactions recorded yet.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(transactions) { tx ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${tx.category} • ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(tx.date))}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (tx.isIncome) "+$${String.format("%.2f", tx.amount)}" else "-$${String.format("%.2f", tx.amount)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (tx.isIncome) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Edit Button
                                        IconButton(
                                            onClick = { onEditTransaction(tx) },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(PrimaryGreen.copy(alpha = 0.1f), CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = PrimaryGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        
                                        // Delete Button
                                        IconButton(
                                            onClick = { onDeleteTransaction(tx) },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f), CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = PrimaryGreen, fontWeight = FontWeight.Bold)
            }
        }
    )
}

