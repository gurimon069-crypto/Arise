package com.arise.focus.ui.components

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
                val barHeight = 8.dp.toPx()
                val glowPad = 14.dp.toPx()
                val bracketInset = 10.dp.toPx()
                val scanStep = 6.dp.toPx()

                onDrawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                animatedAccent.copy(alpha = 0.35f),
                                Color.Transparent
                            ),
                            startY = -glowPad,
                            endY = glowPad + barHeight
                        ),
                        topLeft = Offset(0f, -glowPad),
                        size = Size(size.width, glowPad * 2 + barHeight)
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                animatedAccent.copy(alpha = 0.35f),
                                Color.Transparent
                            ),
                            startY = size.height - glowPad - barHeight,
                            endY = size.height + glowPad
                        ),
                        topLeft = Offset(0f, size.height - glowPad - barHeight),
                        size = Size(size.width, glowPad * 2 + barHeight)
                    )

                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                SystemColors.GlassFillElevated,
                                SystemColors.GlassFill,
                                SystemColors.DeepNavy.copy(alpha = 0.88f)
                            )
                        )
                    )

                    var x = -size.height
                    while (x < size.width) {
                        drawLine(
                            color = animatedAccent.copy(alpha = 0.035f),
                            start = Offset(x, 0f),
                            end = Offset(x + size.height, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                        x += scanStep
                    }

                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                animatedAccent.copy(alpha = 0.4f),
                                animatedAccent,
                                Color.White.copy(alpha = 0.85f),
                                animatedAccent,
                                animatedAccent.copy(alpha = 0.4f)
                            )
                        ),
                        topLeft = Offset(0f, 0f),
                        size = Size(size.width, barHeight)
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                animatedAccent.copy(alpha = 0.4f),
                                animatedAccent,
                                Color.White.copy(alpha = 0.85f),
                                animatedAccent,
                                animatedAccent.copy(alpha = 0.4f)
                            )
                        ),
                        topLeft = Offset(0f, size.height - barHeight),
                        size = Size(size.width, barHeight)
                    )

                    val leftBracket = Path().apply {
                        moveTo(0f, barHeight)
                        lineTo(bracketInset, barHeight + bracketInset)
                        lineTo(bracketInset, size.height - barHeight - bracketInset)
                        lineTo(0f, size.height - barHeight)
                    }
                    val rightBracket = Path().apply {
                        moveTo(size.width, barHeight)
                        lineTo(size.width - bracketInset, barHeight + bracketInset)
                        lineTo(size.width - bracketInset, size.height - barHeight - bracketInset)
                        lineTo(size.width, size.height - barHeight)
                    }
                    drawPath(
                        path = leftBracket,
                        color = animatedAccent.copy(alpha = 0.65f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawPath(
                        path = rightBracket,
                        color = animatedAccent.copy(alpha = 0.65f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(0.8.dp, SystemColors.WireframeBorder.copy(alpha = 0.72f))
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
                .background(accentColor.copy(alpha = 0.14f), CircleShape),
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
                .background(accentColor.copy(alpha = 0.08f))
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
