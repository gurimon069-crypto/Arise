package com.arise.focus.ui.components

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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arise.focus.ui.theme.SystemColors
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun SystemGlassPanel(
    modifier: Modifier = Modifier,
    accentColor: Color = SystemColors.ElectricBlue,
    enableSpringTilt: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "systemAccentColor"
    )

    // Infinite 60/120fps plasma & glitch drivers
    val infinite = rememberInfiniteTransition(label = "plasmaEngine")
    val plasmaPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plasmaPhase"
    )
    val pulseGlow by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseGlow"
    )
    val glitchClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glitchClock"
    )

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
        targetValue = if (isDragging) 1.025f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "panelDragScale"
    )

    Box(
        modifier = modifier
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
                val railThickness = 10.dp.toPx()
                val flareOverhang = 10.dp.toPx()
                val bloomPad = 24.dp.toPx()
                val scanStep = 5.dp.toPx()
                val railInset = 5.dp.toPx()

                onDrawBehind {
                    val w = size.width
                    val h = size.height

                    // 1. Deep translucent holographic glass body
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xD90A1A30),
                                Color(0xC9061122),
                                Color(0xDC08172B)
                            )
                        )
                    )

                    // 2. Subtle etched fracture veins & diagonal energy lines
                    val veinPath = Path().apply {
                        moveTo(0f, h * 0.18f)
                        lineTo(w * 0.24f, h * 0.30f)
                        lineTo(w * 0.19f, h * 0.56f)
                        moveTo(w, h * 0.14f)
                        lineTo(w * 0.72f, h * 0.28f)
                        lineTo(w * 0.84f, h * 0.62f)
                        moveTo(w * 0.12f, h * 0.84f)
                        lineTo(w * 0.38f, h * 0.72f)
                        lineTo(w * 0.52f, h * 0.88f)
                    }
                    drawPath(
                        path = veinPath,
                        color = animatedAccent.copy(alpha = 0.14f * pulseGlow),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    var sx = -h
                    while (sx < w) {
                        drawLine(
                            color = animatedAccent.copy(alpha = 0.04f),
                            start = Offset(sx, 0f),
                            end = Offset(sx + h, h),
                            strokeWidth = 1.dp.toPx()
                        )
                        sx += scanStep
                    }

                    // 3. Multi-layer glowing TOP & BOTTOM PLASMA RAILS with animated energy surge
                    val topSurgeX = w * plasmaPhase
                    val bottomSurgeX = w * (1f - plasmaPhase)

                    fun drawPlasmaRail(yTop: Float, surgeCenterX: Float) {
                        // Wide outer bloom
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    animatedAccent.copy(alpha = 0.52f * pulseGlow),
                                    animatedAccent.copy(alpha = 0.72f * pulseGlow),
                                    animatedAccent.copy(alpha = 0.52f * pulseGlow),
                                    Color.Transparent
                                ),
                                startY = yTop - bloomPad,
                                endY = yTop + railThickness + bloomPad
                            ),
                            topLeft = Offset(-flareOverhang, yTop - bloomPad),
                            size = Size(w + flareOverhang * 2, railThickness + bloomPad * 2),
                            blendMode = BlendMode.Plus
                        )

                        // Beveled overhanging projector bar
                        val barPath = Path().apply {
                            moveTo(-flareOverhang, yTop + railThickness * 0.25f)
                            lineTo(-flareOverhang + 6.dp.toPx(), yTop)
                            lineTo(w + flareOverhang - 6.dp.toPx(), yTop)
                            lineTo(w + flareOverhang, yTop + railThickness * 0.25f)
                            lineTo(w + flareOverhang, yTop + railThickness * 0.75f)
                            lineTo(w + flareOverhang - 6.dp.toPx(), yTop + railThickness)
                            lineTo(-flareOverhang + 6.dp.toPx(), yTop + railThickness)
                            lineTo(-flareOverhang, yTop + railThickness * 0.75f)
                            close()
                        }
                        drawPath(
                            path = barPath,
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    animatedAccent.copy(alpha = 0.65f),
                                    animatedAccent,
                                    Color.White.copy(alpha = 0.92f),
                                    animatedAccent,
                                    animatedAccent.copy(alpha = 0.65f)
                                )
                            )
                        )

                        // Hot traveling plasma streak
                        val streakWidth = w * 0.34f
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    animatedAccent,
                                    Color.White,
                                    animatedAccent,
                                    Color.Transparent
                                ),
                                startX = surgeCenterX - streakWidth * 0.5f,
                                endX = surgeCenterX + streakWidth * 0.5f
                            ),
                            topLeft = Offset(-flareOverhang, yTop + railThickness * 0.18f),
                            size = Size(w + flareOverhang * 2, railThickness * 0.64f),
                            blendMode = BlendMode.Plus
                        )

                        // Ultra-crisp inner filament line
                        drawLine(
                            color = Color.White.copy(alpha = 0.9f),
                            start = Offset(-flareOverhang + 4.dp.toPx(), yTop + railThickness * 0.5f),
                            end = Offset(w + flareOverhang - 4.dp.toPx(), yTop + railThickness * 0.5f),
                            strokeWidth = 1.6.dp.toPx(),
                            blendMode = BlendMode.Plus
                        )
                    }

                    drawPlasmaRail(yTop = 0f, surgeCenterX = topSurgeX)
                    drawPlasmaRail(yTop = h - railThickness, surgeCenterX = bottomSurgeX)

                    // 4. Glitched segmented SIDE RAILS (left & right circuit conduits + flicker shards)
                    val glitchWave = sin(glitchClock * 3.1f)
                    val isGlitchSpike = abs(glitchWave) > 0.86f
                    val jitter = if (isGlitchSpike) (glitchWave * 4.5.dp.toPx()) else 0f

                    fun drawGlitchedSideRail(isLeft: Boolean) {
                        val edgeX = if (isLeft) 0f else w
                        val dir = if (isLeft) 1f else -1f

                        // Vertical neon glow spine
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = if (isLeft) {
                                    listOf(animatedAccent.copy(alpha = 0.5f * pulseGlow), Color.Transparent)
                                } else {
                                    listOf(Color.Transparent, animatedAccent.copy(alpha = 0.5f * pulseGlow))
                                },
                                startX = if (isLeft) -10.dp.toPx() else w - 18.dp.toPx(),
                                endX = if (isLeft) 18.dp.toPx() else w + 10.dp.toPx()
                            ),
                            topLeft = Offset(if (isLeft) -10.dp.toPx() else w - 18.dp.toPx(), railThickness),
                            size = Size(28.dp.toPx(), h - railThickness * 2),
                            blendMode = BlendMode.Plus
                        )

                        // Stepped geometric circuit contour
                        val circuit = Path().apply {
                            moveTo(edgeX, railThickness)
                            lineTo(edgeX + dir * (railInset + 7.dp.toPx()), railThickness + 10.dp.toPx())
                            lineTo(edgeX + dir * (railInset + 7.dp.toPx()), h * 0.24f)
                            lineTo(edgeX + dir * (railInset + 2.dp.toPx()), h * 0.27f)
                            lineTo(edgeX + dir * (railInset + 2.dp.toPx()), h * 0.52f)
                            lineTo(edgeX + dir * (railInset + 9.dp.toPx() + jitter * 0.35f), h * 0.55f)
                            lineTo(edgeX + dir * (railInset + 9.dp.toPx() + jitter * 0.35f), h * 0.72f)
                            lineTo(edgeX + dir * (railInset + 3.dp.toPx()), h * 0.76f)
                            lineTo(edgeX + dir * (railInset + 3.dp.toPx()), h - railThickness - 12.dp.toPx())
                            lineTo(edgeX, h - railThickness)
                        }
                        drawPath(
                            path = circuit,
                            color = animatedAccent.copy(alpha = 0.92f),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Secondary parallel glowing conduit line
                        drawLine(
                            color = Color.White.copy(alpha = 0.65f * pulseGlow),
                            start = Offset(edgeX + dir * 3.dp.toPx(), railThickness + 14.dp.toPx()),
                            end = Offset(edgeX + dir * 3.dp.toPx(), h * 0.44f),
                            strokeWidth = 1.dp.toPx(),
                            blendMode = BlendMode.Plus
                        )
                        drawLine(
                            color = animatedAccent.copy(alpha = 0.8f),
                            start = Offset(edgeX + dir * 3.dp.toPx(), h * 0.60f),
                            end = Offset(edgeX + dir * 3.dp.toPx(), h - railThickness - 14.dp.toPx()),
                            strokeWidth = 1.2.dp.toPx(),
                            blendMode = BlendMode.Plus
                        )

                        // Detached glitch shard bars
                        val shardAlpha = if (isGlitchSpike) 0.95f else 0.42f * pulseGlow
                        drawRect(
                            color = if (isGlitchSpike) Color.White else animatedAccent,
                            alpha = shardAlpha,
                            topLeft = Offset(
                                x = edgeX + dir * (if (isLeft) -3.dp.toPx() + jitter else -5.dp.toPx() - jitter),
                                y = h * (0.28f + (plasmaPhase * 0.14f) % 0.14f)
                            ),
                            size = Size(5.dp.toPx(), 18.dp.toPx()),
                            blendMode = BlendMode.Plus
                        )
                        drawRect(
                            color = animatedAccent,
                            alpha = 0.72f * pulseGlow,
                            topLeft = Offset(
                                x = edgeX + dir * (if (isLeft) -5.dp.toPx() - jitter * 0.5f else -2.dp.toPx() + jitter * 0.5f),
                                y = h * 0.66f
                            ),
                            size = Size(4.dp.toPx(), 26.dp.toPx()),
                            blendMode = BlendMode.Plus
                        )
                    }

                    drawGlitchedSideRail(isLeft = true)
                    drawGlitchedSideRail(isLeft = false)
                }
            }
            .padding(horizontal = 22.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(0.9.dp, SystemColors.WireframeBorder.copy(alpha = 0.8f))
                .background(Color(0x28061528))
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SystemHeaderRow(
    title: String,
    accentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .border(1.2.dp, SystemColors.WireframeBorder, CircleShape)
                .background(accentColor.copy(alpha = 0.18f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "!",
                color = SystemColors.TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .border(1.dp, SystemColors.WireframeBorder)
                .background(accentColor.copy(alpha = 0.12f))
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Text(
                text = title,
                color = SystemColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.5.sp
            )
        }
    }
    Spacer(modifier = Modifier.height(14.dp))
}
