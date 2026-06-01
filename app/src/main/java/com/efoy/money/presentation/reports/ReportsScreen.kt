package com.efoy.money.presentation.reports

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efoy.money.domain.usecase.InsightType
import com.efoy.money.presentation.components.*
import com.efoy.money.presentation.theme.PrimaryGreen
import com.efoy.money.presentation.viewmodel.ReportsViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    onNavigate: (String) -> Unit,
    viewModel: ReportsViewModel,
    settingsViewModel: com.efoy.money.presentation.viewmodel.SettingsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val settingsState by settingsViewModel.state.collectAsState()
    val currency = settingsState.currency
    val tabs = listOf("Analytics", "Insights", "Gamification", "Export")

    Scaffold(
        bottomBar = {
            EfoyBottomNav(currentRoute = "reports", onNavigate = onNavigate)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Financial Intelligence",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = PrimaryGreen
                )
            }

            // Tab Row
            ScrollableTabRow(
                selectedTabIndex = state.selectedTab,
                containerColor = Color.Transparent,
                contentColor = PrimaryGreen,
                edgePadding = 16.dp,
                divider = {},
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[state.selectedTab]),
                        color = PrimaryGreen
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = state.selectedTab == index,
                        onClick = { viewModel.onTabSelected(index) },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (state.selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // Content
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = state.selectedTab,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                        } else {
                            slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                        }
                    }
                ) { targetTabIndex ->
                    when (targetTabIndex) {
                        0 -> AnalyticsTab(state, currency)
                        1 -> InsightsTab(state, currency)
                        2 -> GamificationTab(state)
                        3 -> ExportTab(state.transactions)
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsTab(state: com.efoy.money.presentation.viewmodel.ReportsState, currency: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ComparisonModule(
            title = "Monthly Expense",
            currentValue = state.totalExpense,
            previousValue = state.prevMonthExpense,
            currency = currency
        )
        Spacer(modifier = Modifier.height(16.dp))
        ComparisonModule(
            title = "Monthly Income",
            currentValue = state.totalIncome,
            previousValue = state.prevMonthIncome,
            currency = currency
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        FintechHeatmap(days = state.intensityData)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(text = "Yearly Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        state.yearlyReport?.let { report ->
            YearlyProgressCard(report, currency)
        }
        
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun InsightsTab(state: com.efoy.money.presentation.viewmodel.ReportsState, currency: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(text = "AI Smart Insights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        if (state.insights.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                Text("Analyzing your patterns... check back tomorrow!", color = Color.Gray)
            }
        } else {
            state.insights.forEach { insight ->
                InsightCard(insight)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Where did my money go?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        // Dynamic Breakdown
        BreakdownCard(state.spendingByCategory, currency)
        
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun GamificationTab(state: com.efoy.money.presentation.viewmodel.ReportsState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        state.gamification?.let { data ->
            UserRankCard(data)
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatSmallCard(title = "Streak", value = "${data.stats.currentStreak} Days", icon = Icons.Default.Whatshot, color = Color(0xFFFF7043))
                StatSmallCard(title = "XP Earned", value = "${data.stats.totalXp}", icon = Icons.Default.Bolt, color = Color(0xFFFFD54F))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "Financial Achievements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            AchievementCard(
                title = "Budget Master",
                description = "Stay under budget for 30 consecutive days.",
                isUnlocked = data.stats.budgetsMetCount >= 30,
                xpReward = 500
            )
            Spacer(modifier = Modifier.height(12.dp))
            AchievementCard(
                title = "Wealth Starter",
                description = "Save your first 1,000 ETB.",
                isUnlocked = data.stats.totalSavings >= 1000,
                xpReward = 200
            )
            Spacer(modifier = Modifier.height(12.dp))
            AchievementCard(
                title = "Debt-Free Champion",
                description = "Clear all your listed liabilities.",
                isUnlocked = false,
                xpReward = 1000
            )
        }
        
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun ExportTab(transactions: List<com.efoy.money.domain.model.Transaction>) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(80.dp), tint = PrimaryGreen)
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Download Financial Reports", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(text = "Export your data into professional documents for tax or personal records.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray, textAlign = TextAlign.Center)
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = { com.efoy.money.utils.ExportUtils.exportTransactionsToPdf(context, transactions) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.Black)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Export Annual PDF", color = Color.Black, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedButton(
            onClick = { com.efoy.money.utils.ExportUtils.exportTransactionsToCsv(context, transactions) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, PrimaryGreen)
        ) {
            Icon(Icons.Default.TableChart, contentDescription = null, tint = PrimaryGreen)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Download Excel (.csv)", color = PrimaryGreen, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InsightCard(insight: com.efoy.money.domain.usecase.FinancialInsight) {
    val color = when(insight.type) {
        InsightType.WARNING -> Color(0xFFEF5350)
        InsightType.SUCCESS -> PrimaryGreen
        InsightType.TIP -> Color(0xFF64B5F6)
        InsightType.INFO -> Color.Gray
    }
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when(insight.type) {
                        InsightType.WARNING -> Icons.Default.Warning
                        InsightType.SUCCESS -> Icons.Default.CheckCircle
                        InsightType.TIP -> Icons.Default.Lightbulb
                        InsightType.INFO -> Icons.Default.Info
                    },
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = insight.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(text = insight.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun UserRankCard(data: com.efoy.money.domain.usecase.GamificationData) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "CURRENT RANK", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text(text = data.stats.rankTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = PrimaryGreen)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Level ${data.stats.currentLevel}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(text = "${data.stats.totalXp % 500} / 500 XP", style = MaterialTheme.typography.labelLarge, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = data.progressToNextLevel,
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                color = PrimaryGreen,
                trackColor = PrimaryGreen.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun YearlyProgressCard(report: com.efoy.money.domain.usecase.YearlyReport, currency: String = "USD / ETB") {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = "Total Savings", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(text = com.efoy.money.utils.CurrencyUtils.formatCurrency(report.totalSavings, currency), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                }
                Icon(Icons.Default.Timeline, contentDescription = null, tint = PrimaryGreen)
            }
            Spacer(modifier = Modifier.height(20.dp))
            // Minimalist bar chart for months
            Row(modifier = Modifier.fillMaxWidth().height(60.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                for (i in 0..11) {
                    val value = report.monthlySpending[i] ?: 0.0
                    val max = report.monthlySpending.values.maxOrNull() ?: 1.0
                    val h = (value / max).toFloat().coerceIn(0.1f, 1f)
                    Box(modifier = Modifier.width(12.dp).fillMaxHeight(h).clip(RoundedCornerShape(4.dp)).background(if (i == Calendar.getInstance().get(Calendar.MONTH)) PrimaryGreen else PrimaryGreen.copy(alpha = 0.3f)))
                }
            }
        }
    }
}

@Composable
fun StatSmallCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.width(160.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun BreakdownCard(spending: List<com.efoy.money.data.local.dao.CategorySpending>, currency: String = "USD / ETB") {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (spending.isEmpty()) {
                Text("No data for this month.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            } else {
                spending.sortedByDescending { it.total }.take(5).forEach { item ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = item.category, style = MaterialTheme.typography.bodyMedium)
                        Text(text = com.efoy.money.utils.CurrencyUtils.formatCurrency(item.total, currency), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                    Divider(color = Color.Gray.copy(alpha = 0.1f))
                }
            }
        }
    }
}
