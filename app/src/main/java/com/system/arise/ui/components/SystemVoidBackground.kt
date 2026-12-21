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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.system.arise.ui.theme.LocalHudSettings
import com.system.arise.ui.theme.SystemMotion
import com.system.arise.ui.theme.SystemThemeTokens
import kotlin.math.sin
import kotlin.random.Random

private data class ManaMote(
    val x: Float,
    val yOffset: Float,
    val speed: Float,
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
        List(38) {
            ManaMote(
                x = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.85f,
                radius = 0.9f + rng.nextFloat() * 2.1f,
                alpha = 0.16f + rng.nextFloat() * 0.44f,
                drift = rng.nextFloat() * 6.28f
            )
        }
    }

    val progress = if (animated) {
        val inf = rememberInfiniteTransition(label = "voidBg")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = SystemMotion.scaledDuration(18000, hud.animSpeed).coerceAtLeast(3000),
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "voidPhase"
        )
        p
    } else 0.18f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SystemThemeTokens.VoidBlack)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Slow cobalt nebula mist (2D radial blooms)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.bloom.copy(alpha = 0.17f * hud.cardGlow.coerceIn(0.3f, 1.4f)),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.22f + 0.08f * sin(progress * 6.283f)), h * 0.18f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * (0.22f + 0.08f * sin(progress * 6.283f)), h * 0.18f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.deep.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.82f, h * (0.76f + 0.06f * sin(progress * 6.283f + 1.5f))),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.82f, h * (0.76f + 0.06f * sin(progress * 6.283f + 1.5f)))
            )

            // Subtle holographic coordinate grid
            val step = 54.dp.toPx()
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

            // Traveling horizontal grid pulse
            val pulseY = ((progress * 1.4f) % 1f) * h
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, palette.bright.copy(alpha = 0.07f), Color.Transparent),
                    startY = pulseY - 38f,
                    endY = pulseY + 38f
                ),
                topLeft = Offset(0f, pulseY - 38f),
                size = androidx.compose.ui.geometry.Size(w, 76f)
            )

            // Multi-depth rising mana motes
            if (hud.particlesEnabled) {
                motes.forEach { m ->
                    val my = (1f - ((m.yOffset + progress * m.speed) % 1f)) * h
                    val mx = (m.x * w) + sin(progress * 6.283f + m.drift) * 14f
                    drawCircle(
                        color = palette.bright.copy(alpha = m.alpha),
                        radius = m.radius.dp.toPx(),
                        center = Offset(mx, my)
                    )
                }
            }
        }
    }
}
