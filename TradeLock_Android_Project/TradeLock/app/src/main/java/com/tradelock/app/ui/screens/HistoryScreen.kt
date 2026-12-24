package com.tradelock.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tradelock.app.ui.components.KpiCard
import com.tradelock.app.ui.components.formatTimestamp
import com.tradelock.app.ui.theme.AmberEmergency
import com.tradelock.app.ui.theme.BorderSubtle
import com.tradelock.app.ui.theme.EmeraldActive
import com.tradelock.app.ui.theme.SurfaceSlate
import com.tradelock.app.ui.theme.TextPrimary
import com.tradelock.app.ui.theme.TextSecondary
import com.tradelock.app.ui.viewmodel.TradeLockUiState
import java.util.Locale

@Composable
fun HistoryScreen(state: TradeLockUiState) {
    val weekStart = state.nowMillis - 7 * 86_400_000L
    val weeklySessions = state.historySessions.filter { it.startTimestampMillis >= weekStart }
    val weeklyHours = weeklySessions.sumOf { s ->
        (minOf(s.expiryTimestampMillis, state.nowMillis) - s.startTimestampMillis).coerceAtLeast(0L)
    } / 3_600_000.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Lock History & Statistics", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("7-Day Hours", String.format(Locale.US, "%.1f", weeklyHours), EmeraldActive, Modifier.weight(1f))
                KpiCard("Total Hours", String.format(Locale.US, "%.1f", state.totalProtectedHours), AmberEmergency, Modifier.weight(1f))
            }
        }
        if (state.historySessions.isEmpty()) {
            item {
                Text("No lock sessions recorded yet.", color = TextSecondary)
            }
        }
        items(state.historySessions, key = { it.id }) { session ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                border = BorderStroke(1.dp, BorderSubtle),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(session.accountNickname, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(session.state.name, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                    Text(
                        "${session.lockMode.label} • ${formatTimestamp(session.startTimestampMillis)} → ${formatTimestamp(session.expiryTimestampMillis)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    if (session.emergencyUnlockUsed) {
                        Text("Emergency unlock used once", style = MaterialTheme.typography.labelMedium, color = AmberEmergency)
                    }
                }
            }
        }
    }
}
