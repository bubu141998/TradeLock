package com.tradelock.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tradelock.app.data.local.LockSessionEntity
import com.tradelock.app.ui.components.formatCountdown
import com.tradelock.app.ui.components.formatTimestamp
import com.tradelock.app.ui.theme.AmberEmergency
import com.tradelock.app.ui.theme.CrimsonLocked
import com.tradelock.app.ui.theme.ObsidianBg
import com.tradelock.app.ui.theme.SurfaceSlate
import com.tradelock.app.ui.theme.TextPrimary
import com.tradelock.app.ui.theme.TextSecondary

@Composable
fun ActiveLockScreen(
    session: LockSessionEntity?,
    nowMillis: Long,
    onEmergencyUnlock: (LockSessionEntity) -> Unit,
    onBack: () -> Unit
) {
    var confirmEmergency by remember { mutableStateOf(false) }

    if (session == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Lock session completed.", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onBack) { Text("Back to Dashboard") }
        }
        return
    }

    val remaining = (session.expiryTimestampMillis - nowMillis).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ACCOUNT LOCKED", color = CrimsonLocked, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(session.accountNickname, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        Text("${session.brokerOrFirmName} • ${session.maskedAccountNumber}", color = TextSecondary)
        Spacer(Modifier.height(28.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
            border = BorderStroke(1.dp, CrimsonLocked.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("TIME REMAINING", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = formatCountdown(remaining),
                    style = MaterialTheme.typography.displayMedium,
                    color = CrimsonLocked
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Expires: ${formatTimestamp(session.expiryTimestampMillis)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Spacer(Modifier.height(28.dp))
        if (!session.emergencyUnlockUsed) {
            Button(
                onClick = { confirmEmergency = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmberEmergency, contentColor = ObsidianBg),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Emergency Unlock (1 Left)", fontWeight = FontWeight.Bold)
            }
        } else {
            Text(
                "One-time emergency unlock already used for this session.",
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Dashboard", color = TextPrimary)
        }
    }

    if (confirmEmergency) {
        AlertDialog(
            onDismissRequest = { confirmEmergency = false },
            containerColor = SurfaceSlate,
            title = { Text("Use One-Time Emergency Unlock?", color = TextPrimary) },
            text = {
                Text(
                    "This permanently consumes your ONLY emergency unlock for this session. The original countdown timer will NOT reset.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmEmergency = false
                        onEmergencyUnlock(session)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberEmergency, contentColor = ObsidianBg)
                ) { Text("Unlock Temporarily") }
            },
            dismissButton = {
                TextButton(onClick = { confirmEmergency = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}
