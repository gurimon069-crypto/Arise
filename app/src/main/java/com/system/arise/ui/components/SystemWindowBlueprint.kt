package com.system.arise.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Remastered Solo Leveling Anime System Window:
 * - Thick cantilevered beveled GLOWING PLASMA BARS on top & bottom (no bouncing circular dots!)
 * - Outer stepped glitch side walls + void gap with faint translucent electric fracture veins
 * - Floating inner dark glass plate with chipped/notched razor-thin #B8E4FF border
 * - Anime-exact header: square box with circular ( ! ) icon + wide bordered [ TITLE ] box
 * - 100% seamless integer-harmonic continuous animation loops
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

    // Seamless 0f -> 1f phase (ALL periodic motion uses integer harmonics or exact modulo 1f)
    val phase = if (animated) {
        val inf = rememberInfiniteTransition(label = "sysWinAnime")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = SystemMotion.scaledDuration(7200, hud.animSpeed).coerceAtLeast(2200),
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
        p
    } else 0.15f

    // Rare 80-150ms glitch snap (ONLY shifts outer side rail segments, text stays 100% stationary)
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
            val waitMs = ((3800 - hud.glitchLevel.intensity * 1900) + rng.nextInt(1800)).toLong()
            delay(waitMs)
            glitchActive = true
            glitchOffset = (rng.nextFloat() * 2f - 1f) * 3.4f * hud.glitchLevel.intensity
            delay((75 + rng.nextInt(75)).toLong())
            glitchActive = false
            glitchOffset = 0f
        }
    }

    val twoPi = 2f * PI.toFloat()
    val vPad = if (hud.compactMode) 16.dp else 20.dp
    val hPad = if (hud.compactMode) 16.dp else 20.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val w = size.width
                val h = size.height
                val bloomScale = hud.cardGlow.coerceIn(0f, 1.5f)
                val barH = 7.dp.toPx()
                val overhang = 8.dp.toPx()
                val innerInsetX = 11.dp.toPx()
                val innerInsetY = 14.dp.toPx()

                // LAYER 1: Ambient outer radial void halo (wide, soft, zero harsh circles)
                if (bloomScale > 0.02f) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                palette.bloom.copy(alpha = (0.28f * bloomScale).coerceAtMost(0.55f)),
                                palette.deep.copy(alpha = (0.14f * bloomScale).coerceAtMost(0.32f)),
                                palette.deep.copy(alpha = (0.14f * bloomScale).coerceAtMost(0.32f)),
                                palette.bloom.copy(alpha = (0.28f * bloomScale).coerceAtMost(0.55f))
                            )
                        ),
                        topLeft = Offset(-overhang, -10.dp.toPx()),
                        size = Size(w + overhang * 2f, h + 20.dp.toPx())
                    )
                }

                // LAYER 2: Outer translucent obsidian-cobalt aura panel
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF041436).copy(alpha = (hud.cardOpacity * 0.78f).coerceIn(0.45f, 0.9f)),
                            Color(0xFF010612).copy(alpha = (hud.cardOpacity * 0.92f).coerceIn(0.55f, 0.96f)),
                            Color(0xFF041436).copy(alpha = (hud.cardOpacity * 0.78f).coerceIn(0.45f, 0.9f))
                        )
                    ),
                    topLeft = Offset.Zero,
                    size = Size(w, h)
                )

                // LAYER 2B: Subtle organic crystalline fracture veins in the gap (just like anime ref)
                val veinColor = palette.bright.copy(alpha = 0.16f + 0.05f * sin(phase * twoPi))
                val veinThin = 1.dp.toPx()
                // Top-left & top-right veins
                drawLine(veinColor, Offset(4f, 12f), Offset(38f, 34f), veinThin)
                drawLine(veinColor, Offset(38f, 34f), Offset(22f, 64f), veinThin)
                drawLine(veinColor, Offset(w - 6f, 14f), Offset(w - 44f, 38f), veinThin)
                drawLine(veinColor, Offset(w - 44f, 38f), Offset(w - 28f, 70f), veinThin)
                // Bottom veins
                drawLine(veinColor, Offset(6f, h - 14f), Offset(42f, h - 38f), veinThin)
                drawLine(veinColor, Offset(w - 8f, h - 12f), Offset(w - 46f, h - 36f), veinThin)

                // LAYER 3: Thick stepped outer side walls + seamless micro-breathing glitch segments
                val segCount = 6
                val usableH = (h - barH * 2f).coerceAtLeast(10f)
                val segH = usableH / segCount
                val breathe = sin(phase * twoPi) * 0.75.dp.toPx() * if (animated) 1f else 0f

                for (i in 0 until segCount) {
                    val sy = barH + i * segH + 2.dp.toPx()
                    val sh = (segH - 4.dp.toPx()).coerceAtLeast(4f)
                    val segAlpha = 0.36f + 0.30f * ((sin(phase * twoPi + i * 1.0472f) + 1f) * 0.5f)
                    val microL = (if (i % 2 == 0) breathe else -breathe) + if (glitchActive && i == 2) glitchOffset else 0f
                    val microR = (if (i % 2 == 0) -breathe else breathe) - if (glitchActive && i == 4) glitchOffset else 0f

                    // Main outer wall rib
                    drawRect(
                        color = palette.bright.copy(alpha = segAlpha),
                        topLeft = Offset(microL - 1.5.dp.toPx(), sy),
                        size = Size(2.4.dp.toPx(), sh)
                    )
                    drawRect(
                        color = palette.bright.copy(alpha = segAlpha),
                        topLeft = Offset(w - 0.9.dp.toPx() + microR, sy),
                        size = Size(2.4.dp.toPx(), sh)
                    )
                    // Inner stepped parallel tech rail
                    drawRect(
                        color = palette.mid.copy(alpha = segAlpha * 0.65f),
                        topLeft = Offset(4.dp.toPx(), sy + 3f),
                        size = Size(1.3.dp.toPx(), (sh - 6f).coerceAtLeast(2f))
                    )
                    drawRect(
                        color = palette.mid.copy(alpha = segAlpha * 0.65f),
                        topLeft = Offset(w - 5.3.dp.toPx(), sy + 3f),
                        size = Size(1.3.dp.toPx(), (sh - 6f).coerceAtLeast(2f))
                    )

                    if (glitchActive && (i == 2 || i == 4)) {
                        drawRect(
                            color = SystemThemeTokens.CyanGhost.copy(alpha = 0.52f),
                            topLeft = Offset(-4.dp.toPx() + glitchOffset, sy),
                            size = Size(2.dp.toPx(), sh * 0.72f)
                        )
                        drawRect(
                            color = SystemThemeTokens.BlueGhost.copy(alpha = 0.48f),
                            topLeft = Offset(w + 2.dp.toPx() - glitchOffset, sy),
                            size = Size(2.dp.toPx(), sh * 0.72f)
                        )
                    }
                }

                // LAYER 4: THICK CANTILEVERED BEVELED GLOWING PLASMA BARS (Top & Bottom)
                fun drawPlasmaBar(isTop: Boolean) {
                    val yTop = if (isTop) 0f else h - barH
                    val bevel = 9.dp.toPx()
                    val dir = if (isTop) 1f else -1f

                    // Beveled trapezoid plasma wing shape (matches anime 24318.jpg / 24242.jpg!)
                    val barPath = Path().apply {
                        if (isTop) {
                            moveTo(-overhang, yTop)
                            lineTo(w + overhang, yTop)
                            lineTo(w + overhang - bevel, yTop + barH)
                            lineTo(-overhang + bevel, yTop + barH)
                        } else {
                            moveTo(-overhang + bevel, yTop)
                            lineTo(w + overhang - bevel, yTop)
                            lineTo(w + overhang, yTop + barH)
                            lineTo(-overhang, yTop + barH)
                        }
                        close()
                    }

                    // Wide soft outward plasma bloom (NO round dots!)
                    val bloomGlowH = 18.dp.toPx() * bloomScale.coerceAtLeast(0.4f)
                    val bloomCenterY = if (isTop) yTop + barH * 0.45f else yTop + barH * 0.55f
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                palette.bloom.copy(alpha = (0.48f * bloomScale).coerceAtMost(0.75f)),
                                palette.bright.copy(alpha = (0.28f * bloomScale).coerceAtMost(0.5f)),
                                palette.bloom.copy(alpha = (0.48f * bloomScale).coerceAtMost(0.75f)),
                                Color.Transparent
                            ),
                            startY = bloomCenterY - bloomGlowH,
                            endY = bloomCenterY + bloomGlowH
                        ),
                        topLeft = Offset(-overhang, bloomCenterY - bloomGlowH),
                        size = Size(w + overhang * 2f, bloomGlowH * 2f)
                    )

                    // Solid glowing crystalline body gradient
                    drawPath(
                        path = barPath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                palette.mid.copy(alpha = 0.82f),
                                palette.bright.copy(alpha = 0.96f),
                                palette.ice,
                                palette.bright.copy(alpha = 0.96f),
                                palette.mid.copy(alpha = 0.82f)
                            ),
                            startX = -overhang,
                            endX = w + overhang
                        )
                    )

                    // Seamless counter-flowing skewed crystalline shards inside the plasma bar
                    val shardCount = 9
                    val totalSpan = w + overhang * 2f
                    val stepW = totalSpan / shardCount
                    clipRect(left = -overhang, top = yTop, right = w + overhang, bottom = yTop + barH) {
                        for (s in 0 until shardCount) {
                            // Exact modulo wrap with integer speed = ZERO jump!
                            val rawPos = ((s.toFloat() / shardCount) + (phase * dir)) % 1f
                            val norm = if (rawPos < 0f) rawPos + 1f else rawPos
                            val sx = -overhang + norm * totalSpan
                            val shardW = stepW * 0.42f
                            val alpha = 0.16f + 0.32f * sin(norm * PI.toFloat()).coerceIn(0f, 1f)
                            val shardPath = Path().apply {
                                moveTo(sx, yTop)
                                lineTo(sx + shardW, yTop)
                                lineTo(sx + shardW - 6.dp.toPx(), yTop + barH)
                                lineTo(sx - 6.dp.toPx(), yTop + barH)
                                close()
                            }
                            drawPath(shardPath, color = palette.ice.copy(alpha = alpha))
                        }

                        // Soft wide horizontal plasma sheen sweep (replaces cheesy round pinpoint dots!)
                        val sheenRaw = if (isTop) phase else (1f - phase)
                        val sheenX = -overhang + sheenRaw * (totalSpan + 80.dp.toPx()) - 40.dp.toPx()
                        val sheenFade = sin(sheenRaw * PI.toFloat()).coerceIn(0f, 1f)
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.72f * sheenFade), Color.Transparent),
                                startX = sheenX - 42.dp.toPx(),
                                endX = sheenX + 42.dp.toPx()
                            ),
                            topLeft = Offset(sheenX - 42.dp.toPx(), yTop),
                            size = Size(84.dp.toPx(), barH)
                        )
                    }

                    // Razor-sharp white-hot plasma inner core line
                    val coreY = if (isTop) yTop + barH * 0.38f else yTop + barH * 0.62f
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                palette.bright.copy(alpha = 0.4f),
                                Color.White.copy(alpha = 0.96f),
                                Color.White.copy(alpha = 0.96f),
                                palette.bright.copy(alpha = 0.4f)
                            ),
                            startX = -overhang + bevel * 0.4f,
                            endX = w + overhang - bevel * 0.4f
                        ),
                        start = Offset(-overhang + bevel * 0.4f, coreY),
                        end = Offset(w + overhang - bevel * 0.4f, coreY),
                        strokeWidth = 1.6.dp.toPx()
                    )

                    // Crisp outer bevel border
                    drawPath(
                        path = barPath,
                        color = palette.ice.copy(alpha = 0.75f),
                        style = Stroke(width = 0.9.dp.toPx())
                    )
                }

                drawPlasmaBar(isTop = true)
                drawPlasmaBar(isTop = false)

                // LAYER 5: Floating INNER dark glass plate with chipped/notched #B8E4FF border
                val innerW = (w - innerInsetX * 2f).coerceAtLeast(0f)
                val innerH = (h - innerInsetY * 2f).coerceAtLeast(0f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF030B1B).copy(alpha = (hud.cardOpacity * 0.88f).coerceIn(0.6f, 0.97f)),
                            Color(0xFF01050E).copy(alpha = (hud.cardOpacity * 0.94f).coerceIn(0.68f, 0.99f))
                        )
                    ),
                    topLeft = Offset(innerInsetX, innerInsetY),
                    size = Size(innerW, innerH)
                )
                drawRect(
                    color = palette.borderHairline.copy(alpha = 0.56f),
                    topLeft = Offset(innerInsetX, innerInsetY),
                    size = Size(innerW, innerH),
                    style = Stroke(width = 1.dp.toPx())
                )
                // Crisp anime corner L-ticks on the inner plate
                val tick = 9.dp.toPx()
                val tickColor = palette.ice.copy(alpha = 0.92f)
                val ts = 1.5.dp.toPx()
                drawLine(tickColor, Offset(innerInsetX, innerInsetY), Offset(innerInsetX + tick, innerInsetY), ts)
                drawLine(tickColor, Offset(innerInsetX, innerInsetY), Offset(innerInsetX, innerInsetY + tick), ts)
                drawLine(tickColor, Offset(w - innerInsetX, innerInsetY), Offset(w - innerInsetX - tick, innerInsetY), ts)
                drawLine(tickColor, Offset(w - innerInsetX, innerInsetY), Offset(w - innerInsetX, innerInsetY + tick), ts)
                drawLine(tickColor, Offset(innerInsetX, h - innerInsetY), Offset(innerInsetX + tick, h - innerInsetY), ts)
                drawLine(tickColor, Offset(innerInsetX, h - innerInsetY), Offset(innerInsetX, h - innerInsetY - tick), ts)
                drawLine(tickColor, Offset(w - innerInsetX, h - innerInsetY), Offset(w - innerInsetX - tick, h - innerInsetY), ts)
                drawLine(tickColor, Offset(w - innerInsetX, h - innerInsetY), Offset(w - innerInsetX, h - innerInsetY - tick), ts)
            }
            .padding(horizontal = hPad, vertical = vPad)
    ) {
        // LAYER 6 & 7: Anime-Exact Header (Boxed circular ( ! ) icon + Separate wide boxed TITLE)
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showHeader) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Square framed emblem with glowing circle ring (matches anime 24318.jpg / 24242.jpg!)
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(palette.deep.copy(alpha = 0.55f))
                            .border(1.dp, palette.borderHairline.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(20.dp)) {
                            drawCircle(
                                color = palette.ice.copy(alpha = 0.9f),
                                style = Stroke(width = 1.4.dp.toPx())
                            )
                        }
                        Text(
                            text = alertSymbol,
                            style = SystemThemeTokens.glowTextStyle(
                                color = palette.ice,
                                glowColor = palette.bright,
                                glowStrength = hud.textGlow,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.sp
                            )
                        )
                    }
                    Spacer(Modifier.width(7.dp))
                    // Separate wide thin-bordered TITLE box (no ugly brackets inside!)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .background(palette.deep.copy(alpha = 0.30f))
                            .border(0.95.dp, palette.borderHairline.copy(alpha = 0.72f))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = title.uppercase(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = SystemThemeTokens.glowTextStyle(
                                color = palette.textCore,
                                glowColor = palette.bright,
                                glowStrength = hud.textGlow,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.4.sp
                            )
                        )
                    }
                    if (headerTrailing != null) {
                        Spacer(Modifier.width(6.dp))
                        headerTrailing()
                    }
                    if (onClose != null) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(palette.deep.copy(alpha = 0.45f))
                                .border(1.dp, palette.borderHairline.copy(alpha = 0.8f))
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
                                    glowStrength = hud.textGlow * 0.85f,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.sp
                                )
                            )
                        }
                    }
                }
            }
            content()
        }
    }
}
