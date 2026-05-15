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
            listOf(Color(0xFF1A237E), Color(0xFF121212))
        } else {
            listOf(Color(0xFF1A237E), Color(0xFF283593))
        }

        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(colors = gradientColors))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "TOTAL BALANCE",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = totalBalance.substringBefore("."),
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "." + totalBalance.substringAfter("."),
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryGreen,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BalanceStat(
                        label = "Monthly Income",
                        amount = monthlyIncome,
                        icon = Icons.Default.ArrowUpward,
                        iconColor = IncomeGreen
                    )
                    
                    Divider(
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    )
                    
                    BalanceStat(
                        label = "Monthly Expenses",
                        amount = monthlyExpenses,
                        icon = Icons.Default.ArrowDownward,
                        iconColor = ExpenseRed
                    )

                    Divider(
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    )

                    BalanceStat(
                        label = "Remaining Budget",
                        amount = remainingBudget,
                        icon = Icons.Filled.Add,
                        iconColor = PrimaryGreen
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
    iconColor: Color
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
                color = Color.White.copy(alpha = 0.8f)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$$amount",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Color constant for consistency with theme but slightly local override if needed
val PrimaryGreen = Color(0xFF00C853)
