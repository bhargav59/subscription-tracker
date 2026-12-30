package com.subtracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.subtracker.app.ui.components.UpgradeDialog
import com.subtracker.app.ui.theme.*
import com.subtracker.app.util.CurrencyUtil
import com.subtracker.app.viewmodel.SubscriptionViewModel

/**
 * Settings screen with currency selection, notification toggle,
 * backup management, and data clearing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SubscriptionViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showUpgradeDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showCurrencyMenu by remember { mutableStateOf(false) }

    if (showUpgradeDialog) {
        UpgradeDialog(
            trialDaysLeft = viewModel.getTrialDaysLeft(),
            onStartTrial = { viewModel.startTrial(); showUpgradeDialog = false },
            onUpgrade = { viewModel.upgradeToPro(); showUpgradeDialog = false },
            onDismiss = { showUpgradeDialog = false }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear All Data") },
            text = { Text("This will permanently delete ALL your subscriptions and settings. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteAllData(); showClearDialog = false }) {
                    Text("Delete Everything", color = Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            },
            containerColor = DarkSurface
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface, titleContentColor = TextPrimary)
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Tier Status
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (viewModel.isPro()) Purple40.copy(alpha = 0.1f) else DarkCard
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                if (viewModel.isPro()) "⭐ Pro Plan" else "🔒 Free Plan",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (viewModel.getTrialDaysLeft() > 0) {
                                Text("${viewModel.getTrialDaysLeft()} days left in trial", style = MaterialTheme.typography.bodySmall, color = AccentGreen)
                            } else if (!viewModel.isPro()) {
                                Text("Max 3 subscriptions", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        if (!viewModel.isPro()) {
                            Button(
                                onClick = { showUpgradeDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Purple40),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Upgrade") }
                        }
                    }
                }
            }

            // General Section
            item {
                Spacer(Modifier.height(8.dp))
                Text("General", style = MaterialTheme.typography.titleMedium, color = TextSecondary, fontWeight = FontWeight.SemiBold)
            }

            // Default Currency
            item {
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = DarkCard)) {
                    ExposedDropdownMenuBox(expanded = showCurrencyMenu, onExpandedChange = { showCurrencyMenu = it }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp).menuAnchor(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Default Currency", color = TextPrimary)
                            val curr = CurrencyUtil.getByCode(uiState.currency)
                            Text("${curr.symbol} ${curr.code}", color = TextSecondary)
                        }
                        ExposedDropdownMenu(expanded = showCurrencyMenu, onDismissRequest = { showCurrencyMenu = false }) {
                            CurrencyUtil.currencies.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("${c.symbol} ${c.code} — ${c.name}") },
                                    onClick = { viewModel.updateCurrency(c.code); showCurrencyMenu = false }
                                )
                            }
                        }
                    }
                }
            }

            // Notifications Section
            item {
                Spacer(Modifier.height(8.dp))
                Text("Notifications ${if (!viewModel.isPro()) "🔒" else ""}", style = MaterialTheme.typography.titleMedium, color = TextSecondary, fontWeight = FontWeight.SemiBold)
            }

            item {
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = DarkCard)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Push Notifications", color = TextPrimary)
                            Text("Get reminded 3 days before bills", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = {
                                if (viewModel.isPro()) viewModel.toggleNotifications(it)
                                else showUpgradeDialog = true
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = Purple40)
                        )
                    }
                }
            }

            // Data Management Section
            item {
                Spacer(Modifier.height(8.dp))
                Text("Data Management", style = MaterialTheme.typography.titleMedium, color = TextSecondary, fontWeight = FontWeight.SemiBold)
            }

            item {
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = DarkCard)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Clear All Data", color = TextPrimary)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showClearDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Error),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = androidx.compose.ui.graphics.SolidColor(Error.copy(alpha = 0.5f))
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Delete Everything") }
                    }
                }
            }

            // App Info
            item {
                Spacer(Modifier.height(16.dp))
                Text("SubTracker v1.0.0", style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}
