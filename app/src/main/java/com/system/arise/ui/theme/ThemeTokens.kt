package com.system.arise.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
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
    val glassTop: Color = Color(0xFF041129),
    val glassBottom: Color = Color(0xFF020712),
    val borderHairline: Color = Color(0xFFB8E4FF),
    val textCore: Color = Color(0xFFF2F9FF),
    val textSecondary: Color = Color(0xFF87A4C4)
)

object SystemThemeTokens {
    val VoidBlack = Color(0xFF02060E)
    val DeepVoid = Color(0xFF041129)
    val IceWhite = Color(0xFFF2F9FF)
    val SlateLabel = Color(0xFF87A4C4)
    val GoldCore = Color(0xFFFFE57F)
    val GoldBright = Color(0xFFFFC442)
    val CyanGhost = Color(0xFF00E5FF)
    val BlueGhost = Color(0xFF0044FF)

    // Anime-authentic inline alert/buff text colors
    val PenaltyRed = Color(0xFFFF3358)
    val BuffGreen = Color(0xFF39FF9C)
    val PlayerCyan = Color(0xFF7CEBFF)

    fun paletteFor(preset: CardThemePreset): SystemPalette = when (preset) {
        CardThemePreset.BLUE -> SystemPalette(
            deep = Color(0xFF0032B3),
            mid = Color(0xFF007FFF),
            bright = Color(0xFF19D8FF),
            ice = Color(0xFFE0FAFF),
            bloom = Color(0xFF005CFF),
            borderHairline = Color(0xFFB8E4FF)
        )
        CardThemePreset.AMBER -> SystemPalette(
            deep = Color(0xFF704000),
            mid = Color(0xFFE09114),
            bright = Color(0xFFFFCA45),
            ice = Color(0xFFFFF8DC),
            bloom = Color(0xFFFF9B00),
            borderHairline = Color(0xFFFFE3A3)
        )
        CardThemePreset.MONARCH -> SystemPalette(
            deep = Color(0xFF420099),
            mid = Color(0xFF8A2BE2),
            bright = Color(0xFFC58AFF),
            ice = Color(0xFFF5ECFF),
            bloom = Color(0xFF7C3AED),
            borderHairline = Color(0xFFDFC2FF)
        )
        CardThemePreset.CRIMSON -> SystemPalette(
            deep = Color(0xFF7A0018),
            mid = Color(0xFFE01F45),
            bright = Color(0xFFFF4D6E),
            ice = Color(0xFFFFE5EB),
            bloom = Color(0xFFD9002B),
            borderHairline = Color(0xFFFFA8B8)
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
        tabularNums: Boolean = false,
        fontStyle: FontStyle = FontStyle.Normal
    ): TextStyle {
        val alpha = (glowStrength * 0.85f).coerceIn(0f, 0.98f)
        val blur = (glowStrength * 16f).coerceIn(0f, 26f)
        return TextStyle(
            color = color,
            fontFamily = SystemFonts.Display,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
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

    private val redKeywords = Regex(
        "\\b(penalty|penalties|resets?|danger|urgent|warning|missed|misses|weak|abandon|discarded|wipe|failed|locked|depleted|consumes)\\b",
        RegexOption.IGNORE_CASE
    )
    private val greenKeywords = Regex(
        "\\b(active|unlocked|completed|cleared|balanced|bonus|peak|recovery|accepted|ready|sync|online|gained|boost)\\b|\\+\\d+\\s*XP|\\+\\d+\\.\\d+x",
        RegexOption.IGNORE_CASE
    )
    private val cyanKeywords = Regex(
        "\\b(Player|Monarch|System|Sovereign|Streak Freeze)\\b",
        RegexOption.IGNORE_CASE
    )

    /**
     * Anime-exact inline keyword highlighter:
     * - Penalty/danger words glow crimson red
     * - Buff/XP/unlocked words glow emerald green
     * - Player/System/Monarch terms glow italic ice-cyan
     */
    fun animeAnnotatedText(text: String, glowStrength: Float = 0.85f): AnnotatedString {
        return buildAnnotatedString {
            append(text)
            val glowBlur = (glowStrength * 10f).coerceIn(0f, 16f)
            val glowAlpha = (glowStrength * 0.72f).coerceIn(0f, 0.9f)

            redKeywords.findAll(text).forEach { m ->
                addStyle(
                    SpanStyle(
                        color = PenaltyRed,
                        fontWeight = FontWeight.Bold,
                        shadow = if (glowStrength > 0.05f) Shadow(PenaltyRed.copy(alpha = glowAlpha), Offset.Zero, glowBlur) else null
                    ),
                    m.range.first,
                    m.range.last + 1
                )
            }
            greenKeywords.findAll(text).forEach { m ->
                addStyle(
                    SpanStyle(
                        color = BuffGreen,
                        fontWeight = FontWeight.Bold,
                        shadow = if (glowStrength > 0.05f) Shadow(BuffGreen.copy(alpha = glowAlpha), Offset.Zero, glowBlur) else null
                    ),
                    m.range.first,
                    m.range.last + 1
                )
            }
            cyanKeywords.findAll(text).forEach { m ->
                addStyle(
                    SpanStyle(
                        color = PlayerCyan,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        shadow = if (glowStrength > 0.05f) Shadow(PlayerCyan.copy(alpha = glowAlpha), Offset.Zero, glowBlur) else null
                    ),
                    m.range.first,
                    m.range.last + 1
                )
            }
        }
    }
}

val LocalHudSettings = staticCompositionLocalOf { HudSettings() }

@Composable
fun ProvideHudSettings(settings: HudSettings, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalHudSettings provides settings, content = content)
}


object SystemFonts {
    val Display = FontFamily.Monospace
    val Body = FontFamily.SansSerif
}

object SystemIcons {
    const val STATUS = "◈"
    const val STUDY = "◎"
    const val LIFE = "✚"
    const val GROWTH = "◬"
    const val QUESTS = "▣"
    const val SYSTEM = "⚙"
    const val WARNING = "!"
    const val DAILY = "▸"
    const val BOSS = "❖"
    const val TROPHY = "★"
    const val TREE = "⌘"
    const val BACKUP = "⇅"
    const val RESET = "↺"
}
