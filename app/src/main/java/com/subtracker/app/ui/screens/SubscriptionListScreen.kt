package com.subtracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtracker.app.data.model.Category
import com.subtracker.app.ui.components.SubscriptionCard
import com.subtracker.app.ui.components.UpgradeDialog
import com.subtracker.app.ui.theme.*
import com.subtracker.app.util.CsvExporter
import com.subtracker.app.viewmodel.SubscriptionViewModel

/**
 * Subscription list screen with grid cards, filtering, sorting,
 * and CSV export. Enforces free tier limits.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionListScreen(
    viewModel: SubscriptionViewModel,
    onAddClick: () -> Unit,
    onEditClick: (Long) -> Unit
) {
    val subscriptions by viewModel.subscriptions.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var sortBy by remember { mutableStateOf("dueDate") }
    var showUpgradeDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<Long?>(null) }

    val filtered = remember(subscriptions, selectedCategory, sortBy) {
        subscriptions
            .filter { selectedCategory == null || it.category == selectedCategory }
            .let { list ->
                when (sortBy) {
                    "cost" -> list.sortedByDescending { it.cost }
                    "name" -> list.sortedBy { it.name }
                    else -> list.sortedBy { it.nextDueDate }
                }
            }
    }

    if (showUpgradeDialog) {
        UpgradeDialog(
            trialDaysLeft = viewModel.getTrialDaysLeft(),
            onStartTrial = { viewModel.startTrial(); showUpgradeDialog = false },
            onUpgrade = { viewModel.upgradeToPro(); showUpgradeDialog = false },
            onDismiss = { showUpgradeDialog = false }
        )
    }

    showDeleteDialog?.let { id ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Subscription") },
            text = { Text("Are you sure you want to delete this subscription?") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteSubscription(id); showDeleteDialog = null }) {
                    Text("Delete", color = Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) { Text("Cancel") }
            },
            containerColor = DarkSurface
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category filter dropdown
            var expandedCategory by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expandedCategory, onExpandedChange = { expandedCategory = it }) {
                FilterChip(
                    selected = selectedCategory != null,
                    onClick = { expandedCategory = true },
                    label = { Text(selectedCategory?.label ?: "All Categories", style = MaterialTheme.typography.bodySmall) },
                    modifier = Modifier.menuAnchor()
                )
                ExposedDropdownMenu(expanded = expandedCategory, onDismissRequest = { expandedCategory = false }) {
                    DropdownMenuItem(text = { Text("All Categories") }, onClick = { selectedCategory = null; expandedCategory = false })
                    Category.entries.forEach { cat ->
                        DropdownMenuItem(text = { Text("${cat.emoji} ${cat.label}") }, onClick = { selectedCategory = cat; expandedCategory = false })
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Sort dropdown
                var expandedSort by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expandedSort, onExpandedChange = { expandedSort = it }) {
                    FilterChip(
                        selected = false,
                        onClick = { expandedSort = true },
                        label = { Text(when(sortBy) { "cost" -> "Cost"; "name" -> "Name"; else -> "Due Date" }, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expandedSort, onDismissRequest = { expandedSort = false }) {
                        DropdownMenuItem(text = { Text("Due Date") }, onClick = { sortBy = "dueDate"; expandedSort = false })
                        DropdownMenuItem(text = { Text("Cost") }, onClick = { sortBy = "cost"; expandedSort = false })
                        DropdownMenuItem(text = { Text("Name") }, onClick = { sortBy = "name"; expandedSort = false })
                    }
                }

                // CSV Export
                IconButton(onClick = {
                    if (viewModel.isPro()) {
                        CsvExporter.exportAndShare(context, subscriptions)
                    } else {
                        showUpgradeDialog = true
                    }
                }) {
                    Icon(Icons.Default.FileDownload, "Export CSV", tint = if (viewModel.isPro()) TextPrimary else TextMuted)
                }
            }
        }

        if (filtered.isEmpty()) {
            // Empty state
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💳", fontSize = 64.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("No subscriptions found", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (subscriptions.isEmpty()) "Add your first subscription to start tracking!" else "Try adjusting your filters.",
                        style = MaterialTheme.typography.bodyMedium, color = TextSecondary
                    )
                    if (subscriptions.isEmpty()) {
                        Spacer(Modifier.height(20.dp))
                        Button(onClick = onAddClick, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple40)) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Add Subscription")
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { sub ->
                    SubscriptionCard(
                        subscription = sub,
                        onEdit = { onEditClick(sub.id) },
                        onDelete = { showDeleteDialog = sub.id }
                    )
                }
            }
        }
    }
}
