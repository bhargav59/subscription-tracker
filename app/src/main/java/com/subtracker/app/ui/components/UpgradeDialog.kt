package com.subtracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.subtracker.app.ui.theme.*

/**
 * Upgrade to Pro dialog comparing Free vs Pro features.
 * Includes trial start and upgrade buttons.
 */
@Composable
fun UpgradeDialog(
    trialDaysLeft: Int,
    onStartTrial: () -> Unit,
    onUpgrade: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🚀", fontSize = 48.sp)
                Spacer(Modifier.height(12.dp))
                Text("Upgrade to Pro", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Unlock the full power of SubTracker", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)

                Spacer(Modifier.height(20.dp))

                // Pro features list
                val features = listOf(
                    "✓ Unlimited subscriptions",
                    "✓ Push notifications (3 days before)",
                    "✓ CSV export for budgeting",
                    "✓ Cloud backup & restore",
                    "✓ Priority support"
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Purple40.copy(alpha = 0.1f))
                        .border(1.dp, Purple40.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    features.forEach { feature ->
                        Text(feature, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Pricing
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$1.99", style = MaterialTheme.typography.headlineLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("/month", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.padding(start = 4.dp))
                }
                Text("or $14.99/year (save 37%)", style = MaterialTheme.typography.bodySmall, color = AccentGreen)

                Spacer(Modifier.height(20.dp))

                // Upgrade button
                Button(
                    onClick = onUpgrade,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Purple40)
                ) {
                    Text("Upgrade Now", fontWeight = FontWeight.SemiBold)
                }

                // Trial button (only if no active trial)
                if (trialDaysLeft == 0) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onStartTrial,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Purple40.copy(alpha = 0.5f))
                    ) {
                        Text("Start 7-Day Free Trial", color = Purple60)
                    }
                }

                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Maybe Later", color = TextMuted)
                }
            }
        }
    }
}
