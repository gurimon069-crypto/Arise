package com.system.arise.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

val SnapEase = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

object SystemColors {
    val VoidBlack = Color(0xFF02050D)
    val GlassDeep = Color(0xFF030C22)
    val GlassBase = Color(0xFF02060E)
    val TextPrimary = Color(0xFFF0F7FF)
    val TextSecondary = Color(0xFF7D96B2)
    val TextMuted = Color(0xFF4F647D)
    val InnerPlateBorder = Color(0xFFC8E6FF)
    val MultiplierGold = Color(0xFFFFC442)
}

@Immutable
data class SystemWindowPalette(
    val id: String,
    val label: String,
    val deep: Color,
    val mid: Color,
    val bright: Color,
    val core: Color,
    val bloom: Color,
    val glassTop: Color,
    val glassBottom: Color
)

object SystemPalettes {
    val SystemBlue = SystemWindowPalette(
        id = "SYSTEM_BLUE",
        label = "SYSTEM BLUE",
        deep = Color(0xFF002F99),
        mid = Color(0xFF007BFF),
        bright = Color(0xFF00D4FF),
        core = Color(0xFFD8F8FF),
        bloom = Color(0xFF0052FF),
        glassTop = Color(0xFF030C22),
        glassBottom = Color(0xFF02060E)
    )

    val QuestAmber = SystemWindowPalette(
        id = "QUEST_AMBER",
        label = "QUEST AMBER",
        deep = Color(0xFF6B3D00),
        mid = Color(0xFFD98A14),
        bright = Color(0xFFFFC442),
        core = Color(0xFFFFF5D6),
        bloom = Color(0xFFFF9900),
        glassTop = Color(0xFF1A1002),
        glassBottom = Color(0xFF0A0602)
    )

    val MonarchPurple = SystemWindowPalette(
        id = "MONARCH_PURPLE",
        label = "MONARCH PURPLE",
        deep = Color(0xFF3B008A),
        mid = Color(0xFF7E22CE),
        bright = Color(0xFFC084FC),
        core = Color(0xFFF3E8FF),
        bloom = Color(0xFF7C3AED),
        glassTop = Color(0xFF120324),
        glassBottom = Color(0xFF06020E)
    )

    val WarningCrimson = SystemWindowPalette(
        id = "WARNING_CRIMSON",
        label = "WARNING CRIMSON",
        deep = Color(0xFF6E0014),
        mid = Color(0xFFD91E41),
        bright = Color(0xFFFF4769),
        core = Color(0xFFFFE0E6),
        bloom = Color(0xFFCC002B),
        glassTop = Color(0xFF1C0207),
        glassBottom = Color(0xFF0B0204)
    )

    val LockedSlate = SystemWindowPalette(
        id = "LOCKED_SLATE",
        label = "LOCKED SLATE",
        deep = Color(0xFF1E293B),
        mid = Color(0xFF475569),
        bright = Color(0xFF94A3B8),
        core = Color(0xFFE2E8F0),
        bloom = Color(0xFF334155),
        glassTop = Color(0xFF0B1220),
        glassBottom = Color(0xFF05080F)
    )

    val AllSelectable = listOf(SystemBlue, QuestAmber, MonarchPurple, WarningCrimson)

    fun byId(id: String): SystemWindowPalette = when (id) {
        QuestAmber.id -> QuestAmber
        MonarchPurple.id -> MonarchPurple
        WarningCrimson.id -> WarningCrimson
        LockedSlate.id -> LockedSlate
        else -> SystemBlue
    }
}

@Immutable
data class SystemVisualConfig(
    val themeId: String = SystemPalettes.SystemBlue.id,
    val textGlow: Float = 0.72f,
    val cardGlow: Float = 0.80f,
    val cardOpacity: Float = 0.88f,
    val glitchLevel: Float = 0.25f,
    val animSpeed: Float = 1.0f,
    val particlesEnabled: Boolean = true,
    val compactMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val showLockedDetails: Boolean = false
) {
    val activePalette: SystemWindowPalette
        get() = SystemPalettes.byId(themeId)

    fun scaledDuration(baseMs: Int): Int {
        val safeSpeed = animSpeed.coerceIn(0.4f, 2.5f)
        return (baseMs / safeSpeed).toInt().coerceIn(80, 1200)
    }
}

val LocalSystemVisualConfig = compositionLocalOf { SystemVisualConfig() }
val LocalHapticAction = compositionLocalOf<() -> Unit> { {} }

@Composable
fun ProvideSystemConfig(
    config: SystemVisualConfig,
    onHapticTick: () -> Unit,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalSystemVisualConfig provides config,
        LocalHapticAction provides onHapticTick,
        content = content
    )
}

fun glowTextStyle(
    palette: SystemWindowPalette,
    glowStrength: Float,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    letterSpacing: TextUnit = 0.14.em,
    color: Color = palette.core,
    tabular: Boolean = false,
    fontFamily: FontFamily = FontFamily.SansSerif
): TextStyle = TextStyle(
    color = color,
    fontSize = fontSize,
    fontWeight = fontWeight,
    letterSpacing = letterSpacing,
    fontFamily = fontFamily,
    fontFeatureSettings = if (tabular) "tnum" else null,
    shadow = if (glowStrength > 0.02f) {
        Shadow(
            color = palette.bright.copy(alpha = (0.78f * glowStrength).coerceIn(0f, 0.95f)),
            offset = Offset.Zero,
            blurRadius = (14f * glowStrength).coerceAtLeast(1f)
        )
    } else null
)

fun bodyTextStyle(
    fontSize: TextUnit = 13.sp,
    color: Color = SystemColors.TextPrimary,
    fontWeight: FontWeight = FontWeight.Normal,
    tabular: Boolean = false
): TextStyle = TextStyle(
    color = color,
    fontSize = fontSize,
    fontWeight = fontWeight,
    lineHeight = fontSize * 1.4f,
    fontFeatureSettings = if (tabular) "tnum" else null
)
