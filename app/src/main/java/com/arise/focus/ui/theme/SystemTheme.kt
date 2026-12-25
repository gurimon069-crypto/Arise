package com.arise.focus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.arise.focus.data.SystemMode

object SystemColors {
    val VoidBlack = Color(0xFF02050B)
    val GlassFill = Color(0xB8061428)
    val GlassFillElevated = Color(0xD40A1E3B)
    val WireframeBorder = Color(0xCCE3F6FF)

    val ElectricBlue = Color(0xFF0088FF)
    val CoreCyan = Color(0xFF3CE5FF)
    val PlasmaWhite = Color(0xFFEAFBFF)

    val ShadowViolet = Color(0xFF9E2BFF)
    val PenaltyRed = Color(0xFFFF1E42)

    val TextPrimary = Color(0xFFF4FBFF)
    val TextSecondary = Color(0xFF9AB4CC)
}

@Immutable
data class SystemPalette(
    val deep: Color,
    val core: Color,
    val highlight: Color,
    val filament: Color,
    val glassTop: Color,
    val glassMid: Color,
    val glassBottom: Color
)

fun paletteForMode(mode: SystemMode): SystemPalette = when (mode) {
    SystemMode.STANDBY -> SystemPalette(
        deep = Color(0xFF0048FF),
        core = Color(0xFF0095FF),
        highlight = Color(0xFF4CEEFF),
        filament = Color(0xFFEAFBFF),
        glassTop = Color(0xCC06162E),
        glassMid = Color(0xBF030C1A),
        glassBottom = Color(0xCC051329)
    )
    SystemMode.ARISE_ACTIVE -> SystemPalette(
        deep = Color(0xFF4A00B8),
        core = Color(0xFF9E2BFF),
        highlight = Color(0xFFE380FF),
        filament = Color(0xFFFAF0FF),
        glassTop = Color(0xCC1B0733),
        glassMid = Color(0xBF0F041F),
        glassBottom = Color(0xCC16062B)
    )
    SystemMode.PENALTY -> SystemPalette(
        deep = Color(0xFF9E001C),
        core = Color(0xFFFF1E42),
        highlight = Color(0xFFFF758F),
        filament = Color(0xFFFFF0F3),
        glassTop = Color(0xCC2B0610),
        glassMid = Color(0xBF170309),
        glassBottom = Color(0xCC24050D)
    )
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
