package com.system.arise.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.system.arise.ui.theme.LocalHudSettings
import com.system.arise.ui.theme.SystemMotion
import com.system.arise.ui.theme.SystemThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ManaMote(
    val x: Float,
    val yOffset: Float,
    val speedInt: Int, // MUST be integer for seamless loop at phase 0.0 -> 1.0
    val radius: Float,
    val alpha: Float,
    val drift: Float
)

@Composable
fun SystemVoidBackground(modifier: Modifier = Modifier) {
    val hud = LocalHudSettings.current
    val palette = SystemThemeTokens.paletteFor(hud.themePreset)
    val animated = SystemMotion.isAnimated(hud.animSpeed)

    val motes = remember {
        val rng = Random(42)
        List(36) {
            ManaMote(
                x = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speedInt = 1 + rng.nextInt(3), // 1, 2, or 3 full loops per cycle
                radius = 0.8f + rng.nextFloat() * 1.8f,
                alpha = 0.14f + rng.nextFloat() * 0.36f,
                drift = rng.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    val phase = if (animated) {
        val inf = rememberInfiniteTransition(label = "voidBg")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = SystemMotion.scaledDuration(22000, hud.animSpeed).coerceAtLeast(4000),
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "voidPhase"
        )
        p
    } else 0.25f

    val twoPi = 2f * PI.toFloat()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SystemThemeTokens.VoidBlack)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Seamless harmonic cobalt nebula mist
            val c1x = w * (0.25f + 0.08f * sin(phase * twoPi))
            val c1y = h * (0.18f + 0.04f * cos(phase * twoPi))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.bloom.copy(alpha = 0.18f * hud.cardGlow.coerceIn(0.3f, 1.4f)),
                        Color.Transparent
                    ),
                    center = Offset(c1x, c1y),
                    radius = w * 0.88f
                ),
                radius = w * 0.88f,
                center = Offset(c1x, c1y)
            )

            val c2x = w * (0.78f - 0.07f * cos(phase * twoPi))
            val c2y = h * (0.76f + 0.05f * sin(phase * twoPi))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.deep.copy(alpha = 0.30f),
                        Color.Transparent
                    ),
                    center = Offset(c2x, c2y),
                    radius = w * 0.82f
                ),
                radius = w * 0.82f,
                center = Offset(c2x, c2y)
            )

            // Subtle coordinate grid
            val step = 52.dp.toPx()
            val gridColor = palette.bright.copy(alpha = 0.032f)
            var x = 0f
            while (x < w) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += step
            }

            // Seamless integer-wrapped vertical scan pulse
            val pulseFrac = (phase * 2f) % 1f
            val pulseY = pulseFrac * h
            val pulseAlpha = sin(pulseFrac * PI.toFloat()).coerceIn(0f, 1f) * 0.065f
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, palette.bright.copy(alpha = pulseAlpha), Color.Transparent),
                    startY = pulseY - 46f,
                    endY = pulseY + 46f
                ),
                topLeft = Offset(0f, pulseY - 46f),
                size = Size(w, 92f)
            )

            // Perfectly looping multi-depth rising mana motes
            if (hud.particlesEnabled) {
                motes.forEach { m ->
                    val rawY = (m.yOffset + phase * m.speedInt) % 1f
                    val my = (1f - rawY) * h
                    val edgeFade = sin(rawY * PI.toFloat()).coerceIn(0f, 1f)
                    val mx = (m.x * w) + sin(phase * twoPi + m.drift) * 12f
                    drawCircle(
                        color = palette.bright.copy(alpha = m.alpha * edgeFade),
                        radius = m.radius.dp.toPx(),
                        center = Offset(mx, my)
                    )
                }
            }
        }
    }
}
