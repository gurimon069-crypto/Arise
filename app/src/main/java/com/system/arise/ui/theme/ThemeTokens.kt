package com.system.arise.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.system.arise.data.CardThemePreset
import com.system.arise.data.HudSettings

@Immutable
data class SystemPalette(
    val deep: Color,
    val mid: Color,
    val bright: Color,
    val ice: Color,
    val bloom: Color,
    val glassTop: Color = Color(0xFF041026),
    val glassBottom: Color = Color(0xFF02060E),
    val borderHairline: Color = Color(0xFFA8D8FF),
    val textCore: Color = Color(0xFFF0F7FF),
    val textSecondary: Color = Color(0xFF7D96B2)
)

object SystemThemeTokens {
    val VoidBlack = Color(0xFF02060E)
    val DeepVoid = Color(0xFF041026)
    val IceWhite = Color(0xFFF0F7FF)
    val SlateLabel = Color(0xFF7D96B2)
    val GoldCore = Color(0xFFFFE57F)
    val GoldBright = Color(0xFFFFC442)
    val CyanGhost = Color(0xFF00E5FF)
    val BlueGhost = Color(0xFF0044FF)

    fun paletteFor(preset: CardThemePreset): SystemPalette = when (preset) {
        CardThemePreset.BLUE -> SystemPalette(
            deep = Color(0xFF002F99),
            mid = Color(0xFF007BFF),
            bright = Color(0xFF00D4FF),
            ice = Color(0xFFD8F8FF),
            bloom = Color(0xFF0052FF)
        )
        CardThemePreset.AMBER -> SystemPalette(
            deep = Color(0xFF6B3D00),
            mid = Color(0xFFD98A14),
            bright = Color(0xFFFFC442),
            ice = Color(0xFFFFF5D6),
            bloom = Color(0xFFFF9900),
            borderHairline = Color(0xFFFFDF99)
        )
        CardThemePreset.MONARCH -> SystemPalette(
            deep = Color(0xFF3B008A),
            mid = Color(0xFF7E22CE),
            bright = Color(0xFFC084FC),
            ice = Color(0xFFF3E8FF),
            bloom = Color(0xFF7C3AED),
            borderHairline = Color(0xFFD8B4FE)
        )
        CardThemePreset.CRIMSON -> SystemPalette(
            deep = Color(0xFF6E0014),
            mid = Color(0xFFD91E41),
            bright = Color(0xFFFF4769),
            ice = Color(0xFFFFE0E6),
            bloom = Color(0xFFCC002B),
            borderHairline = Color(0xFFFF9EB0)
        )
        CardThemePreset.SLATE -> SystemPalette(
            deep = Color(0xFF1E293B),
            mid = Color(0xFF475569),
            bright = Color(0xFF94A3B8),
            ice = Color(0xFFE2E8F0),
            bloom = Color(0xFF334155),
            borderHairline = Color(0xFF94A3B8)
        )
    }

    fun glowTextStyle(
        color: Color = IceWhite,
        glowColor: Color,
        glowStrength: Float,
        fontSize: TextUnit,
        fontWeight: FontWeight = FontWeight.Bold,
        letterSpacing: TextUnit = 1.6.sp,
        tabularNums: Boolean = false
    ): TextStyle {
        val alpha = (glowStrength * 0.78f).coerceIn(0f, 0.95f)
        val blur = (glowStrength * 14f).coerceIn(0f, 22f)
        return TextStyle(
            color = color,
            fontFamily = FontFamily.SansSerif,
            fontSize = fontSize,
            fontWeight = fontWeight,
            letterSpacing = letterSpacing,
            fontFeatureSettings = if (tabularNums) "tnum" else null,
            shadow = if (glowStrength > 0.02f) {
                Shadow(
                    color = glowColor.copy(alpha = alpha),
                    offset = Offset.Zero,
                    blurRadius = blur
                )
            } else null
        )
    }

    fun bodyStyle(
        color: Color = SlateLabel,
        fontSize: TextUnit = 12.sp,
        fontWeight: FontWeight = FontWeight.Normal,
        letterSpacing: TextUnit = 0.4.sp,
        tabularNums: Boolean = false
    ): TextStyle = TextStyle(
        color = color,
        fontFamily = FontFamily.SansSerif,
        fontSize = fontSize,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        fontFeatureSettings = if (tabularNums) "tnum" else null
    )
}

val LocalHudSettings = staticCompositionLocalOf { HudSettings() }

@Composable
fun ProvideHudSettings(settings: HudSettings, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalHudSettings provides settings, content = content)
}
