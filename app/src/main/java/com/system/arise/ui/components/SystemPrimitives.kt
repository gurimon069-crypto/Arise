package com.system.arise.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.system.arise.data.AppTab
import com.system.arise.theme.LocalHapticAction
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SnapEase
import com.system.arise.theme.SystemColors
import com.system.arise.theme.SystemPalettes
import com.system.arise.theme.SystemWindowPalette
import com.system.arise.theme.bodyTextStyle
import com.system.arise.theme.glowTextStyle

/** Strict 0dp sharp tactile button with 70ms border flare & 0.975f press scale. */
@Composable
fun SystemButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette,
    enabled: Boolean = true,
    accentFilled: Boolean = false
) {
    val config = LocalSystemVisualConfig.current
    val haptic = LocalHapticAction.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.975f else 1f,
        animationSpec = tween(durationMillis = 70, easing = SnapEase),
        label = "btn_scale"
    )
    val effectivePalette = if (enabled) palette else SystemPalettes.LockedSlate
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> effectivePalette.bright.copy(alpha = 0.50f)
            pressed -> effectivePalette.core
            else -> effectivePalette.bright.copy(alpha = 0.88f)
        },
        animationSpec = tween(durationMillis = 70, easing = SnapEase),
        label = "btn_border"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(40.dp)
            .border(1.dp, borderColor, RectangleShape)
            .background(
                when {
                    !enabled -> effectivePalette.deep.copy(alpha = 0.48f)
                    accentFilled -> effectivePalette.mid.copy(alpha = 0.42f)
                    pressed -> effectivePalette.mid.copy(alpha = 0.30f)
                    else -> effectivePalette.deep.copy(alpha = 0.55f)
                }
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled
            ) {
                haptic()
                onClick()
            }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = glowTextStyle(
                palette = effectivePalette,
                glowStrength = if (enabled) config.textGlow * 0.7f else 0f,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.12.em,
                color = if (enabled) effectivePalette.core else SystemPalettes.LockedSlate.core
            )
        )
    }
}

/** Sharp 0dp glowing energy / XP bar. */
@Composable
fun SystemEnergyBar(
    progress: Float,
    modifier: Modifier = Modifier,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette,
    height: Dp = 8.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 320, easing = SnapEase),
        label = "energy_bar"
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .border(0.75.dp, palette.bright.copy(alpha = 0.45f), RectangleShape)
            .background(Color(0xFF040B1A))
    ) {
        val fillW = size.width * animated
        if (fillW > 1f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(palette.deep, palette.mid, palette.bright, palette.core)
                ),
                size = Size(fillW, size.height)
            )
            drawLine(
                color = palette.core.copy(alpha = 0.9f),
                start = Offset(0f, 1f),
                end = Offset(fillW, 1f),
                strokeWidth = 1.2f
            )
        }
        // Subtle 25% tick markers
        listOf(0.25f, 0.5f, 0.75f).forEach { tick ->
            val x = size.width * tick
            drawLine(
                color = SystemColors.VoidBlack.copy(alpha = 0.6f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f
            )
        }
    }
}

/** Underlined glowing section title matching 24120.png text-block layout. */
@Composable
fun SystemSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette,
    trailing: String? = null
) {
    val config = LocalSystemVisualConfig.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = glowTextStyle(
                    palette = palette,
                    glowStrength = config.textGlow * 0.75f,
                    fontSize = 11.5.sp,
                    letterSpacing = 0.14.em,
                    color = palette.bright
                )
            )
            if (!trailing.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = trailing,
                    maxLines = 1,
                    softWrap = false,
                    style = bodyTextStyle(
                        fontSize = 11.sp,
                        color = palette.core,
                        fontWeight = FontWeight.SemiBold,
                        tabular = true
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(palette.bright.copy(alpha = 0.85f), palette.mid.copy(alpha = 0.25f), Color.Transparent)
                ),
                start = Offset.Zero,
                end = Offset(size.width, 0f),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

/** Strict 0dp sharp chip selector. */
@Composable
fun SystemChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette
) {
    val haptic = LocalHapticAction.current
    Box(
        modifier = modifier
            .height(30.dp)
            .border(
                width = if (selected) 1.dp else 0.75.dp,
                color = if (selected) palette.bright else SystemColors.TextMuted.copy(alpha = 0.55f),
                shape = RectangleShape
            )
            .background(if (selected) palette.mid.copy(alpha = 0.34f) else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic()
                onClick()
            }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.uppercase(),
            maxLines = 1,
            softWrap = false,
            style = bodyTextStyle(
                fontSize = 10.5.sp,
                color = if (selected) palette.core else SystemColors.TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                tabular = true
            )
        )
    }
}

