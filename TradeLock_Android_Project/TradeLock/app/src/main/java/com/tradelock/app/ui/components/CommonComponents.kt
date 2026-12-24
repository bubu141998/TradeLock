package com.tradelock.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tradelock.app.domain.model.AccountLockStatus
import com.tradelock.app.ui.theme.AmberDim
import com.tradelock.app.ui.theme.AmberEmergency
import com.tradelock.app.ui.theme.BorderSubtle
import com.tradelock.app.ui.theme.CrimsonDim
import com.tradelock.app.ui.theme.CrimsonLocked
import com.tradelock.app.ui.theme.EmeraldActive
import com.tradelock.app.ui.theme.EmeraldDim
import com.tradelock.app.ui.theme.SurfaceSlate
import com.tradelock.app.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatusBadge(status: AccountLockStatus) {
    val (bg, fg) = when (status) {
        AccountLockStatus.ACTIVE -> EmeraldDim to EmeraldActive
        AccountLockStatus.LOCKED -> CrimsonDim to CrimsonLocked
        AccountLockStatus.EMERGENCY_ACCESS -> AmberDim to AmberEmergency
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = status.label,
                color = fg,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun KpiCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
        border = BorderStroke(1.dp, BorderSubtle),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.headlineSmall, color = accent)
        }
    }
}

fun formatCountdown(remainingMillis: Long): String {
    val totalSec = (remainingMillis.coerceAtLeast(0L)) / 1000L
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

fun formatTimestamp(epochMillis: Long): String {
    val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
    return fmt.format(Date(epochMillis))
}

@Composable
fun EnforcementModeBanner(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AmberDim.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, AmberEmergency.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = AmberEmergency
        )
    }
}
