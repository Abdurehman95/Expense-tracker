package com.efoy.money.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efoy.money.presentation.theme.IncomeGreen
import com.efoy.money.presentation.theme.ExpenseRed

@Composable
fun BalanceCard(
    totalBalance: String,
    monthlyIncome: String,
    monthlyExpenses: String,
    remainingBudget: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        val isDark = isSystemInDarkTheme()
        val gradientColors = if (isDark) {
            listOf(Color(0xFF1E1E1E), Color(0xFF121212))
        } else {
            listOf(Color(0xFFF5F5F5), Color(0xFFE0E0E0))
        }
        val textColor = if (isDark) Color.White else Color.Black
        val textSecondaryColor = if (isDark) Color.White.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.6f)

        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(colors = gradientColors))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "TOTAL BALANCE",
                    style = MaterialTheme.typography.labelSmall,
                    color = textSecondaryColor,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.Bottom) {
                    // Symbol + integer part
                    val dotIndex = totalBalance.indexOfFirst { it == '.' }
                    val intPart = if (dotIndex >= 0) totalBalance.substring(0, dotIndex) else totalBalance
                    val fracPart = if (dotIndex >= 0) totalBalance.substring(dotIndex) else ""
                    Text(
                        text = intPart,
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp),
                        color = textColor,
                        fontWeight = FontWeight.Bold
                    )
                    if (fracPart.isNotEmpty()) {
                        Text(
                            text = fracPart,
                            style = MaterialTheme.typography.titleLarge,
                            color = PrimaryGreen,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BalanceStat(
                        label = "Income",
                        amount = monthlyIncome,
                        icon = Icons.Default.ArrowUpward,
                        iconColor = IncomeGreen,
                        textColor = textColor,
                        textSecondaryColor = textSecondaryColor
                    )
                    
                    Divider(
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp),
                        color = textColor.copy(alpha = 0.15f)
                    )
                    
                    BalanceStat(
                        label = "Expenses",
                        amount = monthlyExpenses,
                        icon = Icons.Default.ArrowDownward,
                        iconColor = ExpenseRed,
                        textColor = textColor,
                        textSecondaryColor = textSecondaryColor
                    )

                    Divider(
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp),
                        color = textColor.copy(alpha = 0.15f)
                    )

                    BalanceStat(
                        label = "Remaining",
                        amount = remainingBudget,
                        icon = Icons.Filled.Add,
                        iconColor = PrimaryGreen,
                        textColor = textColor,
                        textSecondaryColor = textSecondaryColor
                    )
                }
            }
        }
    }
}

@Composable
private fun BalanceStat(
    label: String,
    amount: String,
    icon: ImageVector,
    iconColor: Color,
    textColor: Color,
    textSecondaryColor: Color
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textSecondaryColor
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.titleLarge,
            color = textColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Color constant for consistency with theme but slightly local override if needed
val PrimaryGreen = Color(0xFF10B981)
