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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.system.arise.theme.LocalHapticAction
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SystemWindowPalette
import com.system.arise.theme.glowTextStyle
import kotlin.math.sin
import kotlin.random.Random

/**
 * 7-Layer Ditto-Replica Solo Leveling Holographic System Window
 * Upgraded directly from reference frames 24122.png, 24120.png, 24818.jpg,
 * 24242.jpg, 24318.jpg, 24319.jpg, and 24320.jpg:
 *
 * 1. 2D elliptical ambient void bloom (never flat 1D horizontal bands)
 * 2. Deep translucent obsidian-sapphire glass slab + margin smoky blue energy
 *    pockets + branching vein fractures (calm center) + faint diagonal streaks
 * 3. Asymmetrical 3-plane FILLED + STROKED carved stepped vertical side rails
 *    (outer bright catch-light + mid translucent cutout plate + inner dark wing
 *    + hugging micro-slivers + vertical pulse + rare micro-flickers)
 * 4. Cantilevered crystalline horizontal plasma rails (8.5dp overhang, 45° beveled
 *    emitter tips, secondary recessed inner ledge, 8 counter-flowing skewed
 *    angular crystal refraction facets, incandescent white-cyan inner core edge,
 *    and 4 soft feathered pinpoint flares)
 * 5. Floating sharp 90° inner glass plate with micro-notched 0.9dp icy border
 * 6. Header: square [ ◯! ] circular exclamation glyph box (matching 24818/24242/24120)
 *    + centered wide [ TITLE ] rectangle + optional theme-matched [ ✕ ] close button
 * 7. Dynamic palette token mapping across all 5 official themes (including 24320 Monarch Purple)
 */
