package com.subtracker.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtracker.app.data.model.Subscription
import com.subtracker.app.ui.components.StatsCard
import com.subtracker.app.ui.theme.*
import com.subtracker.app.util.CurrencyUtil
import com.subtracker.app.viewmodel.SubscriptionViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Dashboard screen showing spending summary, upcoming bills,
 * and category breakdown. Main landing screen of the app.
 */
@Composable
fun DashboardScreen(viewModel: SubscriptionViewModel) {
    val subscriptions by viewModel.subscriptions.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    val monthlyTotal = viewModel.getMonthlyTotal(subscriptions)
    val yearlyTotal = viewModel.getYearlyTotal(subscriptions)
    val upcoming = viewModel.getUpcoming(subscriptions)
    val dateFormat = remember { SimpleDateFormat("MMM dd", Locale.US) }

    // Days until next bill
    val nextBillDays = remember(upcoming) {
        if (upcoming.isEmpty()) null
        else {
            val now = System.currentTimeMillis()
            ((upcoming[0].nextDueDate - now) / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)
        }
    }

    // Category breakdown
    val categoryBreakdown = remember(subscriptions) {
        subscriptions
            .groupBy { it.category }
            .map { (cat, subs) ->
                val total = subs.sumOf { it.monthlyCost }
                Triple(cat, total, if (monthlyTotal > 0) (total / monthlyTotal * 100) else 0.0)
            }
            .sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Stats Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatsCard(
                        label = "Monthly Spend",
                        value = CurrencyUtil.format(monthlyTotal, uiState.currency),
                        icon = "💸",
                        gradientColors = GradientPurple,
                        modifier = Modifier.weight(1f)
                    )
                    StatsCard(
                        label = "Yearly Spend",
                        value = CurrencyUtil.format(yearlyTotal, uiState.currency),
                        icon = "📈",
                        gradientColors = GradientBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatsCard(
                        label = "Active Subs",
                        value = "${subscriptions.size}",
                        icon = "📋",
                        gradientColors = GradientGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatsCard(
                        label = "Next Bill",
                        value = when (nextBillDays) {
                            null -> "N/A"
                            0 -> "Today!"
                            1 -> "Tomorrow"
                            else -> "${nextBillDays}d"
                        },
                        icon = "⏰",
                        gradientColors = GradientOrange,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Upcoming Bills Section
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Upcoming Bills", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Badge(containerColor = Purple40) {
                            Text("${upcoming.size}", modifier = Modifier.padding(horizontal = 6.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))

                    if (upcoming.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🎉", fontSize = 40.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("No upcoming bills!", color = TextSecondary)
                            }
                        }
                    } else {
                        upcoming.forEach { sub ->
                            UpcomingBillItem(sub, uiState.currency, dateFormat)
                            if (sub != upcoming.last()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    color = DarkCard
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category Breakdown Section
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Spending by Category", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Spacer(Modifier.height(12.dp))

                    if (categoryBreakdown.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("📊 No data yet", color = TextSecondary)
                        }
                    } else {
                        categoryBreakdown.forEach { (cat, amount, percentage) ->
                            CategoryRow(cat.label, cat.color, amount, percentage, uiState.currency)
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingBillItem(
    sub: Subscription,
    currency: String,
    dateFormat: SimpleDateFormat
) {
    val dueDate = Date(sub.nextDueDate)
    val daysUntil = ((sub.nextDueDate - System.currentTimeMillis()) / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Category icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(sub.category.color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(sub.category.icon, sub.category.label, tint = sub.category.color, modifier = Modifier.size(22.dp))
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(sub.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(dateFormat.format(dueDate), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(CurrencyUtil.format(sub.cost, sub.currency), style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
            Text(
                when (daysUntil) {
                    0 -> "Today"
                    1 -> "Tomorrow"
                    else -> "${daysUntil}d"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (daysUntil <= 3) Error else TextSecondary,
                fontWeight = if (daysUntil <= 3) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun CategoryRow(
    label: String,
    color: androidx.compose.ui.graphics.Color,
    amount: Double,
    percentage: Double,
    currency: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
                Spacer(Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
            Row {
                Text(CurrencyUtil.format(amount, currency), style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Text("${percentage.toInt()}%", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
        Spacer(Modifier.height(4.dp))
        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(DarkCardHover)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = (percentage / 100.0).toFloat().coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}
