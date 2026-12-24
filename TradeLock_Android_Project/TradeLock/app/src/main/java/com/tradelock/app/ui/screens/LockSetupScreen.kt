package com.tradelock.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tradelock.app.TradeLockApp
import com.tradelock.app.data.local.TradingAccountEntity
import com.tradelock.app.domain.model.DEFAULT_DURATION_OPTIONS
import com.tradelock.app.ui.components.EnforcementModeBanner
import com.tradelock.app.ui.theme.BorderSubtle
import com.tradelock.app.ui.theme.CrimsonLocked
import com.tradelock.app.ui.theme.EmeraldActive
import com.tradelock.app.ui.theme.ObsidianBg
import com.tradelock.app.ui.theme.SurfaceSlate
import com.tradelock.app.ui.theme.TextPrimary
import com.tradelock.app.ui.theme.TextSecondary
import com.tradelock.app.ui.viewmodel.TradeLockUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LockSetupScreen(
    state: TradeLockUiState,
    onStartLock: (TradingAccountEntity, Int) -> Unit
) {
    var selectedAccountId by remember { mutableStateOf(state.accounts.firstOrNull()?.account?.id) }
    var selectedMinutes by remember { mutableIntStateOf(180) } // Default: 3 Hours
    var customMode by remember { mutableStateOf(false) }
    var customMinutesText by remember { mutableStateOf("90") }
    var safetyConfirmed by remember { mutableStateOf(false) }

    val selectedAccount = state.accounts.firstOrNull { it.account.id == selectedAccountId }?.account
    val effectiveMinutes = if (customMode) customMinutesText.toIntOrNull()?.coerceAtLeast(1) ?: 180 else selectedMinutes

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Manual Lock Setup", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)

        Text("1. Select Account", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        if (state.accounts.isEmpty()) {
            Text("Please add an MT5 account profile first.", color = TextSecondary)
        } else {
            state.accounts.forEach { item ->
                val isSelected = item.account.id == selectedAccountId
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedAccountId = item.account.id },
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) EmeraldActive else BorderSubtle),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(item.account.nickname, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${item.account.brokerOrFirmName} • ${item.account.maskedAccountNumber}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                        Text(item.status.label, color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Text("2. Select Lock Duration", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DEFAULT_DURATION_OPTIONS.forEach { opt ->
                FilterChip(
                    selected = !customMode && selectedMinutes == opt.minutes,
                    onClick = {
                        customMode = false
                        selectedMinutes = opt.minutes
                    },
                    label = { Text(opt.label) }
                )
            }
            FilterChip(
                selected = customMode,
                onClick = { customMode = true },
                label = { Text("Custom Duration") }
            )
        }
        if (customMode) {
            OutlinedTextField(
                value = customMinutesText,
                onValueChange = { customMinutesText = it.filter { c -> c.isDigit() } },
                label = { Text("Custom duration (minutes)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        EnforcementModeBanner(TradeLockApp.SAFETY_WARNING)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = safetyConfirmed, onCheckedChange = { safetyConfirmed = it })
            Text(
                "I understand existing positions remain open on the broker server and this lock restricts mobile access only.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = {
                if (selectedAccount != null && safetyConfirmed) {
                    onStartLock(selectedAccount, effectiveMinutes)
                }
            },
            enabled = selectedAccount != null && safetyConfirmed,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonLocked, contentColor = ObsidianBg),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("START LOCK", fontWeight = FontWeight.Bold)
        }
    }
}
