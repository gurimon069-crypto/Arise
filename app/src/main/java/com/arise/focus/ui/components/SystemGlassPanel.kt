package com.arise.focus.ui.components

import android.graphics.BlurMaskFilter
import android.graphics.Paint as AndroidPaint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arise.focus.ui.theme.SystemColors
import com.arise.focus.ui.theme.SystemPalette
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Immutable
private data class GlitchShard(
    val yFraction: Float,
    val heightDp: Float,
    val widthDp: Float,
    val xOffsetDp: Float,
    val isWhiteFlash: Boolean,
    val alpha: Float
)

@Immutable
private data class SideGlitchState(
    val notchShiftDp: Float = 0f,
    val bendUpperFraction: Float = 0.25f,
    val bendMidFraction: Float = 0.52f,
    val bendLowerFraction: Float = 0.72f,
    val shards: List<GlitchShard> = emptyList()
)

private fun randomGlitchBurst(): SideGlitchState {
    val shardCount = Random.nextInt(1, 5)
    val shards = List(shardCount) {
        GlitchShard(
            yFraction = Random.nextFloat() * 0.72f + 0.12f,
            heightDp = Random.nextFloat() * 26f + 6f,
            widthDp = Random.nextFloat() * 4.5f + 2f,
            xOffsetDp = (Random.nextFloat() - 0.5f) * 14f,
            isWhiteFlash = Random.nextFloat() > 0.62f,
            alpha = Random.nextFloat() * 0.55f + 0.42f
        )
    }
    return SideGlitchState(
        notchShiftDp = (Random.nextFloat() - 0.5f) * 10f,
        bendUpperFraction = Random.nextFloat() * 0.12f + 0.18f,
        bendMidFraction = Random.nextFloat() * 0.14f + 0.44f,
        bendLowerFraction = Random.nextFloat() * 0.12f + 0.68f,
        shards = shards
    )
}

@Composable
fun GlowingText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = SystemColors.TextPrimary,
    glowColor: Color = SystemColors.CoreCyan,
    fontSize: TextUnit = 16.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    fontFamily: FontFamily = FontFamily.SansSerif,
    fontStyle: FontStyle = FontStyle.Normal,
    letterSpacing: TextUnit = 0.5.sp,
    blurRadius: Float = 18f,
    textAlign: TextAlign = TextAlign.Unspecified,
    textDecoration: TextDecoration = TextDecoration.None
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        fontStyle = fontStyle,
        letterSpacing = letterSpacing,
        textAlign = textAlign,
        textDecoration = textDecoration,
        style = TextStyle(
            shadow = Shadow(
                color = glowColor.copy(alpha = 0.92f),
                offset = Offset.Zero,
                blurRadius = blurRadius
            )
        )
    )
}