@Composable
fun AnimeSystemWindow(
    title: String,
    modifier: Modifier = Modifier,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette,
    showHeader: Boolean = true,
    headerGlyph: String = "!",
    onClose: (() -> Unit)? = null,
    heroPadding: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val config = LocalSystemVisualConfig.current
    val haptic = LocalHapticAction.current
    val seed = remember(title) { title.hashCode() }

    val transition = rememberInfiniteTransition(label = "window_fx_$seed")
    val flowPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = config.scaledDuration(5600), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rail_flow"
    )
    val pulsePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = config.scaledDuration(3400), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_phase"
    )
    val flickerSeed by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "micro_flicker"
    )

    val outerBleedV = 16.dp
    val sideInset = if (config.compactMode) 10.dp else if (heroPadding) 16.dp else 13.dp
    val vertInset = if (config.compactMode) 9.dp else if (heroPadding) 13.dp else 11.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { clip = false }
            .padding(vertical = outerBleedV, horizontal = 9.dp)
    ) {
        // Layers 1..5 cached in drawWithCache behind stationary inner content
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val railH = 6.5.dp.toPx()
                    val cantilever = 8.5.dp.toPx()
                    val tipBevel = 5.5.dp.toPx()
                    val innerRect = Rect(
                        left = sideInset.toPx(),
                        top = vertInset.toPx(),
                        right = w - sideInset.toPx(),
                        bottom = h - vertInset.toPx()
                    )

                    // Layer 3: Asymmetric 3-plane carved vertical contour plates (24122.png)
                    val leftWing = buildLeftRailPlane(h, railH, outerOffset = 10.dp.toPx(), stepOut = 5.5.dp.toPx())
                    val leftMid = buildLeftRailPlane(h, railH, outerOffset = 4.5.dp.toPx(), stepOut = -1.5.dp.toPx())
                    val leftOuter = buildLeftCatchLight(h, railH)

                    val rightWing = buildRightRailPlane(w, h, railH, outerOffset = 10.dp.toPx(), stepOut = 5.5.dp.toPx())
                    val rightMid = buildRightRailPlane(w, h, railH, outerOffset = 4.5.dp.toPx(), stepOut = -1.5.dp.toPx())
                    val rightOuter = buildRightCatchLight(w, h, railH)

                    // Layer 4: Top & bottom cantilevered plasma beams (24818.jpg / 24242.jpg / 24319.jpg)
                    val topRailPath = buildBeveledRailPath(
                        left = -cantilever,
                        right = w + cantilever,
                        top = -railH * 0.55f,
                        bottom = railH * 0.55f,
                        bevel = tipBevel,
                        pointDown = true
                    )
                    val bottomRailPath = buildBeveledRailPath(
                        left = -cantilever,
                        right = w + cantilever,
                        top = h - railH * 0.55f,
                        bottom = h + railH * 0.55f,
                        bevel = tipBevel,
                        pointDown = false
                    )

                    // Layer 2: Concentrated smoky fractured energy wisps in margins & corners
                    val marginWisps = buildMarginFractureWisps(w, h, seed)
                    val energyPockets = buildCornerEnergyPockets(w, h, seed)

                    // Layer 5: Seeded micro-notches for distressed floating inner plate
                    val notchRng = Random(seed + 137)
                    val notchSplits = buildList {
                        repeat(7) {
                            add(Pair(0, 0.08f + notchRng.nextFloat() * 0.84f))
                            add(Pair(1, 0.08f + notchRng.nextFloat() * 0.84f))
                        }
                        repeat(5) {
                            add(Pair(2, 0.12f + notchRng.nextFloat() * 0.76f))
                            add(Pair(3, 0.12f + notchRng.nextFloat() * 0.76f))
                        }
                    }

                    onDrawBehind {
                        val glowScale = config.cardGlow.coerceIn(0f, 1.4f)
                        val pulseBoost = 0.88f + 0.18f * pulsePhase
                        val rareFlicker = if (
                            config.glitchLevel > 0.05f &&
                            (flickerSeed in 0.72f..0.75f || flickerSeed in 0.94f..0.96f)
                        ) 1f - (0.32f * config.glitchLevel) else 1f

                        // ── LAYER 1: 2D Elliptical Ambient Void Bloom ──
                        if (glowScale > 0.02f) {
                            drawEllipticalBloom(
                                center = Offset(w * 0.5f, 0f),
                                rx = w * 0.68f,
                                ry = 40.dp.toPx(),
                                color = palette.bloom,
                                peakAlpha = 0.42f * glowScale * pulseBoost
                            )
                            drawEllipticalBloom(
                                center = Offset(w * 0.5f, h),
                                rx = w * 0.68f,
                                ry = 40.dp.toPx(),
                                color = palette.bloom,
                                peakAlpha = 0.38f * glowScale * pulseBoost
                            )
                            // Local corner hotspot pools matching 24818.jpg / 24320.jpg
                            listOf(
                                Offset(w * 0.12f, 0f),
                                Offset(w * 0.88f, 0f),
                                Offset(w * 0.15f, h),
                                Offset(w * 0.85f, h)
                            ).forEach { pt ->
                                drawEllipticalBloom(
                                    center = pt,
                                    rx = 58.dp.toPx(),
                                    ry = 24.dp.toPx(),
                                    color = palette.bright,
                                    peakAlpha = 0.24f * glowScale
                                )
                            }
                            // Dim side perimeter aura
                            drawEllipticalBloom(
                                center = Offset(0f, h * 0.5f),
                                rx = 26.dp.toPx(),
                                ry = h * 0.56f,
                                color = palette.deep,
                                peakAlpha = 0.14f * glowScale
                            )
                            drawEllipticalBloom(
                                center = Offset(w, h * 0.5f),
                                rx = 26.dp.toPx(),
                                ry = h * 0.56f,
                                color = palette.deep,
                                peakAlpha = 0.14f * glowScale
                            )
                        }

                        // ── LAYER 2: Translucent Obsidian-Sapphire Glass Slab + Energy Pockets ──
                        val slabAlpha = config.cardOpacity.coerceIn(0.45f, 0.98f)
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    palette.glassTop.copy(alpha = slabAlpha),
                                    palette.glassBottom.copy(alpha = (slabAlpha + 0.05f).coerceAtMost(0.98f))
                                )
                            ),
                            size = Size(w, h)
                        )
                        // Inward backlit rail spill (soft exponential decay, calm behind center text)
                        drawRect(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to palette.mid.copy(alpha = 0.26f * glowScale),
                                    0.12f to palette.deep.copy(alpha = 0.09f * glowScale),
                                    0.5f to Color.Transparent,
                                    0.88f to palette.deep.copy(alpha = 0.09f * glowScale),
                                    1.0f to palette.mid.copy(alpha = 0.24f * glowScale)
                                )
                            ),
                            size = Size(w, h)
                        )

                        // Smoky blue/violet corner energy pockets (24122.png / 24818.jpg)
                        energyPockets.forEach { (pt, r, a) ->
                            drawEllipticalBloom(
                                center = pt,
                                rx = r * 1.15f,
                                ry = r * 0.90f,
                                color = palette.bright,
                                peakAlpha = a * glowScale * rareFlicker
                            )
                        }

                        // Faint diagonal glass reflection streaks (24120.png)
                        val streakAlpha = 0.05f + 0.015f * pulsePhase
                        drawLine(
                            color = palette.core.copy(alpha = streakAlpha),
                            start = Offset(w * 0.05f, 0f),
                            end = Offset(w * 0.29f, h * 0.58f),
                            strokeWidth = 9.dp.toPx()
                        )
                        drawLine(
                            color = palette.core.copy(alpha = streakAlpha * 0.72f),
                            start = Offset(w * 0.68f, h * 0.42f),
                            end = Offset(w * 0.95f, h),
                            strokeWidth = 6.dp.toPx()
                        )

                        // Branching margin fracture veins (kept bright on edges, calm <0.08 behind center)
                        marginWisps.forEach { (path, alpha) ->
                            drawPath(
                                path = path,
                                color = palette.bright.copy(alpha = alpha * rareFlicker),
                                style = Stroke(width = 0.95.dp.toPx(), cap = StrokeCap.Square)
                            )
                            drawPath(
                                path = path,
                                color = palette.core.copy(alpha = alpha * 0.42f * rareFlicker),
                                style = Stroke(width = 0.4.dp.toPx())
                            )
                        }

                        // ── LAYER 3: 3-Plane Carved Stepped Vertical Side Rails (24122.png) ──
                        // Plane 1: Inner recessed translucent cobalt wing
                        drawPath(leftWing, color = palette.deep.copy(alpha = 0.58f * rareFlicker))
                        drawPath(rightWing, color = palette.deep.copy(alpha = 0.58f * rareFlicker))
                        drawPath(leftWing, color = palette.mid.copy(alpha = 0.40f * rareFlicker), style = Stroke(0.75.dp.toPx()))
                        drawPath(rightWing, color = palette.mid.copy(alpha = 0.40f * rareFlicker), style = Stroke(0.75.dp.toPx()))

                        // Plane 2: Mid ionized translucent stepped contour plate
                        drawPath(leftMid, color = palette.mid.copy(alpha = 0.34f * rareFlicker))
                        drawPath(rightMid, color = palette.mid.copy(alpha = 0.34f * rareFlicker))
                        drawPath(leftMid, color = palette.bright.copy(alpha = 0.76f * rareFlicker), style = Stroke(1.1.dp.toPx()))
                        drawPath(rightMid, color = palette.bright.copy(alpha = 0.76f * rareFlicker), style = Stroke(1.1.dp.toPx()))

                        // Plane 3: Outer razor-thin white-cyan catch-light + hugging vertical micro-slivers
                        drawPath(leftOuter, color = palette.core.copy(alpha = 0.94f * rareFlicker), style = Stroke(1.0.dp.toPx()))
                        drawPath(rightOuter, color = palette.core.copy(alpha = 0.94f * rareFlicker), style = Stroke(1.0.dp.toPx()))

                        // Tight vertical glowing micro-slivers hugging step-outs (24122.png)
                        listOf(0.22f, 0.36f, 0.70f).forEachIndexed { idx, frac ->
                            val sy = h * frac
                            val sliverH = (7.dp.toPx() + (idx % 2) * 5.dp.toPx())
                            drawLine(palette.bright.copy(alpha = 0.85f * rareFlicker), Offset(-2.6.dp.toPx(), sy - sliverH), Offset(-2.6.dp.toPx(), sy + sliverH), 1.3.dp.toPx())
                            drawLine(palette.core.copy(alpha = 0.90f * rareFlicker), Offset(w + 2.6.dp.toPx(), sy - sliverH * 0.8f), Offset(w + 2.6.dp.toPx(), sy + sliverH * 0.8f), 1.1.dp.toPx())
                        }

                        // Continuous subtle vertical energy pulses along contour channels
                        val pulseYLeft = (flowPhase * h).coerceIn(railH, h - railH)
                        val pulseYRight = (((1f - flowPhase) % 1f) * h).coerceIn(railH, h - railH)
                        drawLine(
                            color = palette.bright.copy(alpha = 0.92f),
                            start = Offset(-0.5.dp.toPx(), (pulseYLeft - 16.dp.toPx()).coerceAtLeast(railH)),
                            end = Offset(-0.5.dp.toPx(), (pulseYLeft + 16.dp.toPx()).coerceAtMost(h - railH)),
                            strokeWidth = 2.0.dp.toPx()
                        )
                        drawLine(
                            color = palette.core.copy(alpha = 0.96f),
                            start = Offset(w + 0.5.dp.toPx(), (pulseYRight - 16.dp.toPx()).coerceAtLeast(railH)),
                            end = Offset(w + 0.5.dp.toPx(), (pulseYRight + 16.dp.toPx()).coerceAtMost(h - railH)),
                            strokeWidth = 2.0.dp.toPx()
                        )

                        // ── LAYER 4: Cantilevered Crystalline Horizontal Plasma Rails ──
                        // Secondary recessed inner rail ledge (visible in 24319.jpg / 24818.jpg)
                        drawLine(
                            color = palette.bright.copy(alpha = 0.55f * rareFlicker),
                            start = Offset(3.dp.toPx(), railH * 0.82f),
                            end = Offset(w - 3.dp.toPx(), railH * 0.82f),
                            strokeWidth = 0.8.dp.toPx()
                        )
                        drawLine(
                            color = palette.bright.copy(alpha = 0.55f * rareFlicker),
                            start = Offset(3.dp.toPx(), h - railH * 0.82f),
                            end = Offset(w - 3.dp.toPx(), h - railH * 0.82f),
                            strokeWidth = 0.8.dp.toPx()
                        )

                        drawPlasmaRail(
                            path = topRailPath,
                            left = -cantilever,
                            right = w + cantilever,
                            centerY = 0f,
                            coreOffsetY = railH * 0.34f,
                            railH = railH,
                            palette = palette,
                            flowPhase = flowPhase,
                            direction = 1f,
                            glowScale = glowScale * rareFlicker
                        )
                        drawPlasmaRail(
                            path = bottomRailPath,
                            left = -cantilever,
                            right = w + cantilever,
                            centerY = h,
                            coreOffsetY = -railH * 0.34f,
                            railH = railH,
                            palette = palette,
                            flowPhase = flowPhase,
                            direction = -1f,
                            glowScale = glowScale * rareFlicker
                        )

                        // ── LAYER 5: Floating Sharp 90° Inner Glass Plate (Distressed 0.9dp) ──
                        drawDistressedInnerPlate(
                            rect = innerRect,
                            color = palette.core.copy(alpha = 0.74f),
                            notches = notchSplits
                        )
                    }
                }
        )

        // ── LAYER 6: Structured Header + Stationary Text-Block Content ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = sideInset + 11.dp, vertical = vertInset + 10.dp)
        ) {
            if (showHeader) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left [ (◯!) ] square box with glowing circular ring (24818 / 24242 / 24120)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .border(0.85.dp, palette.core.copy(alpha = 0.78f), RectangleShape)
                            .background(palette.deep.copy(alpha = 0.34f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (headerGlyph == "!") {
                            Canvas(modifier = Modifier.size(23.dp)) {
                                drawCircle(
                                    color = palette.bright.copy(alpha = 0.38f * config.textGlow),
                                    radius = size.minDimension * 0.50f,
                                    style = Stroke(width = 3.2.dp.toPx())
                                )
                                drawCircle(
                                    color = palette.core,
                                    radius = size.minDimension * 0.45f,
                                    style = Stroke(width = 1.4.dp.toPx())
                                )
                            }
                        }
                        Text(
                            text = headerGlyph,
                            style = glowTextStyle(
                                palette = palette,
                                glowStrength = config.textGlow,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.em
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    // Wide centered [ TITLE ] rectangle (matching NOTIFICATION / QUEST INFO)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .border(0.85.dp, palette.core.copy(alpha = 0.78f), RectangleShape)
                            .background(palette.deep.copy(alpha = 0.24f))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title.uppercase(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            style = glowTextStyle(
                                palette = palette,
                                glowStrength = config.textGlow,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.16.em
                            )
                        )
                    }
                    if (onClose != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        // Theme-matched [ ✕ ] close button: 34dp visible box, 44dp touch target
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    haptic()
                                    onClose()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .border(0.9.dp, palette.bright.copy(alpha = 0.90f), RectangleShape)
                                    .background(palette.deep.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✕",
                                    style = glowTextStyle(
                                        palette = palette,
                                        glowStrength = config.textGlow,
                                        fontSize = 13.sp,
                                        letterSpacing = 0.em
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            content()
        }
    }
}

private fun DrawScope.drawEllipticalBloom(
    center: Offset,
    rx: Float,
    ry: Float,
    color: Color,
    peakAlpha: Float
) {
    if (rx <= 1f || ry <= 1f) return
    val scaleY = ry / rx
    val clamped = peakAlpha.coerceIn(0f, 0.72f)
    drawContext.canvas.save()
    drawContext.canvas.translate(center.x, center.y)
    drawContext.canvas.scale(1f, scaleY)
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to color.copy(alpha = clamped),
                0.35f to color.copy(alpha = clamped * 0.42f),
                0.70f to color.copy(alpha = clamped * 0.12f),
                1.0f to Color.Transparent
            ),
            center = Offset.Zero,
            radius = rx
        ),
        radius = rx,
        center = Offset.Zero
    )
    drawContext.canvas.restore()
}

private fun buildBeveledRailPath(
    left: Float,
    right: Float,
    top: Float,
    bottom: Float,
    bevel: Float,
    pointDown: Boolean
): Path {
    return Path().apply {
        if (pointDown) {
            moveTo(left, top)
            lineTo(right, top)
            lineTo(right - bevel, bottom)
            lineTo(left + bevel, bottom)
        } else {
            moveTo(left + bevel, top)
            lineTo(right - bevel, top)
            lineTo(right, bottom)
            lineTo(left, bottom)
        }
        close()
    }
}

private fun buildLeftRailPlane(h: Float, railH: Float, outerOffset: Float, stepOut: Float): Path {
    return Path().apply {
        moveTo(0f, railH)
        lineTo(outerOffset, railH)
        lineTo(outerOffset, h * 0.16f)
        lineTo(outerOffset - 3f, h * 0.20f)
        lineTo(outerOffset - 3f, h * 0.36f)
        lineTo(outerOffset + 1.5f, h * 0.40f)
        lineTo(outerOffset + 1.5f, h * 0.66f)
        lineTo(outerOffset - 3.5f, h * 0.70f)
        lineTo(outerOffset - 3.5f, h * 0.82f)
        lineTo(outerOffset, h * 0.86f)
        lineTo(outerOffset, h - railH)
        lineTo(0f, h - railH)
        lineTo(0f, h * 0.84f)
        lineTo(stepOut, h * 0.80f)
        lineTo(stepOut, h * 0.68f)
        lineTo(0f, h * 0.64f)
        lineTo(0f, h * 0.34f)
        lineTo(stepOut, h * 0.30f)
        lineTo(stepOut, h * 0.18f)
        lineTo(0f, h * 0.14f)
        close()
    }
}

private fun buildLeftCatchLight(h: Float, railH: Float): Path {
    return Path().apply {
        moveTo(0.5f, railH)
        lineTo(0.5f, h * 0.14f)
        lineTo(-2.5f, h * 0.18f)
        lineTo(-2.5f, h * 0.32f)
        lineTo(1.5f, h * 0.36f)
        lineTo(1.5f, h * 0.64f)
        lineTo(-2.5f, h * 0.68f)
        lineTo(-2.5f, h * 0.80f)
        lineTo(0.5f, h * 0.84f)
        lineTo(0.5f, h - railH)
    }
}

private fun buildRightRailPlane(w: Float, h: Float, railH: Float, outerOffset: Float, stepOut: Float): Path {
    return Path().apply {
        moveTo(w, railH)
        lineTo(w - outerOffset, railH)
        lineTo(w - outerOffset, h * 0.24f)
        lineTo(w - outerOffset + 3f, h * 0.28f)
        lineTo(w - outerOffset + 3f, h * 0.44f)
        lineTo(w - outerOffset - 1.5f, h * 0.48f)
        lineTo(w - outerOffset - 1.5f, h * 0.68f)
        lineTo(w - outerOffset + 3.5f, h * 0.72f)
        lineTo(w - outerOffset + 3.5f, h * 0.84f)
        lineTo(w - outerOffset, h * 0.88f)
        lineTo(w - outerOffset, h - railH)
        lineTo(w, h - railH)
        lineTo(w, h * 0.86f)
        lineTo(w - stepOut, h * 0.82f)
        lineTo(w - stepOut, h * 0.70f)
        lineTo(w, h * 0.66f)
        lineTo(w, h * 0.42f)
        lineTo(w - stepOut, h * 0.38f)
        lineTo(w - stepOut, h * 0.26f)
        lineTo(w, h * 0.22f)
        close()
    }
}

private fun buildRightCatchLight(w: Float, h: Float, railH: Float): Path {
    return Path().apply {
        moveTo(w - 0.5f, railH)
        lineTo(w - 0.5f, h * 0.22f)
        lineTo(w + 2.5f, h * 0.26f)
        lineTo(w + 2.5f, h * 0.40f)
        lineTo(w - 1.5f, h * 0.44f)
        lineTo(w - 1.5f, h * 0.66f)
        lineTo(w + 2.5f, h * 0.70f)
        lineTo(w + 2.5f, h * 0.82f)
        lineTo(w - 0.5f, h * 0.86f)
        lineTo(w - 0.5f, h - railH)
    }
}

private fun buildCornerEnergyPockets(w: Float, h: Float, seed: Int): List<Triple<Offset, Float, Float>> {
    val rng = Random(seed + 41)
    return listOf(
        Triple(Offset(14f, h * 0.24f), 26f + rng.nextFloat() * 10f, 0.22f),
        Triple(Offset(12f, h * 0.74f), 24f + rng.nextFloat() * 12f, 0.19f),
        Triple(Offset(w - 14f, h * 0.30f), 26f + rng.nextFloat() * 10f, 0.20f),
        Triple(Offset(w - 12f, h * 0.78f), 24f + rng.nextFloat() * 12f, 0.18f),
        Triple(Offset(20f, 12f), 32f, 0.25f),
        Triple(Offset(w - 20f, 12f), 32f, 0.25f),
        Triple(Offset(20f, h - 12f), 32f, 0.24f),
        Triple(Offset(w - 20f, h - 12f), 32f, 0.24f)
    )
}

private fun buildMarginFractureWisps(w: Float, h: Float, seed: Int): List<Pair<Path, Float>> {
    val rng = Random(seed)
    val list = mutableListOf<Pair<Path, Float>>()
    val anchors = listOf(
        Triple(4f, 6f, Pair(1f, 1f)),
        Triple(w - 4f, 6f, Pair(-1f, 1f)),
        Triple(4f, h - 6f, Pair(1f, -1f)),
        Triple(w - 4f, h - 6f, Pair(-1f, -1f)),
        Triple(8f, h * 0.48f, Pair(1f, 0.4f)),
        Triple(w - 8f, h * 0.52f, Pair(-1f, -0.4f))
    )
    anchors.forEach { (cx, cy, dir) ->
        repeat(2) {
            val sx = cx + dir.first * (2f + rng.nextFloat() * 10f)
            val sy = cy + dir.second * (2f + rng.nextFloat() * 8f)
            val mx = sx + dir.first * (12f + rng.nextFloat() * 18f)
            val my = sy + dir.second * (8f + rng.nextFloat() * 14f)
            val ex = mx + dir.first * (10f + rng.nextFloat() * 16f)
            val ey = my + dir.second * (2f + rng.nextFloat() * 12f)
            val p = Path().apply {
                moveTo(sx, sy)
                lineTo(mx, my)
                lineTo(ex, ey)
                if (rng.nextBoolean()) {
                    moveTo(mx, my)
                    lineTo(mx + dir.first * 9f, my - dir.second * 6f)
                }
            }
            list.add(p to (0.18f + rng.nextFloat() * 0.22f))
        }
    }
    return list
}

private fun DrawScope.drawPlasmaRail(
    path: Path,
    left: Float,
    right: Float,
    centerY: Float,
    coreOffsetY: Float,
    railH: Float,
    palette: SystemWindowPalette,
    flowPhase: Float,
    direction: Float,
    glowScale: Float
) {
    val totalW = (right - left).coerceAtLeast(1f)
    // Solid deep plasma glass body
    drawPath(path = path, color = palette.deep.copy(alpha = 0.94f))
    // Clipped internal 8 skewed angular crystal refraction facets (24242.jpg / 24318.jpg)
    clipPath(path) {
        val facetCount = 8
        val spacing = totalW / facetCount
        val shift = ((flowPhase * totalW * direction) % totalW + totalW) % totalW
        for (i in -1..facetCount + 1) {
            val baseX = left + ((i * spacing + shift) % (totalW + spacing)) - spacing * 0.5f
            val facetW = spacing * (0.34f + (i and 1) * 0.14f)
            val skew = if (direction > 0f) 11f else -11f
            val facet = Path().apply {
                moveTo(baseX, centerY - railH)
                lineTo(baseX + facetW, centerY - railH)
                lineTo(baseX + facetW + skew, centerY + railH)
                lineTo(baseX + skew, centerY + railH)
                close()
            }
            drawPath(facet, color = palette.mid.copy(alpha = 0.62f))
            drawLine(
                color = palette.bright.copy(alpha = 0.80f),
                start = Offset(baseX + facetW, centerY - railH),
                end = Offset(baseX + facetW + skew, centerY + railH),
                strokeWidth = 1.0.dp.toPx()
            )
        }
    }
    // Outer crystalline edge stroke
    drawPath(path = path, color = palette.bright.copy(alpha = 0.94f), style = Stroke(width = 1.0.dp.toPx()))
    // Razor-thin incandescent white-cyan inner core line
    drawLine(
        color = palette.core.copy(alpha = 0.97f),
        start = Offset(left + 5.dp.toPx(), centerY + coreOffsetY),
        end = Offset(right - 5.dp.toPx(), centerY + coreOffsetY),
        strokeWidth = 1.4.dp.toPx()
    )
    // 4 soft feathered radial pinpoint flares casting inward light bleed
    val flarePositions = listOf(0.14f, 0.37f, 0.63f, 0.86f)
    flarePositions.forEachIndexed { idx, frac ->
        val fx = left + totalW * frac
        val twinkle = (0.68f + 0.32f * sin(flowPhase * 6.283f + idx * 1.7f)) * glowScale.coerceAtMost(1.3f)
        val r = (10.dp.toPx() + (idx % 2) * 3.5.dp.toPx())
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to palette.core.copy(alpha = 0.92f * twinkle),
                    0.28f to palette.bright.copy(alpha = 0.48f * twinkle),
                    1.0f to Color.Transparent
                ),
                center = Offset(fx, centerY + coreOffsetY),
                radius = r
            ),
            radius = r,
            center = Offset(fx, centerY + coreOffsetY)
        )
    }
}

