package com.system.arise.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.CardThemePreset
import com.system.arise.ui.theme.LocalHudSettings
import com.system.arise.ui.theme.SystemMotion
import com.system.arise.ui.theme.SystemThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlowingText(
    text: String,
    modifier: Modifier = Modifier,
    theme: CardThemePreset = LocalHudSettings.current.themePreset,
    color: Color = SystemThemeTokens.IceWhite,
    glowColor: Color? = null,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    letterSpacing: TextUnit = 1.2.sp,
    tabularNums: Boolean = false,
    maxLines: Int = Int.MAX_VALUE
) {
    val hud = LocalHudSettings.current
    val pal = SystemThemeTokens.paletteFor(theme)
    Text(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = SystemThemeTokens.glowTextStyle(
            color = color,
            glowColor = glowColor ?: pal.bright,
            glowStrength = hud.textGlow,
            fontSize = fontSize,
            fontWeight = fontWeight,
            letterSpacing = letterSpacing,
            tabularNums = tabularNums
        )
    )
}

@Composable
fun SysButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    theme: CardThemePreset = LocalHudSettings.current.themePreset,
    filled: Boolean = false,
    enabled: Boolean = true,
    fontSize: TextUnit = 11.sp
) {
    val hud = LocalHudSettings.current
    val pal = SystemThemeTokens.paletteFor(theme)
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.975f else 1f,
        animationSpec = tween(70, easing = SystemMotion.SnapEase),
        label = "btnScale"
    )

    val borderColor = when {
        !enabled -> Color(0xFF334155)
        pressed -> pal.ice
        else -> pal.bright.copy(alpha = 0.8f)
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .background(
                brush = Brush.horizontalGradient(
                    colors = if (filled) {
                        listOf(pal.deep.copy(alpha = 0.95f), pal.mid.copy(alpha = 0.82f), pal.deep.copy(alpha = 0.95f))
                    } else {
                        listOf(Color(0xFF06152E).copy(alpha = 0.9f), pal.deep.copy(alpha = 0.38f))
                    }
                )
            )
            .border(width = if (pressed) 1.4.dp else 1.dp, color = borderColor)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null
            ) {
                if (hud.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        GlowingText(
            text = "[ $text ]",
            theme = theme,
            color = if (filled) pal.ice else pal.textCore,
            fontSize = fontSize,
            letterSpacing = 1.4.sp,
            maxLines = 1
        )
    }
}

@Composable
fun SubPanel(
    modifier: Modifier = Modifier,
    theme: CardThemePreset = LocalHudSettings.current.themePreset,
    borderAlpha: Float = 0.35f,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val pal = SystemThemeTokens.paletteFor(theme)
    val base = modifier
        .fillMaxWidth()
        .background(Color(0xFF030B1A).copy(alpha = 0.78f))
        .border(0.9.dp, pal.bright.copy(alpha = borderAlpha))
    val clickableMod = if (onClick != null) {
        base.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    } else base
    Column(
        modifier = clickableMod.padding(10.dp),
        content = content
    )
}

@Composable
fun SystemEnergyBar(
    progress: Float,
    modifier: Modifier = Modifier,
    theme: CardThemePreset = LocalHudSettings.current.themePreset,
    height: Dp = 8.dp
) {
    val pal = SystemThemeTokens.paletteFor(theme)
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height + 4.dp)
    ) {
        val w = size.width
        val barH = height.toPx()
        val top = (size.height - barH) / 2f

        // Track
        drawRect(
            color = Color(0xFF0A1930),
            topLeft = Offset(0f, top),
            size = Size(w, barH)
        )
        drawRect(
            color = pal.bright.copy(alpha = 0.28f),
            topLeft = Offset(0f, top),
            size = Size(w, barH),
            style = Stroke(width = 1f)
        )

        // Fill
        val fillW = w * clamped
        if (fillW > 1f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(pal.deep, pal.mid, pal.bright, pal.ice),
                    startX = 0f,
                    endX = fillW
                ),
                topLeft = Offset(0f, top),
                size = Size(fillW, barH)
            )
            // Diamond reticle tip
            val tipX = fillW.coerceIn(4f, w - 4f)
            val cy = size.height / 2f
            val r = (barH * 0.72f).coerceAtLeast(4f)
            val diamond = Path().apply {
                moveTo(tipX, cy - r)
                lineTo(tipX + r * 0.7f, cy)
                lineTo(tipX, cy + r)
                lineTo(tipX - r * 0.7f, cy)
                close()
            }
            drawPath(diamond, color = pal.ice)
        }
    }
}

