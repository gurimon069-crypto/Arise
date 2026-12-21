package com.system.arise.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.CardThemePreset
import com.system.arise.ui.theme.LocalHudSettings
import com.system.arise.ui.theme.SystemMotion
import com.system.arise.ui.theme.SystemThemeTokens
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

/**
 * 7-Layer Solo Leveling Holographic System Window.
 * Strict 0dp sharp corners everywhere; all text stays 100% stationary during rail glitches.
 */
@Composable
fun SystemWindowBlueprint(
    title: String,
    modifier: Modifier = Modifier,
    theme: CardThemePreset = LocalHudSettings.current.themePreset,
    alertSymbol: String = "!",
    showHeader: Boolean = true,
    onClose: (() -> Unit)? = null,
    headerTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val hud = LocalHudSettings.current
    val palette = SystemThemeTokens.paletteFor(theme)
    val haptics = LocalHapticFeedback.current
    val animated = SystemMotion.isAnimated(hud.animSpeed)

    val phase = if (animated) {
        val inf = rememberInfiniteTransition(label = "sysWin")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = SystemMotion.scaledDuration(6000, hud.animSpeed).coerceAtLeast(1800),
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
        p
    } else 0.2f

    // Rare 80-160ms glitch snap state (ONLY affects outer side rails, never text)
    var glitchOffset by remember { mutableFloatStateOf(0f) }
    var glitchActive by remember { mutableStateOf(false) }

    LaunchedEffect(hud.glitchLevel, animated) {
        if (!animated || hud.glitchLevel.intensity <= 0f) {
            glitchOffset = 0f
            glitchActive = false
            return@LaunchedEffect
        }
        val rng = Random(title.hashCode())
        while (true) {
            val waitMs = ((3400 - hud.glitchLevel.intensity * 1800) + rng.nextInt(1800)).toLong()
            delay(waitMs)
            glitchActive = true
            glitchOffset = (rng.nextFloat() * 2f - 1f) * 3.8f * hud.glitchLevel.intensity
            delay((80 + rng.nextInt(80)).toLong())
            glitchActive = false
            glitchOffset = 0f
        }
    }

    val vPad = if (hud.compactMode) 10.dp else 14.dp
    val hPad = if (hud.compactMode) 12.dp else 16.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val w = size.width
                val h = size.height
                val bloomScale = hud.cardGlow.coerceIn(0f, 1.5f)
                val railThickness = 3.dp.toPx()

                // LAYER 1: True 2D elliptical radialGradient ambient blooms (exponential falloff)
                if (bloomScale > 0.02f) {
                    val bleed = 20.dp.toPx() * bloomScale
                    withTransform({
                        translate(left = w / 2f, top = h / 2f)
                        scale(scaleX = (w + bleed * 2f) / w.coerceAtLeast(1f), scaleY = 1f)
                        translate(left = -w / 2f, top = -h / 2f)
                    }) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                0.0f to palette.bloom.copy(alpha = (0.34f * bloomScale).coerceAtMost(0.6f)),
                                0.35f to palette.bloom.copy(alpha = (0.14f * bloomScale).coerceAtMost(0.3f)),
                                0.72f to palette.bloom.copy(alpha = (0.04f * bloomScale).coerceAtMost(0.12f)),
                                1.0f to Color.Transparent,
                                center = Offset(w / 2f, h / 2f),
                                radius = (h.coerceAtLeast(w * 0.55f)) * 0.78f
                            ),
                            center = Offset(w / 2f, h / 2f),
                            radius = (h.coerceAtLeast(w * 0.55f)) * 0.78f
                        )
                    }
                }

                // LAYER 2: Deep obsidian-sapphire void glass
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.glassTop.copy(alpha = hud.cardOpacity),
                            palette.glassBottom.copy(alpha = (hud.cardOpacity + 0.04f).coerceAtMost(0.99f))
                        )
                    ),
                    topLeft = Offset.Zero,
                    size = Size(w, h)
                )

                // Backlit rail spill + subtle corner fracture wisps
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.mid.copy(alpha = 0.16f * bloomScale.coerceAtMost(1.2f)),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = 26.dp.toPx()
                    ),
                    topLeft = Offset.Zero,
                    size = Size(w, 26.dp.toPx())
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.mid.copy(alpha = 0.14f * bloomScale.coerceAtMost(1.2f))
                        ),
                        startY = h - 24.dp.toPx(),
                        endY = h
                    ),
                    topLeft = Offset(0f, h - 24.dp.toPx()),
                    size = Size(w, 24.dp.toPx())
                )

                val wispColor = palette.bright.copy(alpha = 0.12f)
                drawLine(wispColor, Offset(12.dp.toPx(), 10.dp.toPx()), Offset(32.dp.toPx(), 18.dp.toPx()), 1f)
                drawLine(wispColor, Offset(w - 14.dp.toPx(), h - 10.dp.toPx()), Offset(w - 36.dp.toPx(), h - 19.dp.toPx()), 1f)

                // LAYER 3: Asymmetric 6-segment vertical glitch side rails
                val segCount = 6
                val segH = h / segCount
                val breathe = sin(phase * 6.283f) * 0.9.dp.toPx() * if (animated) 1f else 0f
                for (i in 0 until segCount) {
                    val sy = i * segH + 2.dp.toPx()
                    val sh = (segH - 4.dp.toPx()).coerceAtLeast(4f)
                    val segWave = sin(phase * 6.283f + i * 1.15f)
                    val segAlpha = 0.38f + 0.32f * ((segWave + 1f) * 0.5f)
                    val microL = (if (i % 2 == 0) breathe else -breathe) + if (glitchActive && i == 2) glitchOffset else 0f
                    val microR = (if (i % 2 == 0) -breathe else breathe) - if (glitchActive && i == 4) glitchOffset else 0f

                    // Left rail segment
                    drawRect(
                        color = palette.bright.copy(alpha = segAlpha),
                        topLeft = Offset(-railThickness * 0.5f + microL, sy),
                        size = Size(railThickness * 0.72f, sh)
                    )
                    // Right rail segment
                    drawRect(
                        color = palette.bright.copy(alpha = segAlpha),
                        topLeft = Offset(w - railThickness * 0.22f + microR, sy),
                        size = Size(railThickness * 0.72f, sh)
                    )

                    // Rare chromatic ghost snap on active glitch
                    if (glitchActive && (i == 2 || i == 4)) {
                        drawRect(
                            color = SystemThemeTokens.CyanGhost.copy(alpha = 0.48f),
                            topLeft = Offset(-4.dp.toPx() + glitchOffset, sy),
                            size = Size(2.dp.toPx(), sh * 0.7f)
                        )
                        drawRect(
                            color = SystemThemeTokens.BlueGhost.copy(alpha = 0.45f),
                            topLeft = Offset(w + 2.dp.toPx() - glitchOffset, sy),
                            size = Size(2.dp.toPx(), sh * 0.7f)
                        )
                    }
                }

                // Gliding detached shard sliver
                val shardY = ((phase * 1.25f) % 1f) * (h - 24f) + 12f
                drawRect(
                    color = palette.ice.copy(alpha = 0.65f),
                    topLeft = Offset(-4.5.dp.toPx(), shardY),
                    size = Size(1.6.dp.toPx(), 16.dp.toPx())
                )
                drawRect(
                    color = palette.ice.copy(alpha = 0.55f),
                    topLeft = Offset(w + 2.8.dp.toPx(), h - shardY - 12f),
                    size = Size(1.6.dp.toPx(), 12.dp.toPx())
                )

                // Stepped corner anchor pillars
                val pillar = 8.dp.toPx()
                val pColor = palette.bright.copy(alpha = 0.85f)
                drawRect(pColor, Offset(-2.dp.toPx(), -1.dp.toPx()), Size(pillar, 3.dp.toPx()))
                drawRect(pColor, Offset(w - pillar + 2.dp.toPx(), -1.dp.toPx()), Size(pillar, 3.dp.toPx()))
                drawRect(pColor, Offset(-2.dp.toPx(), h - 2.dp.toPx()), Size(pillar, 3.dp.toPx()))
                drawRect(pColor, Offset(w - pillar + 2.dp.toPx(), h - 2.dp.toPx()), Size(pillar, 3.dp.toPx()))

                // LAYER 4: Cantilevered beveled crystalline horizontal plasma rails (8 skewed refraction facets)
                val overhang = 6.dp.toPx()
                val railYPositions = listOf(0f, h)
                railYPositions.forEachIndexed { idx, ry ->
                    val dir = if (idx == 0) 1f else -1f
                    // Base luminous rail beam
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                palette.mid.copy(alpha = 0.75f),
                                palette.ice.copy(alpha = 0.95f),
                                palette.mid.copy(alpha = 0.75f),
                                Color.Transparent
                            ),
                            startX = -overhang,
                            endX = w + overhang
                        ),
                        start = Offset(-overhang, ry),
                        end = Offset(w + overhang, ry),
                        strokeWidth = 2.6.dp.toPx()
                    )

                    // 8 counter-flowing skewed crystalline facets
                    val facetCount = 8
                    val span = w + overhang * 2f
                    val stepW = span / facetCount
                    for (f in 0 until facetCount) {
                        val travel = ((phase * dir) % 1f + 1f) % 1f
                        val fx = -overhang + ((f * stepW + travel * span) % span)
                        val facetW = 14.dp.toPx()
                        val facetPath = Path().apply {
                            moveTo(fx, ry - 1.8.dp.toPx())
                            lineTo(fx + facetW, ry - 1.8.dp.toPx())
                            lineTo(fx + facetW - 5.dp.toPx(), ry + 1.8.dp.toPx())
                            lineTo(fx - 5.dp.toPx(), ry + 1.8.dp.toPx())
                            close()
                        }
                        drawPath(facetPath, color = palette.ice.copy(alpha = 0.34f))
                    }

                    // Feathered radial pinpoint glow flare
                    val flareX = if (idx == 0) (w * (0.15f + 0.7f * phase)) else (w * (0.85f - 0.7f * phase))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.ice.copy(alpha = 0.9f),
                                palette.bright.copy(alpha = 0.45f),
                                Color.Transparent
                            ),
                            center = Offset(flareX, ry),
                            radius = 12.dp.toPx()
                        ),
                        radius = 12.dp.toPx(),
                        center = Offset(flareX, ry)
                    )
                }

                // LAYER 5: Floating inner glass plate with razor-thin distressed border & corner L-brackets
                val inset = 4.dp.toPx()
                drawRect(
                    color = palette.borderHairline.copy(alpha = 0.28f),
                    topLeft = Offset(inset, inset),
                    size = Size((w - inset * 2f).coerceAtLeast(0f), (h - inset * 2f).coerceAtLeast(0f)),
                    style = Stroke(width = 0.9.dp.toPx())
                )

                val lLen = 11.dp.toPx()
                val lColor = palette.bright.copy(alpha = 0.85f)
                val lStroke = 1.4.dp.toPx()
                // Top-left L
                drawLine(lColor, Offset(inset, inset), Offset(inset + lLen, inset), lStroke)
                drawLine(lColor, Offset(inset, inset), Offset(inset, inset + lLen), lStroke)
                // Top-right L
                drawLine(lColor, Offset(w - inset, inset), Offset(w - inset - lLen, inset), lStroke)
                drawLine(lColor, Offset(w - inset, inset), Offset(w - inset, inset + lLen), lStroke)
                // Bottom-left L
                drawLine(lColor, Offset(inset, h - inset), Offset(inset + lLen, h - inset), lStroke)
                drawLine(lColor, Offset(inset, h - inset), Offset(inset, h - inset - lLen), lStroke)
                // Bottom-right L
                drawLine(lColor, Offset(w - inset, h - inset), Offset(w - inset - lLen, h - inset), lStroke)
                drawLine(lColor, Offset(w - inset, h - inset), Offset(w - inset, h - inset - lLen), lStroke)
            }
            .padding(horizontal = hPad, vertical = vPad)
    ) {
        // LAYER 6 & 7: Stationary crisp header strip + content layer
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showHeader) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // [ ! ] Emblem box
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(palette.deep.copy(alpha = 0.72f))
                            .border(1.dp, palette.bright.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = alertSymbol,
                            style = SystemThemeTokens.glowTextStyle(
                                color = palette.ice,
                                glowColor = palette.bright,
                                glowStrength = hud.textGlow,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.sp
                            )
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "[ ${title.uppercase()} ]",
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = SystemThemeTokens.glowTextStyle(
                            color = palette.textCore,
                            glowColor = palette.bright,
                            glowStrength = hud.textGlow,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.9.sp
                        )
                    )
                    if (headerTrailing != null) {
                        headerTrailing()
                        Spacer(Modifier.width(6.dp))
                    }
                    if (onClose != null) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(palette.deep.copy(alpha = 0.5f))
                                .border(1.dp, palette.bright.copy(alpha = 0.7f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (hud.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onClose()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✕",
                                style = SystemThemeTokens.glowTextStyle(
                                    color = palette.ice,
                                    glowColor = palette.bright,
                                    glowStrength = hud.textGlow * 0.8f,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.sp
                                )
                            )
                        }
                    }
                }
                // Fading hairline divider below header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    palette.bright.copy(alpha = 0.75f),
                                    palette.mid.copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Spacer(Modifier.height(10.dp))
            }
            content()
        }
    }
}
