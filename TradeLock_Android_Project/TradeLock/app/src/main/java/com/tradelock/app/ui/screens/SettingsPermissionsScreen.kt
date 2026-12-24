package com.tradelock.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tradelock.app.domain.model.EnforcementMode
import com.tradelock.app.ui.components.EnforcementModeBanner
import com.tradelock.app.ui.theme.BorderSubtle
import com.tradelock.app.ui.theme.EmeraldActive
import com.tradelock.app.ui.theme.SurfaceSlate
import com.tradelock.app.ui.theme.TextPrimary
import com.tradelock.app.ui.theme.TextSecondary
import com.tradelock.app.ui.viewmodel.TradeLockUiState

@Composable
fun SettingsPermissionsScreen(
    state: TradeLockUiState,
    onSelectMode: (EnforcementMode) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Enforcement & Permissions", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)

        EnforcementModeBanner(
            "Security Disclosure: Standard Android allows users to uninstall TRADELOCK, force-stop it, or revoke permissions. TRADELOCK provides disciplined friction, not unbreakable OS lockdown."
        )

        EnforcementMode.entries.forEach { mode ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectMode(mode) },
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                border = BorderStroke(
                    if (state.enforcementMode == mode) 2.dp else 1.dp,
                    if (state.enforcementMode == mode) EmeraldActive else BorderSubtle
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = state.enforcementMode == mode, onClick = { onSelectMode(mode) })
                    Column {
                        Text(mode.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(mode.summary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("Required Android Permissions", style = MaterialTheme.typography.titleMedium, color = TextPrimary)

        Button(
            onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Grant Usage Access (Whole MT5 App Lock)") }

        Button(
            onClick = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Grant Display Over Other Apps") }

        Button(
            onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Accessibility Settings (Optional PoC Only)") }

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Done") }
    }
}
