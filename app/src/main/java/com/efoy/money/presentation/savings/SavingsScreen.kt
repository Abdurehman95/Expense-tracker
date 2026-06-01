package com.efoy.money.presentation.savings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efoy.money.data.local.entity.SavingsGoalEntity
import com.efoy.money.presentation.components.EfoyBottomNav
import com.efoy.money.presentation.theme.PrimaryGreen
import com.efoy.money.presentation.viewmodel.SavingsViewModel
import com.efoy.money.utils.CurrencyUtils


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(
    onNavigate: (String) -> Unit,
    viewModel: SavingsViewModel,
    settingsViewModel: com.efoy.money.presentation.viewmodel.SettingsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val settingsState by settingsViewModel.state.collectAsState()
    val currency = settingsState.currency
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var selectedGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = { EfoyBottomNav(currentRoute = "savings", onNavigate = onNavigate) },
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
                    text = "Savings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))

                // Total Savings Card
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("TOTAL SAVINGS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text(
                            text = CurrencyUtils.formatCurrency(state.totalSavings, currency),
                            style = MaterialTheme.typography.displaySmall,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Across ${state.goals.size} active goals", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 50/30/20 Rule Strategy Card
                if (state.monthlyIncome > 0) {
                    val needs = state.monthlyIncome * 0.50
                    val wants = state.monthlyIncome * 0.30
                    val savingsTarget = state.monthlyIncome * 0.20

                    Surface(
                        color = PrimaryGreen.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("50/30/20 Smart Strategy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Based on your ${CurrencyUtils.formatCurrency(state.monthlyIncome, currency)} income", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(16.dp))

                            listOf(
                                Triple("50% Needs", needs, Color(0xFF42A5F5)),
                                Triple("30% Wants", wants, Color(0xFFFF7043)),
                                Triple("20% Savings", savingsTarget, PrimaryGreen)
                            ).forEach { (label, amount, color) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                    Text(
                                        text = "${CurrencyUtils.formatCurrency(amount, currency)}/mo",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = color
                                    )
                                }
                                if (label == "50% Needs") {
                                    Text("  Bills, Grocery, Transport, Rent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 22.dp, bottom = 4.dp))
                                } else if (label == "30% Wants") {
                                    Text("  Entertainment, Shopping, Dining", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 22.dp, bottom = 4.dp))
                                } else {
                                    Text("  Direct to your active savings goals", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 22.dp, bottom = 4.dp))
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Your Goals Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Your Goals", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                    Text("${state.goals.size} active", style = MaterialTheme.typography.labelMedium, color = PrimaryGreen)
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (state.goals.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No savings goals yet", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                } else {
                    state.goals.forEach { goal ->
                        val progress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).coerceIn(0.0, 1.0) else 0.0

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { selectedGoal = goal },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(goal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${CurrencyUtils.formatCurrency(goal.currentAmount, currency)} / ${CurrencyUtils.formatCurrency(goal.targetAmount, currency)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))) {
                                        Box(modifier = Modifier.fillMaxWidth(progress.toFloat()).height(6.dp).clip(RoundedCornerShape(3.dp)).background(if (progress >= 1.0) PrimaryGreen else Color(0xFF64B5F6)))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${(progress * 100).toInt()}% complete", style = MaterialTheme.typography.labelSmall, color = if (progress >= 1.0) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                // Circle progress
                                Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val strokeW = 5.dp.toPx()
                                        drawArc(Color.Gray.copy(alpha = 0.15f), 0f, 360f, false, style = Stroke(strokeW, cap = StrokeCap.Round))
                                        drawArc(if (progress >= 1.0) PrimaryGreen else Color(0xFF64B5F6), -90f, (progress * 360f).toFloat(), false, style = Stroke(strokeW, cap = StrokeCap.Round))
                                    }
                                    Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }

                        if (progress >= 1.0) {
                            Text("🎉 Goal reached! Excellent work!", style = MaterialTheme.typography.labelSmall, color = PrimaryGreen, modifier = Modifier.padding(start = 12.dp, bottom = 4.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Add New Goal
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .clickable { showAddGoalDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(color = PrimaryGreen.copy(alpha = 0.15f), shape = CircleShape, modifier = Modifier.size(44.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryGreen)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Add New Goal", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        // Full-screen Goal Detail Overlay
        AnimatedVisibility(
            visible = selectedGoal != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            selectedGoal?.let { goal ->
                GoalDetailScreen(
                    goal = goal,
                    currency = currency,
                    onClose = { selectedGoal = null },
                    onDeposit = { amount ->
                        viewModel.depositToGoal(goal, amount)
                        selectedGoal = null
                    },
                    onEdit = {
                        editingGoal = goal
                        showEditDialog = true
                    },
                    onDelete = {
                        showDeleteConfirm = goal
                    }
                )
            }
        }
    }

    // Dialogs
    if (showAddGoalDialog) {
        AddGoalDialog(
            onDismiss = { showAddGoalDialog = false },
            onAdd = { title, target ->
                viewModel.addGoal(title, target)
                showAddGoalDialog = false
            }
        )
    }

    if (showEditDialog && editingGoal != null) {
        EditGoalDialog(
            goal = editingGoal!!,
            onDismiss = { showEditDialog = false; editingGoal = null },
            onSave = { updated ->
                viewModel.updateGoal(updated)
                showEditDialog = false
                editingGoal = null
                selectedGoal = null
            }
        )
    }

    if (showDeleteConfirm != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Delete Goal", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete \"${showDeleteConfirm!!.title}\"? This cannot be undone.") },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteGoal(showDeleteConfirm!!)
                        showDeleteConfirm = null
                        selectedGoal = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailScreen(
    goal: SavingsGoalEntity,
    currency: String = "USD / ETB",
    onClose: () -> Unit,
    onDeposit: (Double) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var depositAmount by remember { mutableStateOf("") }
    val progress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).coerceIn(0.0, 1.0) else 0.0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("Goal Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryGreen)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Big progress circle
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.size(180.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 16.dp.toPx()
                        drawArc(Color.Gray.copy(alpha = 0.15f), 0f, 360f, false, style = Stroke(strokeW, cap = StrokeCap.Round))
                        drawArc(if (progress >= 1.0) PrimaryGreen else Color(0xFF64B5F6), -90f, (progress * 360f).toFloat(), false, style = Stroke(strokeW, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                        Text(if (progress >= 1.0) "Goal Reached! 🎉" else "Progress", style = MaterialTheme.typography.labelMedium, color = if (progress >= 1.0) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Goal info card
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(goal.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Saved", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(CurrencyUtils.formatCurrency(goal.currentAmount, currency), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Target", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(CurrencyUtils.formatCurrency(goal.targetAmount, currency), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    val remaining = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0)
                    if (remaining > 0) {
                        Surface(color = Color(0xFF64B5F6).copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF64B5F6), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${CurrencyUtils.formatCurrency(remaining, currency)} more to reach your goal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    if (goal.deadline != null) {
                        val days = ((goal.deadline - System.currentTimeMillis()) / (1000 * 60 * 60 * 24)).coerceAtLeast(0)
                        Text("⏳ $days days remaining", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Deposit section
            if (progress < 1.0) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("Add Savings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = depositAmount,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) depositAmount = it },
                        label = { Text("Amount") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = PrimaryGreen,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val amt = depositAmount.toDoubleOrNull() ?: 0.0
                            if (amt > 0) onDeposit(amt)
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Deposit to Goal", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalDialog(onDismiss: () -> Unit, onAdd: (String, Double) -> Unit) {
    var title by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Savings Goal", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Goal Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryGreen, unfocusedBorderColor = MaterialTheme.colorScheme.outline, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface))
                OutlinedTextField(value = target, onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) target = it }, label = { Text("Target Amount (\$)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryGreen, unfocusedBorderColor = MaterialTheme.colorScheme.outline, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface))
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotEmpty()) onAdd(title, target.toDoubleOrNull() ?: 0.0) }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)) {
                Text("Add Goal", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditGoalDialog(goal: SavingsGoalEntity, onDismiss: () -> Unit, onSave: (SavingsGoalEntity) -> Unit) {
    var title by remember { mutableStateOf(goal.title) }
    var target by remember { mutableStateOf(goal.targetAmount.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Goal", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Goal Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryGreen, unfocusedBorderColor = MaterialTheme.colorScheme.outline, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface))
                OutlinedTextField(value = target, onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) target = it }, label = { Text("Target Amount (\$)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = PrimaryGreen, unfocusedBorderColor = MaterialTheme.colorScheme.outline, focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface))
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotEmpty()) onSave(goal.copy(title = title, targetAmount = target.toDoubleOrNull() ?: goal.targetAmount)) }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)) {
                Text("Save", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)) } }
    )
}
