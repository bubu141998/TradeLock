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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tradelock.app.data.local.LockScheduleEntity
import com.tradelock.app.ui.theme.BorderSubtle
import com.tradelock.app.ui.theme.EmeraldActive
import com.tradelock.app.ui.theme.ObsidianBg
import com.tradelock.app.ui.theme.SurfaceSlate
import com.tradelock.app.ui.theme.TextPrimary
import com.tradelock.app.ui.theme.TextSecondary
import com.tradelock.app.ui.viewmodel.TradeLockUiState
import java.util.Locale

@Composable
fun SchedulesScreen(
    state: TradeLockUiState,
    onAddSchedule: (Long, Int, Int, Int, Int, String) -> Unit,
    onToggleSchedule: (LockScheduleEntity, Boolean) -> Unit,
    onDeleteSchedule: (LockScheduleEntity) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (state.accounts.isNotEmpty()) showAdd = true },
                containerColor = EmeraldActive,
                contentColor = ObsidianBg
            ) { Icon(Icons.Default.Add, contentDescription = "Add Schedule") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Automatic Lock Schedules", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text("Scheduled via Android WorkManager (15-min window).", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            }
            items(state.schedules, key = { it.id }) { sched ->
                val accName = state.accounts.firstOrNull { it.account.id == sched.accountId }?.account?.nickname ?: "Account #${sched.accountId}"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(accName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                String.format(Locale.US, "%02d:%02d → %02d:%02d", sched.startHour, sched.startMinute, sched.endHour, sched.endMinute),
                                color = TextSecondary
                            )
                            Text("Days: ${sched.daysOfWeekCsv}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = sched.enabled, onCheckedChange = { onToggleSchedule(sched, it) })
                            IconButton(onClick = { onDeleteSchedule(sched) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd && state.accounts.isNotEmpty()) {
        var selectedAccId by remember { mutableStateOf(state.accounts.first().account.id) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = SurfaceSlate,
            title = { Text("Add Weekday Lock (22:00 – 06:00)", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.accounts.forEach { item ->
                        FilterChip(
                            selected = selectedAccId == item.account.id,
                            onClick = { selectedAccId = item.account.id },
                            label = { Text(item.account.nickname) }
                        )
                    }
                    Text("Default demo schedule: Mon–Fri, 22:00 to 06:00.", color = TextSecondary)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddSchedule(selectedAccId, 22, 0, 6, 0, "2,3,4,5,6")
                    showAdd = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }
}
