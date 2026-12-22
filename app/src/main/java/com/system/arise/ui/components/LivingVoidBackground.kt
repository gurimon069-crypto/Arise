package com.system.arise.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SystemColors
import kotlin.math.sin
import kotlin.random.Random

private data class ManaMote(
    val xFrac: Float,
    val startY: Float,
    val speed: Float,
    val radiusDp: Float,
    val alpha: Float,
    val drift: Float
)

@Composable
fun LivingVoidBackground(modifier: Modifier = Modifier) {
    val config = LocalSystemVisualConfig.current
    val palette = config.activePalette

    val motes = remember {
        val rng = Random(24122)
        List(38) {
            ManaMote(
                xFrac = rng.nextFloat(),
                startY = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.75f,
                radiusDp = 0.9f + rng.nextFloat() * 2.0f,
                alpha = 0.14f + rng.nextFloat() * 0.42f,
                drift = (rng.nextFloat() - 0.5f) * 28f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "void_bg")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = config.scaledDuration(18000), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "void_phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = config.scaledDuration(7000), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "void_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = SystemColors.VoidBlack)

        // Slow drifting nebula mist pools
        val nebulaAlpha = (0.14f + pulse * 0.06f) * (0.5f + config.cardGlow * 0.5f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.bloom.copy(alpha = nebulaAlpha),
                    palette.deep.copy(alpha = nebulaAlpha * 0.45f),
                    Color.Transparent
                ),
                center = Offset(size.width * (0.18f + 0.08f * sin(phase * 6.283f)), size.height * 0.22f),
                radius = size.maxDimension * 0.58f
            ),
            radius = size.maxDimension * 0.58f,
            center = Offset(size.width * (0.18f + 0.08f * sin(phase * 6.283f)), size.height * 0.22f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.mid.copy(alpha = nebulaAlpha * 0.65f),
                    palette.deep.copy(alpha = nebulaAlpha * 0.22f),
                    Color.Transparent
                ),
                center = Offset(size.width * (0.82f - 0.07f * sin(phase * 6.283f)), size.height * 0.78f),
                radius = size.maxDimension * 0.52f
            ),
            radius = size.maxDimension * 0.52f,
            center = Offset(size.width * (0.82f - 0.07f * sin(phase * 6.283f)), size.height * 0.78f)
        )

        // Subtle architectural grid lines
        val gridStep = 44.dp.toPx()
        val gridColor = palette.bright.copy(alpha = 0.03f + pulse * 0.015f)
        var x = 0f
        while (x < size.width) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.7f)
            x += gridStep
        }
        var y = 0f
        while (y < size.height) {
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.7f)
            y += gridStep
        }

        // Faint constellation diagonal connectors
        val cAlpha = 0.055f + pulse * 0.03f
        val nodes = listOf(
            Offset(size.width * 0.14f, size.height * 0.18f),
            Offset(size.width * 0.36f, size.height * 0.11f),
            Offset(size.width * 0.84f, size.height * 0.26f),
            Offset(size.width * 0.72f, size.height * 0.42f),
            Offset(size.width * 0.20f, size.height * 0.68f),
            Offset(size.width * 0.45f, size.height * 0.82f)
        )
        drawLine(palette.bright.copy(alpha = cAlpha), nodes[0], nodes[1], strokeWidth = 0.9f)
        drawLine(palette.bright.copy(alpha = cAlpha), nodes[2], nodes[3], strokeWidth = 0.9f)
        drawLine(palette.bright.copy(alpha = cAlpha), nodes[4], nodes[5], strokeWidth = 0.9f)
        nodes.forEach { n ->
            drawCircle(palette.core.copy(alpha = cAlpha * 2.2f), radius = 1.8.dp.toPx(), center = n)
        }

        // Rising mana motes
        if (config.particlesEnabled) {
            motes.forEach { m ->
                val yFrac = ((m.startY - phase * m.speed) % 1f + 1f) % 1f
                val sway = sin((phase * 6.283f * m.speed) + m.startY * 12f) * m.drift
                val pos = Offset(x = m.xFrac * size.width + sway, y = yFrac * size.height)
                val fade = sin(yFrac * Math.PI.toFloat()).coerceIn(0f, 1f)
                val r = m.radiusDp.dp.toPx()
                drawCircle(
                    color = palette.bright.copy(alpha = m.alpha * fade * 0.4f),
                    radius = r * 2.4f,
                    center = pos
                )
                drawCircle(
                    color = palette.core.copy(alpha = m.alpha * fade),
                    radius = r,
                    center = pos
                )
            }
        }
    }
}
