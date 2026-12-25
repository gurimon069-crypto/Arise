package com.arise.focus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object SystemColors {
    val VoidBlack = Color(0xFF04070F)
    val DeepNavy = Color(0xFF071120)
    val GlassFill = Color(0xCC0A1628)
    val GlassFillElevated = Color(0xE00F2038)
    val WireframeBorder = Color(0x99BFE8FF)

    val ElectricBlue = Color(0xFF1EA7FF)
    val CoreCyan = Color(0xFF66E4FF)

    val ShadowViolet = Color(0xFF9B30FF)
    val PenaltyRed = Color(0xFFFF3B5C)

    val TextPrimary = Color(0xFFF0F8FF)
    val TextSecondary = Color(0xFF9BB4CC)
}

private val AriseColorScheme = darkColorScheme(
    primary = SystemColors.ElectricBlue,
    secondary = SystemColors.ShadowViolet,
    error = SystemColors.PenaltyRed,
    background = SystemColors.VoidBlack,
    surface = SystemColors.GlassFill,
    onPrimary = Color.Black,
    onBackground = SystemColors.TextPrimary,
    onSurface = SystemColors.TextPrimary
)

@Composable
fun AriseSystemTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AriseColorScheme,
        content = content
    )
}
