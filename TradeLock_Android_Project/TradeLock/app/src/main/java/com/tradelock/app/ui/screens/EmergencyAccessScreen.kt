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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
fun EmergencyAccessScreen(
    session: LockSessionEntity?,
    nowMillis: Long,
    onLockAgain: (LockSessionEntity) -> Unit
) {
    if (session == null) return
    val remaining = (session.expiryTimestampMillis - nowMillis).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("TEMPORARY EMERGENCY ACCESS", color = AmberEmergency, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(session.accountNickname, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        Text("Allowance consumed — no second emergency unlock available.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
            border = BorderStroke(1.dp, AmberEmergency.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("ORIGINAL COUNTDOWN STILL RUNNING", style = MaterialTheme.typography.labelMedium, color = AmberEmergency)
                Spacer(Modifier.height(8.dp))
                Text(formatCountdown(remaining), style = MaterialTheme.typography.displayMedium, color = AmberEmergency)
                Spacer(Modifier.height(6.dp))
                Text("Original expiry: ${formatTimestamp(session.expiryTimestampMillis)}", color = TextSecondary)
            }
        }

        Spacer(Modifier.height(28.dp))
        Button(
            onClick = { onLockAgain(session) },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonLocked, contentColor = ObsidianBg),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("LOCK AGAIN", fontWeight = FontWeight.Bold)
        }
    }
}
