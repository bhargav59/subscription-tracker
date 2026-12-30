package com.subtracker.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtracker.app.data.model.Subscription
import com.subtracker.app.ui.theme.*
import com.subtracker.app.util.CurrencyUtil
import com.subtracker.app.viewmodel.SubscriptionViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Calendar view showing subscription due dates on a monthly grid.
 * Highlights days with upcoming bills.
 */
@Composable
fun CalendarScreen(viewModel: SubscriptionViewModel) {
    val subscriptions by viewModel.subscriptions.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var currentCal by remember { mutableStateOf(Calendar.getInstance()) }
    val year = currentCal.get(Calendar.YEAR)
    val month = currentCal.get(Calendar.MONTH)

    val monthFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.US) }
    val dayFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

    // Build calendar data
    val calendarDays = remember(year, month, subscriptions) {
        buildCalendarDays(year, month, subscriptions, dayFormat)
    }

    val monthTotal = remember(subscriptions, year, month) {
        subscriptions.filter {
            val cal = Calendar.getInstance().apply { timeInMillis = it.nextDueDate }
            cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == month
        }.sumOf { it.cost }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Calendar header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    currentCal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, year); set(Calendar.MONTH, month - 1)
                    }
                }) { Icon(Icons.Default.ChevronLeft, "Previous", tint = TextPrimary) }

                Text(
                    monthFormat.format(currentCal.time),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = {
                    currentCal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, year); set(Calendar.MONTH, month + 1)
                    }
                }) { Icon(Icons.Default.ChevronRight, "Next", tint = TextPrimary) }
            }
        }

        // Month total
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { currentCal = Calendar.getInstance() }) {
                    Text("Today", color = Purple40)
                }
                Text(
                    "This month: ${CurrencyUtil.format(monthTotal, uiState.currency)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        // Day-of-week headers
        item {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { d ->
                    Text(
                        text = d,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Calendar grid (6 rows of 7)
        val rows = calendarDays.chunked(7)
        items(rows.size) { rowIdx ->
            Row(modifier = Modifier.fillMaxWidth().height(72.dp)) {
                rows[rowIdx].forEach { day ->
                    CalendarDayCell(day, modifier = Modifier.weight(1f))
                }
                // Pad if last row is incomplete
                repeat(7 - rows[rowIdx].size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

data class CalendarDay(
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val subs: List<Subscription>
)

@Composable
private fun CalendarDayCell(day: CalendarDay, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .padding(2.dp)
            .clip(shape)
            .background(
                when {
                    day.isToday -> Purple40.copy(alpha = 0.2f)
                    day.subs.isNotEmpty() -> AccentOrange.copy(alpha = 0.08f)
                    else -> DarkCard.copy(alpha = if (day.isCurrentMonth) 0.5f else 0.2f)
                }
            )
            .then(if (day.isToday) Modifier.border(1.dp, Purple40, shape) else Modifier)
            .padding(4.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${day.dayOfMonth}",
                style = MaterialTheme.typography.bodySmall,
                color = if (day.isCurrentMonth) TextPrimary else TextMuted,
                fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal
            )
            day.subs.take(2).forEach { sub ->
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(sub.category.color.copy(alpha = 0.3f))
                        .padding(horizontal = 2.dp, vertical = 1.dp)
                ) {
                    Text(
                        sub.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = sub.category.color,
                        maxLines = 1,
                        fontSize = 8.sp
                    )
                }
            }
            if (day.subs.size > 2) {
                Text("+${day.subs.size - 2}", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 8.sp)
            }
        }
    }
}

private fun buildCalendarDays(
    year: Int, month: Int,
    subscriptions: List<Subscription>,
    dayFormat: SimpleDateFormat
): List<CalendarDay> {
    val cal = Calendar.getInstance()
    val today = Calendar.getInstance()
    val days = mutableListOf<CalendarDay>()

    // First day of month
    cal.set(year, month, 1)
    val startPad = cal.get(Calendar.DAY_OF_WEEK) - 1

    // Previous month padding
    cal.add(Calendar.DAY_OF_MONTH, -startPad)
    repeat(startPad) {
        days.add(makeDay(cal, false, today, subscriptions, dayFormat))
        cal.add(Calendar.DAY_OF_MONTH, 1)
    }

    // Current month
    val daysInMonth = Calendar.getInstance().apply { set(year, month, 1) }
        .getActualMaximum(Calendar.DAY_OF_MONTH)
    repeat(daysInMonth) {
        days.add(makeDay(cal, true, today, subscriptions, dayFormat))
        cal.add(Calendar.DAY_OF_MONTH, 1)
    }

    // Next month padding
    val remaining = 42 - days.size
    repeat(remaining) {
        days.add(makeDay(cal, false, today, subscriptions, dayFormat))
        cal.add(Calendar.DAY_OF_MONTH, 1)
    }

    return days
}

private fun makeDay(
    cal: Calendar, isCurrentMonth: Boolean,
    today: Calendar, subscriptions: List<Subscription>,
    dayFormat: SimpleDateFormat
): CalendarDay {
    val dateStr = dayFormat.format(cal.time)
    val subs = subscriptions.filter {
        dayFormat.format(Date(it.nextDueDate)) == dateStr
    }
    return CalendarDay(
        dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
        isCurrentMonth = isCurrentMonth,
        isToday = cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR),
        subs = subs
    )
}
