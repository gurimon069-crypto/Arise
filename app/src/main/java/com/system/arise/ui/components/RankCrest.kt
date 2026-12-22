package com.system.arise.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.system.arise.data.RankTier
import com.system.arise.theme.LocalHapticAction
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SystemWindowPalette
import com.system.arise.theme.glowTextStyle
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HexRankCrest(
    rank: RankTier,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette,
    onClick: (() -> Unit)? = null
) {
    val config = LocalSystemVisualConfig.current
    val haptic = LocalHapticAction.current
    val shortRank = rank.title.removeSuffix("-RANK")

    Box(
        modifier = modifier
            .size(size)
            .let {
                if (onClick != null) {
                    it.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic()
                        onClick()
                    }
                } else it
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val cx = this.size.width * 0.5f
            val cy = this.size.height * 0.5f
            val rOuter = this.size.minDimension * 0.46f
            val rInner = rOuter * 0.78f

            fun hexPath(r: Float): Path = Path().apply {
                for (i in 0 until 6) {
                    val angle = Math.toRadians((i * 60 - 90).toDouble())
                    val x = cx + (r * cos(angle)).toFloat()
                    val y = cy + (r * sin(angle)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.bloom.copy(alpha = 0.42f * config.cardGlow),
                        palette.deep.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = rOuter * 1.25f
                ),
                radius = rOuter * 1.25f,
                center = Offset(cx, cy)
            )
            val outer = hexPath(rOuter)
            drawPath(outer, color = palette.deep.copy(alpha = 0.72f))
            drawPath(outer, color = palette.bright.copy(alpha = 0.92f), style = Stroke(width = 1.6.dp.toPx()))
            val inner = hexPath(rInner)
            drawPath(inner, color = palette.core.copy(alpha = 0.65f), style = Stroke(width = 0.85.dp.toPx()))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (shortRank == "MONARCH") "M" else shortRank,
                style = glowTextStyle(
                    palette = palette,
                    glowStrength = config.textGlow,
                    fontSize = if (shortRank.length > 1) 18.sp else 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.04.em
                )
            )
            Text(
                text = "RANK",
                style = glowTextStyle(
                    palette = palette,
                    glowStrength = config.textGlow * 0.5f,
                    fontSize = 8.sp,
                    letterSpacing = 0.16.em,
                    color = palette.bright
                )
            )
        }
    }
}
