package com.tradelock.app.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tradelock.app.ui.components.formatCountdown
import com.tradelock.app.ui.components.formatTimestamp
import com.tradelock.app.ui.theme.CrimsonLocked
import com.tradelock.app.ui.theme.ObsidianBg
import com.tradelock.app.ui.theme.TextPrimary
import com.tradelock.app.ui.theme.TextSecondary
import com.tradelock.app.ui.theme.TradeLockTheme

class LockOverlayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val nickname = intent.getStringExtra(EXTRA_ACCOUNT_NICKNAME) ?: "Locked Account"
        val expiryMillis = intent.getLongExtra(EXTRA_EXPIRY_MILLIS, 0L)
        val remaining = (expiryMillis - System.currentTimeMillis()).coerceAtLeast(0L)

        setContent {
            TradeLockTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("TRADELOCK ACTIVE", color = CrimsonLocked, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(nickname, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Spacer(Modifier.height(20.dp))
                    Text(formatCountdown(remaining), style = MaterialTheme.typography.displayMedium, color = CrimsonLocked)
                    Spacer(Modifier.height(8.dp))
                    Text("Until ${formatTimestamp(expiryMillis)}", color = TextSecondary)
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { finish() },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonLocked, contentColor = ObsidianBg)
                    ) { Text("Return to TRADELOCK") }
                }
            }
        }
    }

    companion object {
        const val EXTRA_SESSION_ID = "extra_session_id"
        const val EXTRA_ACCOUNT_NICKNAME = "extra_account_nickname"
        const val EXTRA_EXPIRY_MILLIS = "extra_expiry_millis"
    }
}