@Composable
fun SystemGlassPanel(
    modifier: Modifier = Modifier,
    palette: SystemPalette,
    enableSpringTilt: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val animDeep by animateColorAsState(palette.deep, spring(stiffness = Spring.StiffnessLow), label = "palDeep")
    val animCore by animateColorAsState(palette.core, spring(stiffness = Spring.StiffnessLow), label = "palCore")
    val animHighlight by animateColorAsState(palette.highlight, spring(stiffness = Spring.StiffnessLow), label = "palHi")
    val animFilament by animateColorAsState(palette.filament, spring(stiffness = Spring.StiffnessLow), label = "palFil")
    val animGlassTop by animateColorAsState(palette.glassTop, spring(stiffness = Spring.StiffnessLow), label = "palGT")
    val animGlassMid by animateColorAsState(palette.glassMid, spring(stiffness = Spring.StiffnessLow), label = "palGM")
    val animGlassBot by animateColorAsState(palette.glassBottom, spring(stiffness = Spring.StiffnessLow), label = "palGB")

    val infinite = rememberInfiniteTransition(label = "animePlasmaEngine")
    val causticTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "causticTime"
    )
    val railFlow by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "railFlow"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.8f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "railPulse"
    )

    var leftGlitch by remember { mutableStateOf(SideGlitchState()) }
    var rightGlitch by remember { mutableStateOf(SideGlitchState()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(180L, 1650L))
            repeat(Random.nextInt(1, 4)) {
                leftGlitch = randomGlitchBurst()
                delay(Random.nextLong(35L, 110L))
            }
            leftGlitch = SideGlitchState()
        }
    }

    LaunchedEffect(Unit) {
        delay(Random.nextLong(90L, 700L))
        while (true) {
            delay(Random.nextLong(220L, 1800L))
            repeat(Random.nextInt(1, 4)) {
                rightGlitch = randomGlitchBurst()
                delay(Random.nextLong(30L, 105L))
            }
            rightGlitch = SideGlitchState()
        }
    }

    var targetTiltX by remember { mutableFloatStateOf(0f) }
    var targetTiltY by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val tiltX by animateFloatAsState(
        targetValue = targetTiltX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "panelTiltX"
    )
    val tiltY by animateFloatAsState(
        targetValue = targetTiltY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "panelTiltY"
    )
    val dragScale by animateFloatAsState(
        targetValue = if (isDragging) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "panelDragScale"
    )

    Box(
        modifier = modifier
            .padding(vertical = 22.dp, horizontal = 12.dp)
            .graphicsLayer {
                rotationX = tiltX
                rotationY = tiltY
                scaleX = dragScale
                scaleY = dragScale
                cameraDistance = 14f * density
            }
            .pointerInput(enableSpringTilt) {
                if (!enableSpringTilt) return@pointerInput
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        isDragging = false
                        targetTiltX = 0f
                        targetTiltY = 0f
                    },
                    onDragCancel = {
                        isDragging = false
                        targetTiltX = 0f
                        targetTiltY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        targetTiltY = (targetTiltY + dragAmount.x * 0.045f).coerceIn(-10f, 10f)
                        targetTiltX = (targetTiltX - dragAmount.y * 0.045f).coerceIn(-10f, 10f)
                    }
                )
            }
            .drawWithCache {
                val railH = 14.dp.toPx()
                val overhang = 12.dp.toPx()
                val bevel = 7.dp.toPx()
                val glowPaintOuter = AndroidPaint().apply {
                    isAntiAlias = true
                    style = AndroidPaint.Style.FILL
                    maskFilter = BlurMaskFilter(40f, BlurMaskFilter.Blur.NORMAL)
                }
                val glowPaintMid = AndroidPaint().apply {
                    isAntiAlias = true
                    style = AndroidPaint.Style.FILL
                    maskFilter = BlurMaskFilter(16f, BlurMaskFilter.Blur.NORMAL)
                }
                val railStrokeGlow = AndroidPaint().apply {
                    isAntiAlias = true
                    style = AndroidPaint.Style.STROKE
                    strokeWidth = 3.5f
                    maskFilter = BlurMaskFilter(10f, BlurMaskFilter.Blur.NORMAL)
                }

                onDrawBehind {
                    val w = size.width
                    val h = size.height

                    // 1. Dark holographic glass core
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(animGlassTop, animGlassMid, animGlassBot)
                        )
                    )

                    // 2. Interior drifting energy caustics
                    val causticPoolA = Offset(
                        x = w * (0.3f + 0.18f * sin(causticTime)),
                        y = h * (0.28f + 0.12f * cos(causticTime * 0.8f))
                    )
                    val causticPoolB = Offset(
                        x = w * (0.72f + 0.16f * cos(causticTime * 1.1f)),
                        y = h * (0.7f + 0.14f * sin(causticTime * 0.9f))
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                animCore.copy(alpha = 0.22f * pulse),
                                animDeep.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            center = causticPoolA,
                            radius = w * 0.65f
                        ),
                        center = causticPoolA,
                        radius = w * 0.65f,
                        blendMode = BlendMode.Plus
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                animHighlight.copy(alpha = 0.16f * pulse),
                                Color.Transparent
                            ),
                            center = causticPoolB,
                            radius = w * 0.55f
                        ),
                        center = causticPoolB,
                        radius = w * 0.55f,
                        blendMode = BlendMode.Plus
                    )

                    for (band in 0..2) {
                        val path = Path()
                        val yBase = h * (0.24f + band * 0.27f)
                        val phase = causticTime + band * 2.1f
                        var x = 0f
                        while (x <= w) {
                            val norm = x / w
                            val yOff = sin(norm * 8f + phase) * 14f + cos(norm * 13f - phase * 1.3f) * 6f
                            if (x == 0f) path.moveTo(x, yBase + yOff) else path.lineTo(x, yBase + yOff)
                            x += 18f
                        }
                        drawPath(
                            path = path,
                            color = animHighlight.copy(alpha = 0.09f * pulse),
                            style = Stroke(width = 1.6.dp.toPx()),
                            blendMode = BlendMode.Plus
                        )
                    }

                    // 3. ANIME-EXACT 3-LAYER PLASMA PROJECTOR RAILS (Top & Bottom)
                    fun drawAnimePlasmaRail(yTop: Float, isTop: Boolean, phaseOffset: Float) {
                        val yMid = yTop + railH * 0.5f

                        // Optical neon bloom fading cleanly into void
                        drawIntoCanvas { canvas ->
                            val nc = canvas.nativeCanvas
                            glowPaintOuter.color = animCore.copy(alpha = 0.64f * pulse).toArgb()
                            nc.drawRoundRect(
                                -overhang + 4f,
                                yTop - 6f,
                                w + overhang - 4f,
                                yTop + railH + 6f,
                                12f,
                                12f,
                                glowPaintOuter
                            )
                            glowPaintMid.color = animHighlight.copy(alpha = 0.56f * pulse).toArgb()
                            nc.drawRoundRect(
                                -overhang,
                                yTop + 1f,
                                w + overhang,
                                yTop + railH - 1f,
                                6f,
                                6f,
                                glowPaintMid
                            )
                        }

                        // Trapezoid beveled projector beam path
                        val barPath = Path().apply {
                            if (isTop) {
                                moveTo(-overhang, yTop)
                                lineTo(w + overhang, yTop)
                                lineTo(w + overhang - bevel, yTop + railH)
                                lineTo(-overhang + bevel, yTop + railH)
                                close()
                            } else {
                                moveTo(-overhang + bevel, yTop)
                                lineTo(w + overhang - bevel, yTop)
                                lineTo(w + overhang, yTop + railH)
                                lineTo(-overhang, yTop + railH)
                                close()
                            }
                        }

                        // Deep sapphire-translucent glass housing
                        drawPath(
                            path = barPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    animDeep.copy(alpha = 0.92f),
                                    animCore.copy(alpha = 0.72f),
                                    animDeep.copy(alpha = 0.92f)
                                ),
                                startY = yTop,
                                endY = yTop + railH
                            )
                        )

                        // Clip internal churning plasma cells + electric filament wave inside beam
                        clipPath(barPath) {
                            // 7 drifting glowing plasma caustic hotspots trapped inside the glass rail
                            for (i in 0..6) {
                                val speed = 0.45f + (i % 3) * 0.25f
                                val cxNorm = ((railFlow * speed + i * 0.16f + phaseOffset) % 1.2f) - 0.1f
                                val cx = cxNorm * (w + overhang * 2) - overhang
                                val cy = yMid + sin(causticTime * (1.8f + i * 0.4f) + i) * (railH * 0.28f)
                                val cellRadius = railH * (1.5f + 0.6f * sin(causticTime * 2f + i))

                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            animFilament.copy(alpha = 0.9f * pulse),
                                            animHighlight.copy(alpha = 0.65f),
                                            animCore.copy(alpha = 0.25f),
                                            Color.Transparent
                                        ),
                                        center = Offset(cx, cy),
                                        radius = cellRadius
                                    ),
                                    center = Offset(cx, cy),
                                    radius = cellRadius,
                                    blendMode = BlendMode.Plus
                                )
                            }

                            // Churning liquid-plasma electric vein running edge to edge
                            val veinPath = Path()
                            var vx = -overhang
                            while (vx <= w + overhang) {
                                val norm = (vx + overhang) / (w + overhang * 2)
                                val wave = sin(norm * 18f + causticTime * 3.5f + phaseOffset * 6f) * (railH * 0.2f) +
                                    cos(norm * 31f - causticTime * 5f) * (railH * 0.12f)
                                if (vx == -overhang) veinPath.moveTo(vx, yMid + wave)
                                else veinPath.lineTo(vx, yMid + wave)
                                vx += 10f
                            }
                            drawPath(
                                path = veinPath,
                                color = animFilament.copy(alpha = 0.88f),
                                style = Stroke(width = 1.6.dp.toPx()),
                                blendMode = BlendMode.Plus
                            )

                            // Top & bottom razor inner specular reflection bars
                            drawLine(
                                color = animFilament.copy(alpha = 0.72f),
                                start = Offset(-overhang, yTop + 1.5.dp.toPx()),
                                end = Offset(w + overhang, yTop + 1.5.dp.toPx()),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Razor beveled outer rim around the projector beam
                        drawPath(
                            path = barPath,
                            color = animHighlight.copy(alpha = 0.95f),
                            style = Stroke(width = 1.3.dp.toPx())
                        )

                        // Corner projector joint flares on left & right clamps
                        val leftClampX = 0f
                        val rightClampX = w
                        val clampY = if (isTop) yTop + railH else yTop
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(animFilament, animHighlight.copy(alpha = 0.7f), Color.Transparent),
                                center = Offset(leftClampX, clampY),
                                radius = 14.dp.toPx()
                            ),
                            center = Offset(leftClampX, clampY),
                            radius = 14.dp.toPx(),
                            blendMode = BlendMode.Plus
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(animFilament, animHighlight.copy(alpha = 0.7f), Color.Transparent),
                                center = Offset(rightClampX, clampY),
                                radius = 14.dp.toPx()
                            ),
                            center = Offset(rightClampX, clampY),
                            radius = 14.dp.toPx(),
                            blendMode = BlendMode.Plus
                        )

                        // Small stepped corner bracket caps
                        val capH = 7.dp.toPx()
                        val capDir = if (isTop) 1f else -1f
                        drawLine(
                            color = animHighlight,
                            start = Offset(0f, clampY),
                            end = Offset(0f, clampY + capDir * capH),
                            strokeWidth = 2.6.dp.toPx()
                        )
                        drawLine(
                            color = animHighlight,
                            start = Offset(w, clampY),
                            end = Offset(w, clampY + capDir * capH),
                            strokeWidth = 2.6.dp.toPx()
                        )
                    }

                    drawAnimePlasmaRail(yTop = 0f, isTop = true, phaseOffset = 0f)
                    drawAnimePlasmaRail(yTop = h - railH, isTop = false, phaseOffset = 0.43f)

                    // 4. Independent Stochastic Glitched Side Rails
                    fun drawSideRail(isLeft: Boolean, glitch: SideGlitchState) {
                        val edgeX = if (isLeft) 0f else w
                        val dir = if (isLeft) 1f else -1f
                        val inset = 6.dp.toPx()
                        val shiftPx = glitch.notchShiftDp.dp.toPx()

                        val upperY = h * glitch.bendUpperFraction
                        val midY = h * glitch.bendMidFraction
                        val lowerY = h * glitch.bendLowerFraction

                        val contour = Path().apply {
                            moveTo(edgeX, railH)
                            lineTo(edgeX + dir * (inset + 5.dp.toPx()), railH + 9.dp.toPx())
                            lineTo(edgeX + dir * (inset + 5.dp.toPx()), upperY)
                            lineTo(edgeX + dir * inset, upperY + 10.dp.toPx())
                            lineTo(edgeX + dir * inset, midY)
                            lineTo(edgeX + dir * (inset + 6.dp.toPx() + shiftPx), midY + 8.dp.toPx())
                            lineTo(edgeX + dir * (inset + 6.dp.toPx() + shiftPx), lowerY)
                            lineTo(edgeX + dir * inset, lowerY + 10.dp.toPx())
                            lineTo(edgeX + dir * inset, h - railH - 10.dp.toPx())
                            lineTo(edgeX, h - railH)
                        }

                        drawIntoCanvas { canvas ->
                            railStrokeGlow.color = animCore.copy(alpha = 0.78f * pulse).toArgb()
                            canvas.nativeCanvas.drawPath(
                                android.graphics.Path().apply {
                                    moveTo(edgeX, railH)
                                    lineTo(edgeX + dir * (inset + 5.dp.toPx()), railH + 9.dp.toPx())
                                    lineTo(edgeX + dir * (inset + 5.dp.toPx()), upperY)
                                    lineTo(edgeX + dir * inset, upperY + 10.dp.toPx())
                                    lineTo(edgeX + dir * inset, midY)
                                    lineTo(edgeX + dir * (inset + 6.dp.toPx() + shiftPx), midY + 8.dp.toPx())
                                    lineTo(edgeX + dir * (inset + 6.dp.toPx() + shiftPx), lowerY)
                                    lineTo(edgeX + dir * inset, lowerY + 10.dp.toPx())
                                    lineTo(edgeX + dir * inset, h - railH - 10.dp.toPx())
                                    lineTo(edgeX, h - railH)
                                },
                                railStrokeGlow
                            )
                        }

                        drawPath(
                            path = contour,
                            color = animHighlight.copy(alpha = 0.96f),
                            style = Stroke(width = 1.6.dp.toPx())
                        )

                        glitch.shards.forEach { shard ->
                            drawRect(
                                color = if (shard.isWhiteFlash) animFilament else animCore,
                                alpha = shard.alpha,
                                topLeft = Offset(
                                    x = edgeX + dir * shard.xOffsetDp.dp.toPx() - shard.widthDp.dp.toPx() * 0.5f,
                                    y = h * shard.yFraction
                                ),
                                size = Size(shard.widthDp.dp.toPx(), shard.heightDp.dp.toPx()),
                                blendMode = BlendMode.Plus
                            )
                        }
                    }

                    drawSideRail(isLeft = true, glitch = leftGlitch)
                    drawSideRail(isLeft = false, glitch = rightGlitch)
                }
            }
            .padding(horizontal = 20.dp, vertical = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(0.85.dp, animFilament.copy(alpha = 0.72f))
                .background(animDeep.copy(alpha = 0.16f))
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SystemHeaderRow(
    title: String,
    palette: SystemPalette
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .border(1.2.dp, palette.filament.copy(alpha = 0.85f), CircleShape)
                .background(palette.core.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            GlowingText(
                text = "!",
                color = palette.filament,
                glowColor = palette.core,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                blurRadius = 14f
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .border(1.dp, palette.filament.copy(alpha = 0.85f))
                .background(palette.core.copy(alpha = 0.16f))
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            GlowingText(
                text = title,
                color = palette.filament,
                glowColor = palette.core,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.8.sp,
                blurRadius = 18f
            )
        }
    }
    Spacer(modifier = Modifier.height(14.dp))
}
