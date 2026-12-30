package com.subtracker.app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subtracker.app.data.model.Subscription
import com.subtracker.app.ui.theme.*
import com.subtracker.app.util.CurrencyUtil
import java.text.SimpleDateFormat
import java.util.*

/**
 * Subscription card displaying name, cost, category, and due date.
 * Features edit/delete actions and urgency indicators.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionCard(
    subscription: Subscription,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val category = subscription.category
    val dueDate = Date(subscription.nextDueDate)
    val now = Calendar.getInstance()
    val dueCal = Calendar.getInstance().apply { time = dueDate }
    val daysUntil = ((dueCal.timeInMillis - now.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()
    val isUrgent = daysUntil in 0..3
    val isOverdue = daysUntil < 0
    val dateFormat = SimpleDateFormat("MMM dd", Locale.US)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = if (isUrgent) {
            androidx.compose.foundation.BorderStroke(1.dp, Error.copy(alpha = 0.5f))
        } else if (isOverdue) {
            androidx.compose.foundation.BorderStroke(1.dp, Warning.copy(alpha = 0.5f))
        } else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: category icon + actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category icon
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(category.color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.label,
                        tint = category.color,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Actions
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, "Edit", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, "Delete", tint = Error.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Name
            Text(
                text = subscription.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            // Category label
            Text(
                text = category.label,
                style = MaterialTheme.typography.bodySmall,
                color = category.color
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Price & due date row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Price
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = CurrencyUtil.format(subscription.cost, subscription.currency),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = if (subscription.billingCycle.name == "MONTHLY") "/mo" else "/yr",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }

                // Due date badge
                val (badgeColor, badgeText) = when {
                    isOverdue -> Error to "${kotlin.math.abs(daysUntil)}d overdue"
                    daysUntil == 0 -> Error to "Due today"
                    daysUntil == 1 -> Warning to "Tomorrow"
                    isUrgent -> Warning to "${daysUntil}d"
                    else -> TextMuted to dateFormat.format(dueDate)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeColor.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Notes
            if (subscription.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subscription.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 2
                )
            }
        }
    }
}
