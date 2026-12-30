package com.subtracker.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.subtracker.app.data.model.BillingCycle
import com.subtracker.app.data.model.Category
import com.subtracker.app.data.model.Subscription
import com.subtracker.app.ui.theme.*
import com.subtracker.app.util.CurrencyUtil
import com.subtracker.app.viewmodel.SubscriptionViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Add/Edit subscription screen with full form fields:
 * name, cost, currency, billing cycle, category, due date, notes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    viewModel: SubscriptionViewModel,
    subscriptionId: Long? = null,
    onBack: () -> Unit
) {
    val subscriptions by viewModel.subscriptions.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val isEditing = subscriptionId != null && subscriptionId > 0
    val existing = remember(subscriptions, subscriptionId) {
        subscriptions.find { it.id == subscriptionId }
    }

    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var cost by remember(existing) { mutableStateOf(existing?.cost?.toString() ?: "") }
    var currency by remember(existing) { mutableStateOf(existing?.currency ?: uiState.currency) }
    var billingCycle by remember(existing) { mutableStateOf(existing?.billingCycle ?: BillingCycle.MONTHLY) }
    var category by remember(existing) { mutableStateOf(existing?.category ?: Category.ENTERTAINMENT) }
    var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }

    // Date handling
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.US) }
    var dueDateMillis by remember(existing) {
        mutableStateOf(existing?.nextDueDate ?: System.currentTimeMillis())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf(false) }
    var costError by remember { mutableStateOf(false) }

    // Currency dropdown
    var showCurrencyMenu by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dueDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { dueDateMillis = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Subscription" else "Add Subscription") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface, titleContentColor = TextPrimary)
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Name
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text("Subscription Name") },
                    placeholder = { Text("e.g., Netflix, Spotify, Gym...") },
                    isError = nameError,
                    supportingText = if (nameError) {{ Text("Name is required") }} else null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Cost + Currency
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it; costError = false },
                        label = { Text("Cost") },
                        placeholder = { Text("9.99") },
                        isError = costError,
                        supportingText = if (costError) {{ Text("Valid cost required") }} else null,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp)
                    )

                    ExposedDropdownMenuBox(expanded = showCurrencyMenu, onExpandedChange = { showCurrencyMenu = it }) {
                        OutlinedTextField(
                            value = "${CurrencyUtil.getByCode(currency).symbol} $currency",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Currency") },
                            modifier = Modifier.width(130.dp).menuAnchor(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(expanded = showCurrencyMenu, onDismissRequest = { showCurrencyMenu = false }) {
                            CurrencyUtil.currencies.take(20).forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("${c.symbol} ${c.code}") },
                                    onClick = { currency = c.code; showCurrencyMenu = false }
                                )
                            }
                        }
                    }
                }
            }

            // Billing Cycle toggle
            item {
                Text("Billing Cycle", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BillingCycle.entries.forEach { cycle ->
                        FilterChip(
                            selected = billingCycle == cycle,
                            onClick = { billingCycle = cycle },
                            label = { Text(cycle.label, fontWeight = if (billingCycle == cycle) FontWeight.SemiBold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Purple40,
                                selectedLabelColor = TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Category selector
            item {
                Text("Category", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Category.entries.toList()) { cat ->
                        val isSelected = category == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) cat.color.copy(alpha = 0.2f) else DarkCard)
                                .border(
                                    1.dp,
                                    if (isSelected) cat.color else DarkCardHover,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { category = cat }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(cat.icon, cat.label, tint = cat.color, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(cat.label, style = MaterialTheme.typography.bodySmall, color = if (isSelected) TextPrimary else TextSecondary)
                            }
                        }
                    }
                }
            }

            // Due Date
            item {
                Text("Next Due Date", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                OutlinedCard(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.outlinedCardColors(containerColor = DarkCard)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(dateFormat.format(Date(dueDateMillis)), color = TextPrimary)
                        Text("📅", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }

            // Notes
            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Save / Cancel
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cancel") }

                    Button(
                        onClick = {
                            nameError = name.isBlank()
                            val costVal = cost.toDoubleOrNull()
                            costError = costVal == null || costVal <= 0
                            if (!nameError && !costError) {
                                if (isEditing && existing != null) {
                                    viewModel.updateSubscription(
                                        existing.copy(
                                            name = name, cost = costVal!!, currency = currency,
                                            billingCycle = billingCycle, category = category,
                                            nextDueDate = dueDateMillis, notes = notes
                                        )
                                    )
                                } else {
                                    viewModel.addSubscription(name, costVal!!, currency, billingCycle, category, dueDateMillis, notes)
                                }
                                onBack()
                            }
                        },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple40)
                    ) { Text(if (isEditing) "Update" else "Add", fontWeight = FontWeight.SemiBold) }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
