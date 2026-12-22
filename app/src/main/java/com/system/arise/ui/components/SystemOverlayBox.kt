package com.system.arise.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.system.arise.data.ActiveModal
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SnapEase
import com.system.arise.theme.SystemWindowPalette
import kotlinx.coroutines.launch

/**
 * Single shared in-window scrim modal host (NO legacy native Dialog unmounts).
 * Uses retainedModal + isClosing exit latch + double-tap guard + BackHandler:
 * - Open (~380-480ms): blazing horizontal blade scaleX 0->1 -> vertical split scaleY 0->1 -> scanline sweep -> content locks in
 * - Close (~260ms): content dims -> vertical collapse scaleY 1->0 -> blade slice scaleX 1->0 -> unmount ONLY after finished
 */
@Composable
fun SystemOverlayBox(
    activeModal: ActiveModal?,
    onDismissFinished: () -> Unit,
    paletteForModal: (ActiveModal) -> SystemWindowPalette,
    titleForModal: (ActiveModal) -> String,
    headerGlyphForModal: (ActiveModal) -> String = { "!" },
    showStickyBottomClose: Boolean = true,
    content: @Composable ColumnScope.(modal: ActiveModal, requestClose: () -> Unit) -> Unit
) {
    val config = LocalSystemVisualConfig.current
    val scope = rememberCoroutineScope()

    var retainedModal by remember { mutableStateOf<ActiveModal?>(activeModal) }
    var isClosing by remember { mutableStateOf(false) }

    val scrimAlpha = remember { Animatable(0f) }
    val bladeX = remember { Animatable(0f) }
    val splitY = remember { Animatable(0f) }
    val scanline = remember { Animatable(0f) }
    val bodyAlpha = remember { Animatable(0f) }

    fun triggerClose() {
        if (isClosing || retainedModal == null) return
        isClosing = true
        scope.launch {
            bodyAlpha.animateTo(0f, tween(config.scaledDuration(90), easing = SnapEase))
            splitY.animateTo(0f, tween(config.scaledDuration(120), easing = SnapEase))
            bladeX.animateTo(0f, tween(config.scaledDuration(110), easing = SnapEase))
            scrimAlpha.animateTo(0f, tween(config.scaledDuration(90), easing = SnapEase))
            retainedModal = null
            isClosing = false
            onDismissFinished()
        }
    }

    LaunchedEffect(activeModal) {
        if (activeModal != null && activeModal != retainedModal) {
            retainedModal = activeModal
            isClosing = false
            scrimAlpha.snapTo(0f)
            bladeX.snapTo(0f)
            splitY.snapTo(0f)
            scanline.snapTo(0f)
            bodyAlpha.snapTo(0f)
            launch { scrimAlpha.animateTo(0.76f, tween(config.scaledDuration(180), easing = SnapEase)) }
            bladeX.animateTo(1f, tween(config.scaledDuration(160), easing = SnapEase))
            splitY.animateTo(1f, tween(config.scaledDuration(180), easing = SnapEase))
            launch { scanline.animateTo(1f, tween(config.scaledDuration(220), easing = SnapEase)) }
            bodyAlpha.animateTo(1f, tween(config.scaledDuration(150), easing = SnapEase))
        } else if (activeModal == null && retainedModal != null && !isClosing) {
            triggerClose()
        }
    }

    val current = retainedModal ?: return
    val palette = paletteForModal(current)

    BackHandler(enabled = true) {
        triggerClose()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF010309).copy(alpha = scrimAlpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { triggerClose() }
            .padding(horizontal = 10.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        // Horizontal blade flash line during open/close
        if (splitY.value < 0.92f && bladeX.value > 0.02f) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .graphicsLayer { scaleX = bladeX.value }
            ) {
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, palette.bright, palette.core, palette.bright, Color.Transparent)
                    ),
                    start = Offset(0f, size.height * 0.5f),
                    end = Offset(size.width, size.height * 0.5f),
                    strokeWidth = 3.dp.toPx()
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = bladeX.value.coerceAtLeast(0.01f)
                    scaleY = splitY.value.coerceAtLeast(0.01f)
                    alpha = if (bladeX.value > 0.05f) 1f else 0f
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* consume clicks inside modal */ }
        ) {
            AnimeSystemWindow(
                title = titleForModal(current),
                palette = palette,
                headerGlyph = headerGlyphForModal(current),
                onClose = { triggerClose() },
                heroPadding = true
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = bodyAlpha.value }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 460.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            content(current) { triggerClose() }
                        }
                        if (showStickyBottomClose) {
                            Spacer(modifier = Modifier.height(10.dp))
                            SystemButton(
                                text = "← CLOSE",
                                onClick = { triggerClose() },
                                palette = palette,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Single crisp scanline sweep on open
                    if (scanline.value in 0.01f..0.99f) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val sy = size.height * scanline.value
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, palette.bright.copy(alpha = 0.7f), palette.core, palette.bright.copy(alpha = 0.7f), Color.Transparent)
                                ),
                                start = Offset(0f, sy),
                                end = Offset(size.width, sy),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }
                }
            }
        }
    }
}
