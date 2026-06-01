package com.efoy.money.presentation.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efoy.money.presentation.theme.IncomeGreen
import com.efoy.money.presentation.theme.ExpenseRed
import com.efoy.money.presentation.theme.PrimaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onTransactionAdded: (String, Double, String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Grocery") }
    var showCalculator by remember { mutableStateOf(false) }

    val incomeCategories = listOf("Paycheck", "Gift", "Salary", "Freelancing", "Interest", "Other")
    val expenseCategories = listOf("Grocery", "Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Other")
    val categories = if (isIncome) incomeCategories else expenseCategories

    if (showCalculator) {
        CalculatorBottomSheet(
            onDismiss = { showCalculator = false },
            onResult = { result ->
                amount = result
                showCalculator = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Transaction", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Amount Input
            Text(
                text = "How much?",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$",
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 48.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                BasicTextField(
                    value = amount,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amount = it },
                    textStyle = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 48.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start
                    ),
                    modifier = Modifier.width(IntrinsicSize.Min).padding(start = 4.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    cursorBrush = SolidColor(PrimaryGreen),
                    decorationBox = { innerTextField ->
                        if (amount.isEmpty()) {
                            Text(
                                text = "0",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontSize = 48.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        innerTextField()
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Income/Expense Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    .padding(4.dp)
            ) {
                ToggleButton(
                    text = "Expense",
                    isSelected = !isIncome,
                    onClick = { 
                        isIncome = false
                        selectedCategory = "Grocery"
                    },
                    selectedColor = ExpenseRed,
                    modifier = Modifier.weight(1f)
                )
                ToggleButton(
                    text = "Income",
                    isSelected = isIncome,
                    onClick = { 
                        isIncome = true
                        selectedCategory = "Paycheck"
                    },
                    selectedColor = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Title Input + Calculator Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Description (e.g. Lunch)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                // Calculator icon button
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PrimaryGreen.copy(alpha = 0.15f))
                        .border(1.dp, PrimaryGreen.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .clickable { showCalculator = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = "Open Calculator",
                        tint = PrimaryGreen,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Category Selection
            Text(
                text = "Category",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(categories) { category ->
                    CategoryItem(
                        name = category,
                        isSelected = selectedCategory == category,
                        onClick = { selectedCategory = category }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Add Button
            Button(
                onClick = { 
                    val amountVal = amount.toDoubleOrNull() ?: 0.0
                    if (title.isNotEmpty() && amountVal > 0) {
                        onTransactionAdded(title, amountVal, selectedCategory, isIncome)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text(
                    text = "Save Transaction",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorBottomSheet(
    onDismiss: () -> Unit,
    onResult: (String) -> Unit
) {
    var expression by remember { mutableStateOf("") }
    var displayValue by remember { mutableStateOf("0") }
    var justEvaluated by remember { mutableStateOf(false) }

    fun evaluate(expr: String): String {
        return try {
            // Simple expression evaluator supporting +, -, *, /
            val tokens = mutableListOf<String>()
            var current = ""
            for (ch in expr) {
                if (ch in listOf('+', '-', '*', '/') && current.isNotEmpty()) {
                    tokens.add(current); tokens.add(ch.toString()); current = ""
                } else {
                    current += ch
                }
            }
            if (current.isNotEmpty()) tokens.add(current)
            // First pass: * and /
            val mid = mutableListOf<String>()
            var i = 0
            while (i < tokens.size) {
                if ((tokens[i] == "*" || tokens[i] == "/") && mid.isNotEmpty()) {
                    val a = mid.removeLast().toDouble()
                    val b = tokens[i + 1].toDouble()
                    mid.add(if (tokens[i] == "*") (a * b).toString() else (a / b).toString())
                    i += 2
                } else {
                    mid.add(tokens[i]); i++
                }
            }
            // Second pass: + and -
            var result = mid[0].toDouble()
            var j = 1
            while (j < mid.size) {
                val op = mid[j]; val b = mid[j + 1].toDouble()
                result = if (op == "+") result + b else result - b
                j += 2
            }
            val long = result.toLong()
            if (result == long.toDouble()) long.toString() else "%.2f".format(result)
        } catch (e: Exception) {
            "Error"
        }
    }

    fun onKey(key: String) {
        when (key) {
            "C" -> { expression = ""; displayValue = "0"; justEvaluated = false }
            "⌫" -> {
                if (expression.isNotEmpty()) {
                    expression = expression.dropLast(1)
                    displayValue = expression.ifEmpty { "0" }
                }
                justEvaluated = false
            }
            "=" -> {
                if (expression.isNotEmpty()) {
                    val result = evaluate(expression)
                    displayValue = result
                    if (result != "Error") {
                        expression = result
                        justEvaluated = true
                    }
                }
            }
            "+", "-", "*", "/" -> {
                if (justEvaluated) justEvaluated = false
                if (expression.isNotEmpty() && expression.last() !in listOf('+', '-', '*', '/')) {
                    expression += key
                    displayValue = expression
                }
            }
            "." -> {
                // Only add a decimal if last number segment doesn't already have one
                val lastSegment = expression.split("+", "-", "*", "/").last()
                if (!lastSegment.contains(".")) {
                    if (justEvaluated) { expression = "0"; justEvaluated = false }
                    expression += if (expression.isEmpty() || expression.last() in listOf('+', '-', '*', '/')) "0." else "."
                    displayValue = expression
                }
            }
            else -> {
                if (justEvaluated) { expression = ""; justEvaluated = false }
                expression += key
                displayValue = expression
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    if (expression != displayValue && expression.isNotEmpty()) {
                        Text(
                            text = expression,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = displayValue,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buttons grid
            val rows = listOf(
                listOf("C", "⌫", "%", "/"),
                listOf("7", "8", "9", "*"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf(".", "0", "=", "✓")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { key ->
                        val isOperator = key in listOf("+", "-", "*", "/", "%")
                        val isEquals = key == "="
                        val isConfirm = key == "✓"
                        val isClear = key == "C"
                        val isDelete = key == "⌫"

                        val bgColor = when {
                            isConfirm -> PrimaryGreen
                            isEquals -> PrimaryGreen.copy(alpha = 0.25f)
                            isOperator -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            isClear -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                            isDelete -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                        val textColor = when {
                            isConfirm -> Color.Black
                            isOperator || isEquals -> PrimaryGreen
                            isClear -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.2f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(bgColor)
                                .clickable {
                                    if (key == "✓") {
                                        val result = if (justEvaluated) displayValue
                                        else evaluate(expression)
                                        if (result != "Error" && result.isNotEmpty()) onResult(result)
                                    } else if (key == "%") {
                                        val num = expression.toDoubleOrNull()
                                        if (num != null) { expression = (num / 100).toString(); displayValue = expression }
                                    } else {
                                        onKey(key)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 20.sp
                                ),
                                color = textColor
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
fun ToggleButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(24.dp))
            .background(if (isSelected) selectedColor else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun CategoryItem(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) PrimaryGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                color = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        val icon = when (name) {
            "Paycheck" -> Icons.Default.AccountBalance
            "Gift" -> Icons.Default.Redeem
            "Salary" -> Icons.Default.Payments
            "Freelancing" -> Icons.Default.Work
            "Interest" -> Icons.Default.TrendingUp
            "Grocery" -> Icons.Default.ShoppingCart
            "Food" -> Icons.Default.Restaurant
            "Transport" -> Icons.Default.DirectionsBus
            "Shopping" -> Icons.Default.ShoppingBag
            "Bills" -> Icons.Default.Receipt
            "Entertainment" -> Icons.Default.Movie
            "Health" -> Icons.Default.Favorite
            "Investment" -> Icons.Default.ShowChart
            else -> Icons.Default.Category
        }
        Icon(
            imageVector = icon,
            contentDescription = name,
            tint = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}
