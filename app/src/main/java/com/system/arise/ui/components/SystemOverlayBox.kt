package com.system.arise.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.system.arise.data.CardThemePreset
import com.system.arise.ui.theme.LocalHudSettings
import com.system.arise.ui.theme.SystemMotion
import com.system.arise.ui.theme.SystemThemeTokens
import kotlinx.coroutines.launch

/**
 * Unified in-window modal scrim host with exit-latch animation:
 * Open:  horizontal blade scaleX 0→1 -> vertical split scaleY 0→1 -> scanline sweep.
 * Close: content dims -> vertical collapse scaleY 1→0 -> blade slice scaleX 1→0 -> unmount.
 */
@Composable
fun <T> SystemOverlayBox(
    activeItem: T?,
    onDismiss: () -> Unit,
    titleFor: (T) -> String,
    themeFor: (T) -> CardThemePreset,
    stickyFooterClose: (T) -> Boolean = { true },
    scrollable: (T) -> Boolean = { true },
    content: @Composable ColumnScope.(T, requestClose: () -> Unit) -> Unit
) {
    val hud = LocalHudSettings.current
    val scope = rememberCoroutineScope()

    var retainedItem by remember { mutableStateOf<T?>(null) }
    var isClosing by remember { mutableStateOf(false) }

    val scaleX = remember { Animatable(0f) }
    val scaleY = remember { Animatable(0.02f) }
    val scrimAlpha = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val scanline = remember { Animatable(0f) }

    fun triggerClose() {
        if (isClosing || retainedItem == null) return
        isClosing = true
        scope.launch {
            val d1 = SystemMotion.scaledDuration(90, hud.animSpeed)
            val d2 = SystemMotion.scaledDuration(120, hud.animSpeed)
            val d3 = SystemMotion.scaledDuration(110, hud.animSpeed)
            if (d1 == 0) {
                retainedItem = null
                isClosing = false
                onDismiss()
                return@launch
            }
            contentAlpha.animateTo(0f, tween(d1, easing = SystemMotion.SnapEase))
            scaleY.animateTo(0.018f, tween(d2, easing = SystemMotion.SnapEase))
            launch { scrimAlpha.animateTo(0f, tween(d3)) }
            scaleX.animateTo(0f, tween(d3, easing = SystemMotion.SnapEase))
            retainedItem = null
            isClosing = false
            onDismiss()
        }
    }

    LaunchedEffect(activeItem) {
        if (activeItem != null) {
            retainedItem = activeItem
            isClosing = false
            val openX = SystemMotion.scaledDuration(150, hud.animSpeed)
            val openY = SystemMotion.scaledDuration(210, hud.animSpeed)
            val openSweep = SystemMotion.scaledDuration(240, hud.animSpeed)
            if (openX == 0) {
                scrimAlpha.snapTo(1f)
                scaleX.snapTo(1f)
                scaleY.snapTo(1f)
                contentAlpha.snapTo(1f)
                scanline.snapTo(1f)
            } else {
                scaleX.snapTo(0f)
                scaleY.snapTo(0.018f)
                contentAlpha.snapTo(0f)
                scanline.snapTo(0f)
                launch { scrimAlpha.animateTo(1f, tween(openX)) }
                scaleX.animateTo(1f, tween(openX, easing = SystemMotion.SnapEase))
                scaleY.animateTo(1f, tween(openY, easing = SystemMotion.SnapEase))
                launch { contentAlpha.animateTo(1f, tween(openSweep / 2, easing = SystemMotion.SnapEase)) }
                scanline.animateTo(1f, tween(openSweep, easing = SystemMotion.SnapEase))
            }
        } else if (retainedItem != null && !isClosing) {
            triggerClose()
        }
    }

    val item = retainedItem ?: return
    val theme = themeFor(item)
    val palette = SystemThemeTokens.paletteFor(theme)
    val maxH = (LocalConfiguration.current.screenHeightDp * 0.84f).dp

    BackHandler(enabled = true) {
        triggerClose()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF010308).copy(alpha = 0.78f * scrimAlpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                triggerClose()
            }
            .padding(horizontal = 16.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    this.scaleX = scaleX.value
                    this.scaleY = scaleY.value
                }
                .drawWithContent {
                    drawContent()
                    // Single crisp horizontal scanline sweep on open
                    val s = scanline.value
                    if (s > 0.01f && s < 0.99f) {
                        val y = size.height * s
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, palette.ice.copy(alpha = 0.45f), Color.Transparent),
                                startY = y - 18f,
                                endY = y + 18f
                            ),
                            topLeft = Offset(0f, y - 18f),
                            size = Size(size.width, 36f)
                        )
                    }
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* consume taps inside modal */ }
        ) {
            SystemWindowBlueprint(
                title = titleFor(item),
                theme = theme,
                onClose = { triggerClose() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxH)
                        .graphicsLayer { alpha = contentAlpha.value }
                ) {
                    val bodyModifier = if (scrollable(item)) {
                        Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                    } else {
                        Modifier.fillMaxWidth()
                    }
                    Column(modifier = bodyModifier) {
                        content(item, ::triggerClose)
                    }
                    if (stickyFooterClose(item)) {
                        Spacer(Modifier.height(12.dp))
                        SysButton(
                            text = "← CLOSE",
                            theme = theme,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { triggerClose() }
                        )
                    }
                }
            }
        }
    }
}