private fun DrawScope.drawDistressedInnerPlate(
    rect: Rect,
    color: Color,
    notches: List<Pair<Int, Float>>
) {
    val sw = 0.9.dp.toPx()
    val gap = 3.dp.toPx()
    fun drawBrokenLine(start: Offset, end: Offset, side: Int) {
        val cuts = notches.filter { it.first == side }.map { it.second }.sorted()
        var cursor = 0f
        for (c in cuts) {
            val t0 = (c - 0.014f).coerceIn(cursor, 1f)
            val t1 = (c + 0.014f).coerceIn(t0, 1f)
            if (t0 > cursor) {
                drawLine(
                    color = color,
                    start = Offset(start.x + (end.x - start.x) * cursor, start.y + (end.y - start.y) * cursor),
                    end = Offset(start.x + (end.x - start.x) * t0, start.y + (end.y - start.y) * t0),
                    strokeWidth = sw
                )
            }
            val mx = start.x + (end.x - start.x) * ((t0 + t1) * 0.5f)
            val my = start.y + (end.y - start.y) * ((t0 + t1) * 0.5f)
            if (side <= 1) {
                drawLine(color.copy(alpha = 0.50f), Offset(mx, my - gap * 0.45f), Offset(mx, my + gap * 0.45f), sw * 0.85f)
            }
            cursor = t1
        }
        if (cursor < 1f) {
            drawLine(
                color = color,
                start = Offset(start.x + (end.x - start.x) * cursor, start.y + (end.y - start.y) * cursor),
                end = end,
                strokeWidth = sw
            )
        }
    }
    drawBrokenLine(rect.topLeft, rect.topRight, 0)
    drawBrokenLine(rect.bottomLeft, rect.bottomRight, 1)
    drawBrokenLine(rect.topLeft, rect.bottomLeft, 2)
    drawBrokenLine(rect.topRight, rect.bottomRight, 3)
}
