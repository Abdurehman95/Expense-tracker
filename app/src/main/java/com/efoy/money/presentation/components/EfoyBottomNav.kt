package com.efoy.money.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.efoy.money.presentation.theme.PrimaryGreen

sealed class NavItem(val route: String, val icon: ImageVector, val label: String) {
    object Home : NavItem("home", Icons.Outlined.Home, "Home")
    object Transactions : NavItem("transactions", Icons.Outlined.Description, "Reports")
    object Budgets : NavItem("budgets", Icons.Outlined.PieChart, "Budgets")
    object Savings : NavItem("savings", Icons.Outlined.Savings, "Savings")
    object Profile : NavItem("profile", Icons.Outlined.Person, "Profile")
}

@Composable
fun EfoyBottomNav(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        tonalElevation = 8.dp
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            val items = listOf(
                NavItem.Home,
                NavItem.Transactions,
                NavItem.Budgets,
                NavItem.Savings,
                NavItem.Profile
            )
            
            items.forEach { item ->
                val selected = currentRoute == item.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(item.route) },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (selected) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            color = if (selected) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}
