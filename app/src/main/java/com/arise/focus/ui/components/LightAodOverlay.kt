package com.arise.focus.ui.components

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arise.focus.service.SessionSafetyManager
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

/**
 * Pure-black OLED Light Always-On Display overlay for active focus sessions.
 * Lowers window brightness to minimum, keeps screen awake safely, and shifts
 * text coordinates every 60s to prevent OLED burn-in. Double-tap to wake.
 */
@Composable
fun LightAodOverlay(
    timerText: String,
    modeLabel: String,
    onWake: () -> Unit
) {
    val context = LocalContext.current
    val formatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    var wallClock by remember { mutableStateOf(LocalTime.now().format(formatter)) }
    var batteryPct by remember { mutableIntStateOf(SessionSafetyManager.readBatterySnapshot(context).percent) }
    var driftX by remember { mutableIntStateOf(0) }
    var driftY by remember { mutableIntStateOf(0) }

    // Manage FLAG_KEEP_SCREEN_ON & ultra-low brightness safely while AOD is open
    DisposableEffect(context) {
        val window = (context as? Activity)?.window
        val prevBrightness = window?.attributes?.screenBrightness ?: -1f
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window?.attributes = window?.attributes?.apply {
            screenBrightness = 0.02f
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window?.attributes = window?.attributes?.apply {
                screenBrightness = prevBrightness
            }
        }
    }

    // Update clock & OLED pixel shift every 60s
    LaunchedEffect(Unit) {
        while (true) {
            wallClock = LocalTime.now().format(formatter)
            batteryPct = SessionSafetyManager.readBatterySnapshot(context).percent
            delay(60_000L)
            driftX = Random.nextInt(-22, 23)
            driftY = Random.nextInt(-65, 66)
        }
    }

    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = spring(),
        label = "aodFade"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .graphicsLayer { this.alpha = alpha }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { onWake() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.offset { IntOffset(driftX, driftY) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = wallClock,
                color = Color(0xFF4F5D78),
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 3.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = timerText,
                color = Color(0xFF9C5EFF).copy(alpha = 0.72f),
                fontSize = 44.sp,
                fontWeight = FontWeight.Light,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$modeLabel  •  BAT $batteryPct%",
                color = Color(0xFF404C66),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.8.sp
            )
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "DOUBLE-TAP TO WAKE",
                color = Color(0xFF283044),
                fontSize = 9.sp,
                letterSpacing = 1.6.sp
            )
        }
    }
}