/** Strict 0dp sharp text input field. */
@Composable
fun SystemInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette,
    singleLine: Boolean = true,
    minHeight: Dp = 42.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(0.85.dp, palette.bright.copy(alpha = 0.65f), RectangleShape)
            .background(Color(0xFF040D22).copy(alpha = 0.85f))
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .height(if (singleLine) 22.dp else minHeight),
        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = bodyTextStyle(fontSize = 12.5.sp, color = SystemColors.TextMuted),
                maxLines = if (singleLine) 1 else 3
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            cursorBrush = SolidColor(palette.bright),
            textStyle = bodyTextStyle(fontSize = 13.sp, color = SystemColors.TextPrimary),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Native Canvas sharp 0dp holographic slider. */
@Composable
fun SystemSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    valueFormatter: (Float) -> String = { "${(it * 100).toInt()}%" },
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f)
    val frac = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = bodyTextStyle(fontSize = 11.5.sp, color = SystemColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = valueFormatter(value),
                maxLines = 1,
                softWrap = false,
                style = bodyTextStyle(fontSize = 11.5.sp, color = palette.bright, fontWeight = FontWeight.Bold, tabular = true)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .pointerInput(valueRange) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + f * span)
                    }
                }
                .pointerInput(valueRange) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val f = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + f * span)
                    }
                }
        ) {
            val cy = size.height * 0.5f
            val trackH = 4.dp.toPx()
            drawRect(
                color = Color(0xFF0A1630),
                topLeft = Offset(0f, cy - trackH * 0.5f),
                size = Size(size.width, trackH)
            )
            drawRect(
                brush = Brush.horizontalGradient(listOf(palette.deep, palette.mid, palette.bright)),
                topLeft = Offset(0f, cy - trackH * 0.5f),
                size = Size(size.width * frac, trackH)
            )
            val tx = (size.width * frac).coerceIn(4.dp.toPx(), size.width - 4.dp.toPx())
            drawRect(
                color = palette.core,
                topLeft = Offset(tx - 4.dp.toPx(), cy - 7.dp.toPx()),
                size = Size(8.dp.toPx(), 14.dp.toPx())
            )
            drawRect(
                color = palette.bright,
                topLeft = Offset(tx - 4.dp.toPx(), cy - 7.dp.toPx()),
                size = Size(8.dp.toPx(), 14.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx())
            )
        }
    }
}

/** Sharp 0dp boolean switch row. */
@Composable
fun SystemToggleRow(
    label: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette
) {
    val haptic = LocalHapticAction.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic()
                onToggle(!checked)
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label.uppercase(),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = bodyTextStyle(fontSize = 11.5.sp, color = SystemColors.TextPrimary)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(width = 58.dp, height = 24.dp)
                .border(
                    0.85.dp,
                    if (checked) palette.bright else SystemColors.TextMuted,
                    RectangleShape
                )
                .background(if (checked) palette.mid.copy(alpha = 0.35f) else Color(0xFF0A101E)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (checked) "ON" else "OFF",
                maxLines = 1,
                softWrap = false,
                style = bodyTextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (checked) palette.core else SystemColors.TextSecondary
                )
            )
        }
    }
}

/** Bottom navigation dock with 1dp glowing cyan top hairline & 20dp x 2dp active indicator bar. */
@Composable
fun SystemBottomNav(
    activeTab: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalSystemVisualConfig.current
    val palette = config.activePalette
    val haptic = LocalHapticAction.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF020713).copy(alpha = 0.96f))
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, palette.bright.copy(alpha = 0.85f), palette.core, palette.bright.copy(alpha = 0.85f), Color.Transparent)
                ),
                start = Offset.Zero,
                end = Offset(size.width, 0f),
                strokeWidth = 1.dp.toPx()
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            haptic()
                            onSelect(tab)
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(2.dp)
                            .background(if (selected) palette.bright else Color.Transparent)
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = tabGlyph(tab),
                        maxLines = 1,
                        softWrap = false,
                        style = glowTextStyle(
                            palette = palette,
                            glowStrength = if (selected) config.textGlow else 0f,
                            fontSize = 13.sp,
                            letterSpacing = 0.em,
                            color = if (selected) palette.core else SystemColors.TextMuted
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = shortTabLabel(tab),
                        maxLines = 1,
                        softWrap = false,
                        style = bodyTextStyle(
                            fontSize = 8.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) palette.bright else SystemColors.TextMuted
                        )
                    )
                }
            }
        }
    }
}

private fun tabGlyph(tab: AppTab): String = when (tab) {
    AppTab.STATUS -> "◈"
    AppTab.STUDY -> "◉"
    AppTab.LIFE -> "✦"
    AppTab.ANALYTICS -> "⬡"
    AppTab.QUESTS -> "!"
    AppTab.SYSTEM -> "⚙"
}

private fun shortTabLabel(tab: AppTab): String = when (tab) {
    AppTab.STATUS -> "STATUS"
    AppTab.STUDY -> "STUDY"
    AppTab.LIFE -> "LIFE"
    AppTab.ANALYTICS -> "STATS"
    AppTab.QUESTS -> "QUESTS"
    AppTab.SYSTEM -> "SYS"
}
