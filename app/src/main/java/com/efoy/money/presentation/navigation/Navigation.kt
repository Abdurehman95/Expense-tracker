package com.efoy.money.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.efoy.money.presentation.auth.ForgotPasswordScreen
import com.efoy.money.presentation.auth.LoginScreen
import com.efoy.money.presentation.auth.OnboardingScreen
import com.efoy.money.presentation.auth.RegisterScreen
import com.efoy.money.presentation.auth.SplashScreen
import com.efoy.money.presentation.home.HomeScreen
import com.efoy.money.presentation.viewmodel.AuthViewModel
import com.efoy.money.presentation.viewmodel.TransactionViewModel

@Composable
fun EfoyNavHost(settingsViewModel: com.efoy.money.presentation.viewmodel.SettingsViewModel) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.state.collectAsState()
    val navController = rememberNavController()

    // Reactively handle logout
    androidx.compose.runtime.LaunchedEffect(authState.isUserLoggedIn) {
        if (!authState.isUserLoggedIn) {
            navController.navigate("onboarding") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(
                onSplashFinished = {
                    val dest = if (authViewModel.repository.isUserLoggedIn()) "home" else "onboarding"
                    navController.navigate(dest) {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }
        composable("onboarding") {
            OnboardingScreen(
                onGetStarted = { navController.navigate("register") },
                onLogin = { navController.navigate("login") },
                onGoogleSignIn = { idToken ->
                    authViewModel.signInWithGoogle(idToken) {
                        navController.navigate("home") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                }
            )
        }
        composable("login") {
            LoginScreen(
                onLoginSuccess = { navController.navigate("home") { popUpTo("onboarding") { inclusive = true } } },
                onNavigateToRegister = { navController.navigate("register") },
                onNavigateToForgotPassword = { navController.navigate("forgot_password") },
                viewModel = authViewModel,
                settingsViewModel = settingsViewModel
            )
        }
        composable("register") {
            RegisterScreen(
                onRegisterSuccess = { navController.navigate("login") { popUpTo("register") { inclusive = true } } },
                onNavigateToLogin = { navController.navigate("login") },
                viewModel = authViewModel
            )
        }
        composable("forgot_password") {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                viewModel = authViewModel
            )
        }
        composable("home") {
            HomeScreen(
                onAddTransaction = { navController.navigate("add_transaction") },
                onNavigate = { route -> 
                    if (route != "home") {
                        navController.navigate(route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                viewModel = hiltViewModel(),
                settingsViewModel = settingsViewModel
            )
        }
        composable("budgets") {
            com.efoy.money.presentation.budgets.BudgetScreen(
                onNavigate = { route -> 
                    if (route != "budgets") {
                        navController.navigate(route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                viewModel = hiltViewModel(),
                settingsViewModel = settingsViewModel
            )
        }
        composable("savings") {
            com.efoy.money.presentation.savings.SavingsScreen(
                onNavigate = { route -> 
                    if (route != "savings") {
                        navController.navigate(route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                viewModel = hiltViewModel(),
                settingsViewModel = settingsViewModel
            )
        }
        composable("transactions") {
            com.efoy.money.presentation.reports.ReportsScreen(
                onNavigate = { route -> 
                    if (route != "transactions") {
                        navController.navigate(route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                viewModel = hiltViewModel(),
                settingsViewModel = settingsViewModel
            )
        }
        composable("profile") {
            com.efoy.money.presentation.profile.ProfileScreen(
                onNavigate = { route -> 
                    if (route != "profile") {
                        navController.navigate(route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onLogout = {
                    navController.navigate("onboarding") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                },
                viewModel = authViewModel,
                settingsViewModel = settingsViewModel
            )
        }
        composable("add_transaction") {
            val viewModel: TransactionViewModel = hiltViewModel()
            com.efoy.money.presentation.transactions.AddTransactionScreen(
                onTransactionAdded = { title, amount, category, isIncome ->
                    viewModel.addTransaction(title, amount, category, isIncome) {
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
