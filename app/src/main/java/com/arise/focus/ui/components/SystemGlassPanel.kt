package com.arise.focus.ui.components

import android.graphics.BlurMaskFilter
import android.graphics.Paint as AndroidPaint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arise.focus.ui.theme.SystemColors
import com.arise.focus.ui.theme.SystemPalette
import kotlinx.coroutines.delay
import kotlin.math.PI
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
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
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
        maxLines = maxLines,
        overflow = overflow,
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
    animationSpeed: Float = 1.0f,
    enableSpringTilt: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val animDeep by animateColorAsState(palette.deep, spring(stiffness = Spring.StiffnessLow), label = "palDeep")
    val animCore by animateColorAsState(palette.core, spring(stiffness = Spring.StiffnessLow), label = "palCore")
    val animHighlight by animateColorAsState(palette.highlight, spring(stiffness = Spring.StiffnessLow), label = "palHi")
    val animFilament by animateColorAsState(palette.filament, spring(stiffness = Spring.StiffnessLow), label = "palFil")
    val animGlassTop by animateColorAsState(palette.glassTop, spring(stiffness = Spring.StiffnessLow), label = "palGT")
    val animGlassMid by animateColorAsState(palette.glassMid, spring(stiffness = Spring.StiffnessLow), label = "palGM")
    val animGlassBot by animateColorAsState(palette.glassBottom, spring(stiffness = Spring.StiffnessLow), label = "palGB")

    // Monotonic continuous clock -> 100% SEAMLESS ZERO-JUMP ANIMATION LOOPS + live speed slider
    var timeSec by remember { mutableFloatStateOf(0f) }
    val currentSpeed by remember(animationSpeed) { mutableFloatStateOf(animationSpeed.coerceIn(0.4f, 2.5f)) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    timeSec += dt * currentSpeed
                }
                lastNanos = now
            }
        }
    }

    var leftGlitch by remember { mutableStateOf(SideGlitchState()) }
    var rightGlitch by remember { mutableStateOf(SideGlitchState()) }

    LaunchedEffect(currentSpeed) {
        while (true) {
            val scale = (1f / currentSpeed).coerceIn(0.4f, 2.5f)
            delay((Random.nextLong(220L, 1700L) * scale).toLong())
            repeat(Random.nextInt(1, 4)) {
                leftGlitch = randomGlitchBurst()
                delay((Random.nextLong(35L, 105L) * scale).toLong())
            }
            leftGlitch = SideGlitchState()
        }
    }

    LaunchedEffect(currentSpeed) {
        delay(Random.nextLong(100L, 700L))
        while (true) {
            val scale = (1f / currentSpeed).coerceIn(0.4f, 2.5f)
            delay((Random.nextLong(260L, 1850L) * scale).toLong())
            repeat(Random.nextInt(1, 4)) {
                rightGlitch = randomGlitchBurst()
                delay((Random.nextLong(35L, 100L) * scale).toLong())
            }
            rightGlitch = SideGlitchState()
        }
    }

    var targetTiltX by remember { mutableFloatStateOf(0f) }
    var targetTiltY by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val tiltX by animateFloatAsState(
        targetValue = targetTiltX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "panelTiltX"
    )
    val tiltY by animateFloatAsState(
        targetValue = targetTiltY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "panelTiltY"
    )
    val dragScale by animateFloatAsState(
        targetValue = if (isDragging) 1.02f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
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
                    maskFilter = BlurMaskFilter(38f, BlurMaskFilter.Blur.NORMAL)
                }
                val glowPaintMid = AndroidPaint().apply {
                    isAntiAlias = true
                    style = AndroidPaint.Style.FILL
                    maskFilter = BlurMaskFilter(14f, BlurMaskFilter.Blur.NORMAL)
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
                    val t = timeSec
                    val pulse = 0.82f + 0.18f * sin(t * 2.1f)
                    val abyssalCore = Color(
                        red = animDeep.red * 0.16f,
                        green = animDeep.green * 0.16f,
                        blue = animDeep.blue * 0.18f,
                        alpha = 0.96f
                    )

                    // 1. Dark holographic glass core
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(animGlassTop, animGlassMid, animGlassBot)
                        )
                    )

                    // 2. Smooth continuous drifting caustics inside glass (zero jump/loop seam)
                    val causticPoolA = Offset(
                        x = w * (0.35f + 0.22f * sin(t * 0.65f)),
                        y = h * (0.30f + 0.14f * cos(t * 0.48f))
                    )
                    val causticPoolB = Offset(
                        x = w * (0.68f + 0.2f * cos(t * 0.58f)),
                        y = h * (0.72f + 0.14f * sin(t * 0.52f))
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                animCore.copy(alpha = 0.20f * pulse),
                                animDeep.copy(alpha = 0.06f),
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
                                animHighlight.copy(alpha = 0.14f * pulse),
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
                        val phase = t * 1.15f + band * 2.094f
                        var x = 0f
                        while (x <= w) {
                            val norm = x / w
                            val yOff = sin(norm * 2f * PI.toFloat() * 1.5f + phase) * 12f +
                                cos(norm * 2f * PI.toFloat() * 2.5f - phase * 1.2f) * 5f
                            if (x == 0f) path.moveTo(x, yBase + yOff) else path.lineTo(x, yBase + yOff)
                            x += 18f
                        }
                        drawPath(
                            path = path,
                            color = animHighlight.copy(alpha = 0.08f * pulse),
                            style = Stroke(width = 1.5.dp.toPx()),
                            blendMode = BlendMode.Plus
                        )
                    }

                    // 3. DEEP ANIME PLASMA PROJECTOR RAILS (Dark abyssal core + bright glowing veins)
                    fun drawAnimePlasmaRail(yTop: Float, isTop: Boolean, phaseOffset: Float) {
                        val yMid = yTop + railH * 0.5f

                        drawIntoCanvas { canvas ->
                            val nc = canvas.nativeCanvas
                            glowPaintOuter.color = animCore.copy(alpha = 0.56f * pulse).toArgb()
                            nc.drawRoundRect(
                                -overhang + 4f,
                                yTop - 6f,
                                w + overhang - 4f,
                                yTop + railH + 6f,
                                12f,
                                12f,
                                glowPaintOuter
                            )
                            glowPaintMid.color = animDeep.copy(alpha = 0.85f).toArgb()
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

                        // Dark obsidian-colored glass core for dramatic anime depth
                        drawPath(
                            path = barPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    animDeep.copy(alpha = 0.92f),
                                    abyssalCore,
                                    abyssalCore,
                                    animDeep.copy(alpha = 0.92f)
                                ),
                                startY = yTop,
                                endY = yTop + railH
                            )
                        )

                        clipPath(barPath) {
                            // Continuous integer-periodic swaying plasma cells (ZERO jump on wrap!)
                            for (i in 0..5) {
                                val freq = 0.45f + i * 0.08f
                                val cxNorm = 0.5f + 0.46f * sin(t * freq + i * 1.05f + phaseOffset)
                                val cx = cxNorm * (w + overhang * 2) - overhang
                                val cy = yMid + cos(t * (1.2f + i * 0.2f) + i) * (railH * 0.24f)
                                val cellRadius = railH * (1.25f + 0.4f * sin(t * 1.6f + i * 1.3f))

                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            animFilament.copy(alpha = 0.88f * pulse),
                                            animHighlight.copy(alpha = 0.52f),
                                            animCore.copy(alpha = 0.18f),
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

                            // Crisp undulating plasma filament vein
                            val veinPath = Path()
                            var vx = -overhang
                            while (vx <= w + overhang) {
                                val norm = (vx + overhang) / (w + overhang * 2)
                                val wave = sin(norm * 2f * PI.toFloat() * 3f + t * 2.4f + phaseOffset) * (railH * 0.22f) +
                                    cos(norm * 2f * PI.toFloat() * 5f - t * 3.1f) * (railH * 0.09f)
                                if (vx == -overhang) veinPath.moveTo(vx, yMid + wave)
                                else veinPath.lineTo(vx, yMid + wave)
                                vx += 10f
                            }
                            drawPath(
                                path = veinPath,
                                color = animFilament.copy(alpha = 0.9f),
                                style = Stroke(width = 1.4.dp.toPx()),
                                blendMode = BlendMode.Plus
                            )

                            // Razor specular rim highlight
                            drawLine(
                                color = animHighlight.copy(alpha = 0.55f),
                                start = Offset(-overhang, yTop + 1.5.dp.toPx()),
                                end = Offset(w + overhang, yTop + 1.5.dp.toPx()),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Sharp outer projector rim
                        drawPath(
                            path = barPath,
                            color = animHighlight.copy(alpha = 0.95f),
                            style = Stroke(width = 1.3.dp.toPx())
                        )

                        // Corner projector clamp flares
                        val clampY = if (isTop) yTop + railH else yTop
                        for (cx in listOf(0f, w)) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(animFilament, animHighlight.copy(alpha = 0.6f), Color.Transparent),
                                    center = Offset(cx, clampY),
                                    radius = 13.dp.toPx()
                                ),
                                center = Offset(cx, clampY),
                                radius = 13.dp.toPx(),
                                blendMode = BlendMode.Plus
                            )
                        }
                    }

                    drawAnimePlasmaRail(yTop = 0f, isTop = true, phaseOffset = 0f)
                    drawAnimePlasmaRail(yTop = h - railH, isTop = false, phaseOffset = 2.6f)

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
                .size(32.dp)
                .border(1.2.dp, palette.filament.copy(alpha = 0.85f), CircleShape)
                .background(palette.core.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            GlowingText(
                text = "!",
                color = palette.filament,
                glowColor = palette.core,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                blurRadius = 14f,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .border(1.dp, palette.filament.copy(alpha = 0.85f))
                .background(palette.core.copy(alpha = 0.16f))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            GlowingText(
                text = title,
                color = palette.filament,
                glowColor = palette.core,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
                blurRadius = 16f,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    Spacer(modifier = Modifier.height(14.dp))
}
