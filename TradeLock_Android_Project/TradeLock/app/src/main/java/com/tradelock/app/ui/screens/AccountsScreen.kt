package com.tradelock.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import com.tradelock.app.data.local.TradingAccountEntity
import com.tradelock.app.domain.model.AccountType
import com.tradelock.app.ui.components.StatusBadge
import com.tradelock.app.ui.theme.BorderSubtle
import com.tradelock.app.ui.theme.EmeraldActive
import com.tradelock.app.ui.theme.ObsidianBg
import com.tradelock.app.ui.theme.SurfaceSlate
import com.tradelock.app.ui.theme.TextPrimary
import com.tradelock.app.ui.theme.TextSecondary
import com.tradelock.app.ui.viewmodel.TradeLockUiState

@Composable
fun AccountsScreen(
    state: TradeLockUiState,
    onAddAccount: (String, String, String, AccountType) -> Unit,
    onUpdateAccount: (TradingAccountEntity) -> Unit,
    onDeleteAccount: (TradingAccountEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<TradingAccountEntity?>(null) }

    Scaffold(
        containerColor = ObsidianBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = EmeraldActive,
                contentColor = ObsidianBg
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Account")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Trading Accounts", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text(
                    "Metadata stored locally only. Never enter MT5 passwords.",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
            if (state.accounts.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "No accounts yet. Tap + to add your MT5 Challenge, Evaluation, Funded, or Personal profiles.",
                            modifier = Modifier.padding(16.dp),
                            color = TextSecondary
                        )
                    }
                }
            }
            items(state.accounts, key = { it.account.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.account.nickname, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "${item.account.brokerOrFirmName} • ${item.account.accountType.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(item.status)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Account: ${item.account.maskedAccountNumber}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Row {
                                IconButton(onClick = { editingAccount = item.account }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary)
                                }
                                IconButton(onClick = { onDeleteAccount(item.account) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AccountEditorDialog(
            title = "Add MT5 Account Profile",
            initialBroker = "",
            initialNickname = "",
            initialMasked = "",
            initialType = AccountType.FUNDED,
            onDismiss = { showAddDialog = false },
            onSave = { broker, nickname, masked, type ->
                onAddAccount(broker, nickname, masked, type)
                showAddDialog = false
            }
        )
    }

    editingAccount?.let { acc ->
        AccountEditorDialog(
            title = "Edit Account Profile",
            initialBroker = acc.brokerOrFirmName,
            initialNickname = acc.nickname,
            initialMasked = acc.maskedAccountNumber,
            initialType = acc.accountType,
            onDismiss = { editingAccount = null },
            onSave = { broker, nickname, masked, type ->
                onUpdateAccount(
                    acc.copy(
                        brokerOrFirmName = broker,
                        nickname = nickname,
                        maskedAccountNumber = masked,
                        accountType = type
                    )
                )
                editingAccount = null
            }
        )
    }
}

@Composable
private fun AccountEditorDialog(
    title: String,
    initialBroker: String,
    initialNickname: String,
    initialMasked: String,
    initialType: AccountType,
    onDismiss: () -> Unit,
    onSave: (String, String, String, AccountType) -> Unit
) {
    var broker by remember { mutableStateOf(initialBroker) }
    var nickname by remember { mutableStateOf(initialNickname) }
    var masked by remember { mutableStateOf(initialMasked) }
    var type by remember { mutableStateOf(initialType) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceSlate,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = broker,
                    onValueChange = { broker = it },
                    label = { Text("Broker or Prop Firm") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Custom Nickname (e.g. Funded A)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = masked,
                    onValueChange = { masked = it },
                    label = { Text("Last 4 Digits / Masked ID") },
                    singleLine = true
                )
                Text("Account Type", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccountType.entries.take(2).forEach { opt ->
                        FilterChip(selected = type == opt, onClick = { type = opt }, label = { Text(opt.label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccountType.entries.drop(2).forEach { opt ->
                        FilterChip(selected = type == opt, onClick = { type = opt }, label = { Text(opt.label) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (broker.isNotBlank() && nickname.isNotBlank() && masked.isNotBlank()) {
                        onSave(broker, nickname, masked, type)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive, contentColor = ObsidianBg)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
