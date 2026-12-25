package com.arise.focus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object SystemColors {
    val VoidBlack = Color(0xFF02050B)
    val DeepNavy = Color(0xFF050F1F)
    val GlassFill = Color(0xB8061428)
    val GlassFillElevated = Color(0xD40A1E3B)
    val WireframeBorder = Color(0xCCE3F6FF)

    // Razor-sharp anime electric cobalt/sapphire/cyan
    val ElectricBlue = Color(0xFF0088FF)
    val CoreCyan = Color(0xFF3CE5FF)
    val PlasmaWhite = Color(0xFFEAFBFF)

    // Shadow Violet (Active Focus / Arise)
    val ShadowViolet = Color(0xFFA020FF)

    // Penalty Crimson
    val PenaltyRed = Color(0xFFFF2442)

    val TextPrimary = Color(0xFFF4FBFF)
    val TextSecondary = Color(0xFF96B8D6)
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
