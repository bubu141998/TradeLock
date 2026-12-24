package com.tradelock.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tradelock.app.domain.model.AccountLockStatus
import com.tradelock.app.domain.model.EnforcementMode
import com.tradelock.app.domain.model.SessionState
import com.tradelock.app.ui.components.EnforcementModeBanner
import com.tradelock.app.ui.components.KpiCard
import com.tradelock.app.ui.components.StatusBadge
import com.tradelock.app.ui.components.formatCountdown
import com.tradelock.app.ui.theme.AmberEmergency
import com.tradelock.app.ui.theme.BorderSubtle
import com.tradelock.app.ui.theme.CrimsonLocked
import com.tradelock.app.ui.theme.CyanAccent
import com.tradelock.app.ui.theme.EmeraldActive
import com.tradelock.app.ui.theme.ObsidianBg
import com.tradelock.app.ui.theme.SurfaceSlate
import com.tradelock.app.ui.theme.TextPrimary
import com.tradelock.app.ui.theme.TextSecondary
import com.tradelock.app.ui.viewmodel.TradeLockUiState
import java.util.Locale

@Composable
fun DashboardScreen(
    state: TradeLockUiState,
    onQuickLock: () -> Unit,
    onOpenActiveSession: (Long) -> Unit,
    onOpenEmergencySession: (Long) -> Unit,
    onOpenSettings: () -> Unit
) {
    val lockedCount = state.accounts.count { it.status == AccountLockStatus.LOCKED }
    val activeCount = state.accounts.count { it.status == AccountLockStatus.ACTIVE }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TRADELOCK", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Text(
                        "Control Your Trading. Protect Your Funded Account.",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextSecondary)
                }
            }
        }

        item {
            val notice = if (state.enforcementMode == EnforcementMode.WHOLE_APP_BLOCK) {
                "Mode: Whole MT5 App Lock — restricts the entire MT5 Mobile app during active locks. Not individual-account isolation."
            } else {
                "Mode: Experimental Per-Account PoC (AccessibilityService) — best-effort only; hidden account IDs on chart screens may not be detected."
            }
            EnforcementModeBanner(notice)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Total Accounts", "${state.accounts.size}", CyanAccent, Modifier.weight(1f))
                KpiCard("Active Locks", "$lockedCount", CrimsonLocked, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Unlocked", "$activeCount", EmeraldActive, Modifier.weight(1f))
                KpiCard(
                    "Protected Hrs",
                    String.format(Locale.US, "%.1f", state.totalProtectedHours),
                    AmberEmergency,
                    Modifier.weight(1f)
                )
            }
        }

        item {
            Button(
                onClick = onQuickLock,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive, contentColor = ObsidianBg),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null)
                Spacer(Modifier.padding(4.dp))
                Text("Quick Lock", fontWeight = FontWeight.Bold)
            }
        }

        if (state.activeSessions.isNotEmpty()) {
            item {
                Text("Active Restrictions", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            items(state.activeSessions, key = { it.id }) { session ->
                val remaining = (session.expiryTimestampMillis - state.nowMillis).coerceAtLeast(0L)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (session.state == SessionState.EMERGENCY_ACCESS) {
                                onOpenEmergencySession(session.id)
                            } else {
                                onOpenActiveSession(session.id)
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    border = BorderStroke(
                        1.dp,
                        if (session.state == SessionState.EMERGENCY_ACCESS) AmberEmergency else CrimsonLocked
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(session.accountNickname, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${session.brokerOrFirmName} • ${session.maskedAccountNumber}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            StatusBadge(
                                if (session.state == SessionState.EMERGENCY_ACCESS) {
                                    AccountLockStatus.EMERGENCY_ACCESS
                                } else AccountLockStatus.LOCKED
                            )
                        }
                        Text(
                            text = formatCountdown(remaining),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (session.state == SessionState.EMERGENCY_ACCESS) AmberEmergency else CrimsonLocked
                        )
                    }
                }
            }
        }
    }
}
