package com.efoy.money.presentation.budgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efoy.money.presentation.components.BudgetBar
import com.efoy.money.presentation.components.EfoyBottomNav
import com.efoy.money.presentation.theme.PrimaryGreen
import com.efoy.money.presentation.viewmodel.BudgetViewModel
import com.efoy.money.utils.CurrencyUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    onNavigate: (String) -> Unit,
    viewModel: BudgetViewModel,
    settingsViewModel: com.efoy.money.presentation.viewmodel.SettingsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val settingsState by settingsViewModel.state.collectAsState()
    val currency = settingsState.currency
    var showDialog by remember { mutableStateOf(false) }
    var budgetToDelete by remember { mutableStateOf<com.efoy.money.data.local.entity.BudgetEntity?>(null) }

    Scaffold(
        bottomBar = {
            EfoyBottomNav(currentRoute = "budgets", onNavigate = onNavigate)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = PrimaryGreen,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Budget")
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
            Text(
                text = "Budget",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )

            // ⚠️ Insufficient Balance Warning Banner
            if (state.isOverIncome) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = Color(0xFFFFF3E0),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFF57C00),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Insufficient Balance",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF57C00),
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Your total budget (${com.efoy.money.utils.CurrencyUtils.formatCurrency(state.totalBudget, currency)}) exceeds your income (${com.efoy.money.utils.CurrencyUtils.formatCurrency(state.totalIncome, currency)}).",
                                color = Color(0xFF795548),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Total Budget Card
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "TOTAL BUDGET",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = CurrencyUtils.formatCurrency(state.totalBudget, currency),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "↙ ${String.format("%.1f", if (state.totalBudget > 0) (state.totalSpent / state.totalBudget * 100) else 0.0)}% USED THIS MONTH",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.totalSpent > state.totalBudget) Color(0xFFEF5350) else PrimaryGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "DAILY AVG", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text(text = CurrencyUtils.formatCurrency(state.dailyAverage, currency), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text(text = "tracked daily", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "REMAINING", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text(text = CurrencyUtils.formatCurrency(state.remainingBalance, currency), style = MaterialTheme.typography.titleLarge, color = if (state.remainingBalance > 0) PrimaryGreen else Color(0xFFEF5350), fontWeight = FontWeight.Bold)
                        Text(text = "${state.daysLeft} days left", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
            }


            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Categories",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (state.budgets.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(text = "No budgets set for this month", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            } else {
                state.budgets.forEach { budget ->
                    BudgetBar(
                        label = budget.category,
                        used = budget.spentAmount.toFloat(),
                        total = budget.limitAmount.toFloat(),
                        color = if (budget.spentAmount > budget.limitAmount) Color(0xFFEF5350) else PrimaryGreen,
                        currency = currency,
                        onDelete = { budgetToDelete = budget }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
            
            
            Spacer(modifier = Modifier.height(32.dp))
        }

        if (showDialog) {
            AddBudgetDialog(
                currentTotalBudget = state.totalBudget,
                totalIncome = state.totalIncome,
                currency = currency,
                onDismiss = { showDialog = false },
                onAdd = { category, limit ->
                    viewModel.addBudget(category, limit)
                    showDialog = false
                }
            )
        }

        if (budgetToDelete != null) {
            AlertDialog(
                onDismissRequest = { budgetToDelete = null },
                title = { Text("Delete Budget", fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to delete the budget for \"${budgetToDelete!!.category}\"? This will stop tracking limits for this category.") },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteBudget(budgetToDelete!!)
                            budgetToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Delete", color = Color.White) }
                },
                dismissButton = {
                    TextButton(onClick = { budgetToDelete = null }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBudgetDialog(
    currentTotalBudget: Double,
    totalIncome: Double,
    currency: String = "USD / ETB",
    onDismiss: () -> Unit,
    onAdd: (String, Double) -> Unit
) {
    val expenseCategories = listOf("Grocery", "Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Other")
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(expenseCategories[0]) }
    var limit by remember { mutableStateOf("") }

    // Computed validation
    val limitValue = limit.toDoubleOrNull() ?: 0.0
    val projectedTotal = currentTotalBudget + limitValue
    val insufficientBalance = totalIncome > 0.0 && projectedTotal > totalIncome
    val canCreate = limitValue > 0.0 && !insufficientBalance

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Budget", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
        containerColor = MaterialTheme.colorScheme.surface,
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = selectedCategory,
                        onValueChange = {},
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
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
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        expenseCategories.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(text = selectionOption, color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    selectedCategory = selectionOption
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                // Limit Amount Field
                OutlinedTextField(
                    value = limit,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) limit = it },
                    label = { Text("Limit Amount") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    isError = insufficientBalance,
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = if (insufficientBalance) Color(0xFFEF5350) else PrimaryGreen,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        errorBorderColor = Color(0xFFEF5350)
                    )
                )

                // Insufficient Balance inline error
                if (insufficientBalance) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFEBEE))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFEF5350),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Insufficient Balance",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF5350),
                                fontSize = 12.sp
                            )
                            Text(
                                text = "Limit exceeds available income by ${com.efoy.money.utils.CurrencyUtils.formatCurrency(projectedTotal - totalIncome, currency)}.",
                                color = Color(0xFFB71C1C),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Income info helper text
                if (totalIncome > 0.0) {
                    Text(
                        text = "Available to budget: ${com.efoy.money.utils.CurrencyUtils.formatCurrency((totalIncome - currentTotalBudget).coerceAtLeast(0.0), currency)}",
                        fontSize = 12.sp,
                        color = if (insufficientBalance) Color(0xFFEF5350) else PrimaryGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (canCreate) onAdd(selectedCategory, limitValue) },
                enabled = canCreate,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    "Create",
                    color = if (canCreate) Color.Black else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    )
}
