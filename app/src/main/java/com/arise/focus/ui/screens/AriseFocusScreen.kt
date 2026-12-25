package com.arise.focus.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arise.focus.data.BlockedApp
import com.arise.focus.data.FocusUiState
import com.arise.focus.data.SystemMode
import com.arise.focus.service.FocusBlockPrefs
import com.arise.focus.ui.components.SystemGlassPanel
import com.arise.focus.ui.components.SystemHeaderRow
import com.arise.focus.ui.theme.SystemColors
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun AriseFocusScreen(initialPenaltyApp: String? = null) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var state by remember {
        mutableStateOf(
            FocusUiState(
                mode = if (initialPenaltyApp != null) SystemMode.PENALTY else SystemMode.STANDBY,
                interceptedAppName = initialPenaltyApp
            )
        )
    }

    val activeAccent by animateColorAsState(
        targetValue = when (state.mode) {
            SystemMode.STANDBY -> SystemColors.ElectricBlue
            SystemMode.ARISE_ACTIVE -> SystemColors.ShadowViolet
            SystemMode.PENALTY -> SystemColors.PenaltyRed
        },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "screenAccent"
    )

    val entranceProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(state.mode, state.remainingSeconds) {
        if (state.mode == SystemMode.ARISE_ACTIVE && state.remainingSeconds > 0) {
            delay(1000L)
            state = state.copy(remainingSeconds = state.remainingSeconds - 1)
        } else if (state.mode == SystemMode.ARISE_ACTIVE && state.remainingSeconds == 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            FocusBlockPrefs.setActive(context, false, emptySet())
            state = state.copy(
                mode = SystemMode.STANDBY,
                playerLevel = state.playerLevel + 1,
                remainingSeconds = state.selectedMinutes * 60
            )
        }
    }

    val minutes = state.remainingSeconds / 60
    val seconds = state.remainingSeconds % 60
    val formattedTime = remember(minutes, seconds) {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemColors.VoidBlack)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            activeAccent.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.22f),
                        radius = size.width * 0.95f
                    )
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "status_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = entranceProgress.value
                            translationY = (1f - entranceProgress.value) * -28f
                        }
                        .border(0.8.dp, activeAccent.copy(alpha = 0.45f))
                        .background(SystemColors.GlassFill)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "STATUS // ${state.rankLabel}",
                            color = activeAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "LEVEL ${state.playerLevel}",
                            color = SystemColors.TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Column(
                        modifier = Modifier.width(120.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = if (state.mode == SystemMode.ARISE_ACTIVE) "FOCUS LOCKED" else "STANDBY",
                            color = SystemColors.TextSecondary,
                            fontSize = 10.sp,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { state.xpProgress },
                            color = activeAccent,
                            trackColor = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                        )
                    }
                }
            }

            item(key = "quest_panel") {
                Box(
                    modifier = Modifier.graphicsLayer {
                        val scale = 0.92f + 0.08f * entranceProgress.value
                        scaleX = scale
                        scaleY = scale
                        alpha = entranceProgress.value
                    }
                ) {
                    SystemGlassPanel(accentColor = activeAccent) {
                        AnimatedContent(
                            targetState = state.mode,
                            transitionSpec = {
                                (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                                    scaleIn(
                                        initialScale = 0.94f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                    ))
                                    .togetherWith(fadeOut() + scaleOut(targetScale = 0.96f))
                            },
                            label = "questContent"
                        ) { mode ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                SystemHeaderRow(
                                    title = when (mode) {
                                        SystemMode.STANDBY -> "QUEST INFO"
                                        SystemMode.ARISE_ACTIVE -> "SHADOW LOCK"
                                        SystemMode.PENALTY -> "NOTIFICATION"
                                    },
                                    accentColor = activeAccent
                                )

                                if (mode == SystemMode.PENALTY) {
                                    Text(
                                        text = buildAnnotatedString {
                                            append("Access to ")
                                            withStyle(
                                                SpanStyle(
                                                    color = SystemColors.TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontStyle = FontStyle.Italic
                                                )
                                            ) {
                                                append(state.interceptedAppName ?: "this app")
                                            }
                                            append(" is sealed. Failure to comply may result in a ")
                                            withStyle(
                                                SpanStyle(
                                                    color = SystemColors.PenaltyRed,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            ) {
                                                append("penalty")
                                            }
                                            append(".")
                                        },
                                        color = SystemColors.TextSecondary,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    )
                                } else {
                                    Text(
                                        text = "GOAL",
                                        color = SystemColors.TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp,
                                        textDecoration = TextDecoration.Underline
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = formattedTime,
                                        color = SystemColors.TextPrimary,
                                        fontSize = 48.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 3.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (mode == SystemMode.ARISE_ACTIVE) {
                                            "Distraction gates sealed. Drag this window to feel spring physics."
                                        } else {
                                            "You have acquired the qualifications to be a Player. Will you accept?"
                                        },
                                        color = SystemColors.TextSecondary,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                AriseSpringButton(
                                    label = when (mode) {
                                        SystemMode.STANDBY -> "ARISE"
                                        SystemMode.ARISE_ACTIVE -> "RELEASE LOCK"
                                        SystemMode.PENALTY -> "RETURN TO QUEST"
                                    },
                                    accentColor = activeAccent,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        when (mode) {
                                            SystemMode.STANDBY -> {
                                                val pkgs = state.blockedApps
                                                    .filter { it.isBlocked }
                                                    .map { it.packageName }
                                                    .toSet()
                                                FocusBlockPrefs.setActive(context, true, pkgs)
                                                state = state.copy(mode = SystemMode.ARISE_ACTIVE)
                                            }
                                            SystemMode.ARISE_ACTIVE -> {
                                                FocusBlockPrefs.setActive(context, false, emptySet())
                                                state = state.copy(
                                                    mode = SystemMode.STANDBY,
                                                    remainingSeconds = state.selectedMinutes * 60
                                                )
                                            }
                                            SystemMode.PENALTY -> {
                                                state = state.copy(
                                                    mode = SystemMode.ARISE_ACTIVE,
                                                    interceptedAppName = null
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item(key = "apps_header") {
                Text(
                    text = "SEALED TARGETS (${state.blockedApps.count { it.isBlocked }})",
                    color = SystemColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(
                items = state.blockedApps,
                key = { it.packageName }
            ) { app ->
                BlockedAppRow(
                    app = app,
                    accentColor = activeAccent,
                    onToggle = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val updated = state.blockedApps.map {
                            if (it.packageName == app.packageName) it.copy(isBlocked = !it.isBlocked) else it
                        }
                        state = state.copy(blockedApps = updated)
                        if (state.mode == SystemMode.ARISE_ACTIVE) {
                            FocusBlockPrefs.setActive(
                                context,
                                true,
                                updated.filter { it.isBlocked }.map { it.packageName }.toSet()
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AriseSpringButton(
    label: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ariseBtnScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .border(1.2.dp, accentColor)
            .background(accentColor.copy(alpha = if (isPressed) 0.32f else 0.16f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = SystemColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp
        )
    }
}

@Composable
private fun BlockedAppRow(
    app: BlockedApp,
    accentColor: Color,
    onToggle: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "appRowScale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (app.isBlocked) accentColor.copy(alpha = 0.8f) else SystemColors.WireframeBorder.copy(alpha = 0.25f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "appRowBorder"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .border(1.dp, borderColor)
            .background(if (app.isBlocked) SystemColors.GlassFillElevated else SystemColors.GlassFill.copy(alpha = 0.55f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onToggle
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = app.label,
                color = SystemColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = app.category.uppercase(Locale.US),
                color = SystemColors.TextSecondary,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp
            )
        }
        Box(
            modifier = Modifier
                .border(0.8.dp, borderColor)
                .background(if (app.isBlocked) accentColor.copy(alpha = 0.22f) else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (app.isBlocked) "SEALED" else "OPEN",
                color = if (app.isBlocked) SystemColors.TextPrimary else SystemColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
    }
}
