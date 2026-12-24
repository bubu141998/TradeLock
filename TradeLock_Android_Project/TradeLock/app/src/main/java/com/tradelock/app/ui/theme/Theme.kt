package com.tradelock.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkFintechScheme = darkColorScheme(
    primary = EmeraldActive,
    onPrimary = ObsidianBg,
    secondary = CyanAccent,
    onSecondary = ObsidianBg,
    error = CrimsonLocked,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceSlate,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle
)

@Composable
fun TradeLockTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkFintechScheme,
        typography = TradeLockTypography,
        content = content
    )
}
