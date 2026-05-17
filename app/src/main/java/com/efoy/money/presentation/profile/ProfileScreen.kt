package com.efoy.money.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.efoy.money.presentation.components.EfoyBottomNav
import com.efoy.money.presentation.theme.PrimaryGreen
import com.efoy.money.presentation.viewmodel.AuthViewModel
import coil.compose.AsyncImage

@Composable
fun ProfileScreen(
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
    viewModel: AuthViewModel,
    settingsViewModel: com.efoy.money.presentation.viewmodel.SettingsViewModel
) {
    val authState by viewModel.state.collectAsState()
    val settingsState by settingsViewModel.state.collectAsState()
    
    var isPersonalInfoExpanded by remember { mutableStateOf(false) }
    var isSecurityExpanded by remember { mutableStateOf(false) }
    var showCurrencyMenu by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }
    
    val photoPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let { viewModel.updateProfileImage(it) }
    }

    Scaffold(
        bottomBar = {
            EfoyBottomNav(currentRoute = "profile", onNavigate = onNavigate)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        val context = androidx.compose.ui.platform.LocalContext.current
        val activity = context as? androidx.fragment.app.FragmentActivity
        val authenticator = remember { com.efoy.money.utils.BiometricAuthenticator(context) }
        
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                            .clickable { photoPickerLauncher.launch("image/*") }
                    ) {
                        if (authState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PrimaryGreen)
                        } else if (authState.profileImageUrl.isNullOrEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile Picture",
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            AsyncImage(
                                model = authState.profileImageUrl,
                                contentDescription = "Profile Picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        }
                    }
                    Surface(
                        color = PrimaryGreen,
                        shape = CircleShape,
                        modifier = Modifier.size(24.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF0D0D0D))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                
                Spacer(modifier = Modifier.width(20.dp))
                
                Column {
                    Text(
                        text = authState.userName ?: "User",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = authState.userEmail ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Account Section
            ProfileSectionHeader("ACCOUNT")
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column {
                    ExpandableProfileItem(
                        icon = Icons.Outlined.Person, 
                        title = "Personal Info", 
                        isExpanded = isPersonalInfoExpanded,
                        onToggle = { isPersonalInfoExpanded = !isPersonalInfoExpanded }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Name: ${authState.userName}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Email: ${authState.userEmail}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Status: Premium Member", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    ExpandableProfileItem(
                        icon = Icons.Outlined.Shield, 
                        title = "Security", 
                        isExpanded = isSecurityExpanded,
                        onToggle = { isSecurityExpanded = !isSecurityExpanded }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SecurityItem(title = "Password Protected", isEnabled = true)
                            SecurityItem(title = "Cloud Encryption", isEnabled = true)
                            SecurityItem(title = "Data Backup", isEnabled = true)
                        }
                    }
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuToggle(
                        icon = Icons.Outlined.Fingerprint, 
                        title = "Biometric Auth", 
                        checked = settingsState.isBiometricsEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                if (activity != null && authenticator.isBiometricAvailable()) {
                                    authenticator.promptBiometricAuth(
                                        title = "Enable Biometric Auth",
                                        subtitle = "Verify your identity to enable fingerprint login",
                                        negativeButtonText = "Cancel",
                                        fragmentActivity = activity,
                                        onSuccess = { 
                                            settingsViewModel.toggleBiometrics(true)
                                        },
                                        onError = { _, _ -> },
                                        onFailed = { }
                                    )
                                }
                            } else {
                                settingsViewModel.toggleBiometrics(false)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Preferences Section
            ProfileSectionHeader("PREFERENCES")
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column {
                    ProfileMenuToggle(
                        icon = Icons.Outlined.DarkMode, 
                        title = "Dark Mode", 
                        checked = settingsState.isDarkMode,
                        onCheckedChange = { settingsViewModel.toggleDarkMode(it) }
                    )
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    Box {
                        ProfileMenuValue(
                            icon = Icons.Outlined.Payments, 
                            title = "Currency", 
                            value = settingsState.currency,
                            onClick = { showCurrencyMenu = true }
                        )
                        DropdownMenu(
                            expanded = showCurrencyMenu,
                            onDismissRequest = { showCurrencyMenu = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                        ) {
                            listOf("USD / ETB", "EUR", "GBP", "JPY", "CNY").forEach { currency ->
                                DropdownMenuItem(
                                    text = { Text(currency, color = MaterialTheme.colorScheme.onSurface) },
                                    onClick = {
                                        settingsViewModel.setCurrency(currency)
                                        showCurrencyMenu = false
                                    }
                                )
                            }
                        }
                    }
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    Box {
                        ProfileMenuValue(
                            icon = Icons.Outlined.Language, 
                            title = "Language", 
                            value = settingsState.language,
                            onClick = { showLanguageMenu = true }
                        )
                        DropdownMenu(
                            expanded = showLanguageMenu,
                            onDismissRequest = { showLanguageMenu = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                        ) {
                            listOf("English", "Amharic", "Spanish", "French", "German").forEach { language ->
                                DropdownMenuItem(
                                    text = { Text(language, color = MaterialTheme.colorScheme.onSurface) },
                                    onClick = {
                                        settingsViewModel.setLanguage(language)
                                        showLanguageMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    viewModel.logout()
                    onLogout()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "Log Out", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ExpandableProfileItem(
    icon: ImageVector,
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = title, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
        if (isExpanded) {
            content()
        }
    }
}

@Composable
fun SecurityItem(title: String, isEnabled: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isEnabled) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = if (isEnabled) PrimaryGreen else Color.Gray,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ProfileSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = PrimaryGreen,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
    )
}

@Composable
fun ProfileMenuItem(icon: ImageVector, title: String, hasNavigation: Boolean, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
        if (hasNavigation) {
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
        }
    }
}

@Composable
fun ProfileMenuToggle(icon: ImageVector, title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryGreen,
                uncheckedThumbColor = MaterialTheme.colorScheme.surface,
                uncheckedTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
            )
        )
    }
}

@Composable
fun ProfileMenuValue(icon: ImageVector, title: String, value: String, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = value, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall)
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
        }
    }
}
