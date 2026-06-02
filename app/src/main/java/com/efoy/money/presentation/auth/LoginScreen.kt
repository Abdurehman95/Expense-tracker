package com.efoy.money.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efoy.money.presentation.theme.PrimaryGreen
import com.efoy.money.presentation.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    viewModel: AuthViewModel,
    settingsViewModel: com.efoy.money.presentation.viewmodel.SettingsViewModel
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val state by viewModel.state.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome Back",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    text = "Log in to your account to continue",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Email Field
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PrimaryGreen) },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = PrimaryGreen,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedLabelColor = PrimaryGreen,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                visualTransformation = PasswordVisualTransformation(),
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryGreen) },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = PrimaryGreen,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedLabelColor = PrimaryGreen,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                TextButton(onClick = onNavigateToForgotPassword) {
                    Text(text = "Forgot Password?", color = PrimaryGreen)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (state.error != null) {
                Text(text = state.error!!, color = Color.Red, modifier = Modifier.padding(bottom = 16.dp))
            }

            val settingsState by settingsViewModel.state.collectAsState()
            val context = androidx.compose.ui.platform.LocalContext.current
            
            // Helper to find FragmentActivity
            val activity = remember(context) {
                var currentContext = context
                while (currentContext is android.content.ContextWrapper) {
                    if (currentContext is androidx.fragment.app.FragmentActivity) break
                    currentContext = currentContext.baseContext
                }
                currentContext as? androidx.fragment.app.FragmentActivity
            }
            
            val authenticator = remember { com.efoy.money.utils.BiometricAuthenticator(context) }
            var biometricErrorMessage by remember { mutableStateOf<String?>(null) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { viewModel.login(email.trim(), password.trim(), onLoginSuccess) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                    } else {
                        Text(text = "Log In", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }

                if (settingsState.isBiometricsEnabled) {
                    Spacer(modifier = Modifier.width(16.dp))
                    IconButton(
                        onClick = {
                            biometricErrorMessage = null
                            if (activity != null && authenticator.isBiometricAvailable()) {
                                authenticator.promptBiometricAuth(
                                    title = "Biometric Login",
                                    subtitle = "Log in using your fingerprint",
                                    negativeButtonText = "Use Password",
                                    fragmentActivity = activity,
                                    onSuccess = { 
                                        viewModel.setBiometricLoggedIn()
                                        // Small delay to ensure biometric dialog is fully dismissed
                                        // before triggering navigation and state changes
                                        val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
                                        mainHandler.postDelayed({
                                            onLoginSuccess()
                                        }, 300)
                                    },
                                    onError = { code, message -> 
                                        if (code != androidx.biometric.BiometricPrompt.ERROR_USER_CANCELED && 
                                            code != androidx.biometric.BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                                            biometricErrorMessage = message.toString()
                                        }
                                    },
                                    onFailed = { 
                                        biometricErrorMessage = "Biometric verification failed"
                                    }
                                )
                            } else {
                                biometricErrorMessage = "Biometrics not available on this device"
                            }
                        },
                        modifier = Modifier
                            .size(56.dp)
                            .background(PrimaryGreen.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Biometric Login",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
            
            biometricErrorMessage?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Don't have an account? ", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                TextButton(onClick = onNavigateToRegister) {
                    Text(text = "Register", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