@Composable
fun SysSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    theme: CardThemePreset = LocalHudSettings.current.themePreset
) {
    val pal = SystemThemeTokens.paletteFor(theme)
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .pointerInput(valueRange) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + frac * span)
                }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + frac * span)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
        ) {
            val w = size.width
            val cy = size.height / 2f
            val fillX = w * fraction

            drawLine(
                color = Color(0xFF142847),
                start = Offset(0f, cy),
                end = Offset(w, cy),
                strokeWidth = 3.dp.toPx()
            )
            drawLine(
                brush = Brush.horizontalGradient(listOf(pal.deep, pal.bright, pal.ice), 0f, fillX.coerceAtLeast(1f)),
                start = Offset(0f, cy),
                end = Offset(fillX, cy),
                strokeWidth = 3.dp.toPx()
            )

            // Diamond reticle thumb
            val r = 7.dp.toPx()
            val cx = fillX.coerceIn(r, w - r)
            val diamond = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r * 0.78f, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r * 0.78f, cy)
                close()
            }
            drawPath(diamond, color = SystemThemeTokens.VoidBlack)
            drawPath(diamond, color = pal.ice, style = Stroke(width = 1.6.dp.toPx()))
            drawCircle(color = pal.bright, radius = 2.dp.toPx(), center = Offset(cx, cy))
        }
    }
}

@Composable
fun SystemInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    theme: CardThemePreset = LocalHudSettings.current.themePreset,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    val pal = SystemThemeTokens.paletteFor(theme)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF030B1A))
            .border(1.dp, pal.bright.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.SlateLabel.copy(alpha = 0.65f), fontSize = 12.sp)
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            minLines = minLines,
            cursorBrush = SolidColor(pal.bright),
            textStyle = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.IceWhite, fontSize = 12.sp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun HexRankCrest(
    rankLetter: String,
    modifier: Modifier = Modifier,
    theme: CardThemePreset = CardThemePreset.AMBER,
    sizeDp: Dp = 64.dp,
    onClick: (() -> Unit)? = null
) {
    val pal = SystemThemeTokens.paletteFor(theme)
    val hud = LocalHudSettings.current
    Box(
        modifier = modifier
            .size(sizeDp)
            .let {
                if (onClick != null) it.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                ) else it
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rOuter = size.minDimension * 0.46f
            val rInner = size.minDimension * 0.37f

            fun hexPath(r: Float): Path = Path().apply {
                for (i in 0 until 6) {
                    val angle = (PI / 3.0 * i - PI / 2.0)
                    val px = cx + (r * cos(angle)).toFloat()
                    val py = cy + (r * sin(angle)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pal.bloom.copy(alpha = 0.38f * hud.cardGlow), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = size.minDimension * 0.56f
                )
            )
            drawPath(hexPath(rOuter), color = pal.deep.copy(alpha = 0.85f))
            drawPath(hexPath(rOuter), color = pal.bright, style = Stroke(width = 1.8.dp.toPx()))
            drawPath(hexPath(rInner), color = pal.ice.copy(alpha = 0.55f), style = Stroke(width = 0.9.dp.toPx()))
        }
        GlowingText(
            text = rankLetter,
            theme = theme,
            color = pal.ice,
            fontSize = if (rankLetter.length > 2) 12.sp else 20.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun MicroTag(
    label: String,
    theme: CardThemePreset = LocalHudSettings.current.themePreset,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val pal = SystemThemeTokens.paletteFor(theme)
    val base = Modifier
        .background(if (selected) pal.mid.copy(alpha = 0.38f) else Color(0xFF040D1E))
        .border(
            width = if (selected) 1.2.dp else 0.9.dp,
            color = if (selected) pal.ice else pal.bright.copy(alpha = 0.42f)
        )
        .let {
            if (onClick != null) it.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ) else it
        }
        .padding(horizontal = 8.dp, vertical = 4.dp)

    Box(modifier = base, contentAlignment = Alignment.Center) {
        Text(
            text = label,
            maxLines = 1,
            style = SystemThemeTokens.bodyStyle(
                color = if (selected) pal.ice else pal.bright,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        )
    }
}

@Composable
fun SystemToggleRow(
    label: String,
    enabled: Boolean,
    onToggle: () -> Unit,
    theme: CardThemePreset = LocalHudSettings.current.themePreset
) {
    val pal = SystemThemeTokens.paletteFor(theme)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.IceWhite, fontSize = 11.sp, letterSpacing = 1.sp)
        )
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(20.dp)
                .background(if (enabled) pal.mid.copy(alpha = 0.45f) else Color(0xFF081224))
                .border(1.dp, if (enabled) pal.ice else Color(0xFF475569))
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(20.dp)
                    .align(if (enabled) Alignment.CenterEnd else Alignment.CenterStart)
                    .background(if (enabled) pal.bright else Color(0xFF475569))
            )
        }
    }
}
