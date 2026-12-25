package com.arise.focus.ui.screens

import android.graphics.BlurMaskFilter
import android.graphics.Paint as AndroidPaint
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.arise.focus.BuildConfig
import com.arise.focus.data.AchievementTitle
import com.arise.focus.data.AriseTab
import com.arise.focus.data.BlockedApp
import com.arise.focus.data.FocusUiState
import com.arise.focus.data.GrowthPoint
import com.arise.focus.data.PlayerStat
import com.arise.focus.data.SystemMode
import com.arise.focus.data.achievementTitles
import com.arise.focus.data.defaultGrowthHistory
import com.arise.focus.data.defaultPlayerStats
import com.arise.focus.data.rankTiers
import com.arise.focus.service.FocusBlockPrefs
import com.arise.focus.ui.components.GlowingText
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
                completedQuests = state.completedQuests + 1,
                totalFocusMinutes = state.totalFocusMinutes + state.selectedMinutes,
                remainingSeconds = state.selectedMinutes * 60
            )
        }
    }

    // Interactive Rank Ladder Pop-Up Window
    if (state.showRankWindow) {
        RankWindowDialog(
            totalMinutes = state.totalFocusMinutes,
            accentColor = activeAccent,
            onDismiss = { state = state.copy(showRankWindow = false) }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemColors.VoidBlack)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            activeAccent.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.2f),
                        radius = size.width * 0.95f
                    )
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Persistent Holographic Top Status Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .graphicsLayer {
                    alpha = entranceProgress.value
                    translationY = (1f - entranceProgress.value) * -28f
                }
                .border(0.9.dp, activeAccent.copy(alpha = 0.65f))
                .background(SystemColors.GlassFill)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    state = state.copy(showRankWindow = true)
                }
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                GlowingText(
                    text = "STATUS // ${state.rankLabel}",
                    color = SystemColors.CoreCyan,
                    glowColor = activeAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    blurRadius = 12f
                )
                GlowingText(
                    text = "LEVEL ${state.playerLevel}",
                    glowColor = activeAccent,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    blurRadius = 14f
                )
            }
            Column(
                modifier = Modifier.width(120.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = if (state.mode == SystemMode.ARISE_ACTIVE) "FOCUS LOCKED" else "TAP FOR RANKS",
                    color = SystemColors.TextSecondary,
                    fontSize = 9.sp,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { state.xpProgress },
                    color = SystemColors.CoreCyan,
                    trackColor = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
            }
        }

        // Animated Main Tab Content
        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = state.currentTab,
                transitionSpec = {
                    val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                    (slideInHorizontally(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) { it / 4 * direction } + fadeIn())
                        .togetherWith(
                            slideOutHorizontally { -it / 4 * direction } + fadeOut()
                        )
                },
                label = "tabTransition"
            ) { tab ->
                when (tab) {
                    AriseTab.QUEST -> QuestTabContent(
                        state = state,
                        activeAccent = activeAccent,
                        onActionClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            when (state.mode) {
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
                        },
                        onToggleApp = { app ->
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

                    AriseTab.GROWTH -> GrowthTabContent(
                        state = state,
                        activeAccent = activeAccent,
                        onOpenRankWindow = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            state = state.copy(showRankWindow = true)
                        }
                    )

                    AriseTab.CREDITS -> CreditsTabContent(
                        activeAccent = activeAccent
                    )
                }
            }
        }

        AriseBottomNavBar(
            selectedTab = state.currentTab,
            accentColor = activeAccent,
            onSelectTab = { newTab ->
                if (state.currentTab != newTab) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    state = state.copy(currentTab = newTab)
                }
            }
        )
    }
}

@Composable
private fun RankWindowDialog(
    totalMinutes: Int,
    accentColor: Color,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        SystemGlassPanel(accentColor = accentColor, enableSpringTilt = false) {
            SystemHeaderRow(title = "RANK SYSTEM", accentColor = accentColor)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rankTiers.forEach { tier ->
                    val unlocked = totalMinutes >= tier.minMinutes
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                0.8.dp,
                                if (unlocked) accentColor.copy(alpha = 0.85f) else SystemColors.WireframeBorder.copy(alpha = 0.25f)
                            )
                            .background(if (unlocked) accentColor.copy(alpha = 0.16f) else Color.Transparent)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            GlowingText(
                                text = tier.code,
                                color = if (unlocked) SystemColors.TextPrimary else SystemColors.TextSecondary,
                                glowColor = if (unlocked) accentColor else Color.Transparent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                blurRadius = 10f
                            )
                            Text(
                                text = "${tier.title} • ${tier.perk}",
                                color = SystemColors.TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                        Text(
                            text = if (unlocked) "UNLOCKED" else "${tier.minMinutes / 60}H",
                            color = if (unlocked) SystemColors.CoreCyan else SystemColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            AriseSpringButton(
                label = "CLOSE",
                accentColor = accentColor,
                onClick = onDismiss
            )
        }
    }
}

@Composable
private fun QuestTabContent(
    state: FocusUiState,
    activeAccent: Color,
    onActionClick: () -> Unit,
    onToggleApp: (BlockedApp) -> Unit
) {
    val minutes = state.remainingSeconds / 60
    val seconds = state.remainingSeconds % 60
    val formattedTime = remember(minutes, seconds) {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "quest_panel") {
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
                                lineHeight = 20.sp,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            GlowingText(
                                text = "GOAL",
                                glowColor = activeAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.4.sp,
                                textDecoration = TextDecoration.Underline,
                                blurRadius = 12f
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            GlowingText(
                                text = formattedTime,
                                glowColor = activeAccent,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 3.sp,
                                blurRadius = 22f
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (mode == SystemMode.ARISE_ACTIVE) {
                                    "Distraction gates sealed. Drag this window for spring recoil."
                                } else {
                                    "You have acquired the qualifications to be a Player. Will you accept?"
                                },
                                color = SystemColors.TextSecondary,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        AriseSpringButton(
                            label = when (mode) {
                                SystemMode.STANDBY -> "ARISE"
                                SystemMode.ARISE_ACTIVE -> "RELEASE LOCK"
                                SystemMode.PENALTY -> "RETURN TO QUEST"
                            },
                            accentColor = activeAccent,
                            onClick = onActionClick
                        )
                    }
                }
            }
        }

        item(key = "apps_header") {
            GlowingText(
                text = "SEALED TARGETS (${state.blockedApps.count { it.isBlocked }})",
                color = SystemColors.TextSecondary,
                glowColor = activeAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                blurRadius = 8f,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        items(
            items = state.blockedApps,
            key = { it.packageName }
        ) { app ->
            Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                BlockedAppRow(
                    app = app,
                    accentColor = activeAccent,
                    onToggle = { onToggleApp(app) }
                )
            }
        }
    }
}

@Composable
private fun GrowthTabContent(
    state: FocusUiState,
    activeAccent: Color,
    onOpenRankWindow: () -> Unit
) {
    val stats = remember(state.playerLevel) { defaultPlayerStats(state.playerLevel) }
    val chartPoints = remember { defaultGrowthHistory() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Main Growth Stats + Clickable Rank Badge
        item(key = "growth_panel") {
            SystemGlassPanel(accentColor = activeAccent) {
                SystemHeaderRow(title = "GROWTH", accentColor = activeAccent)

                // Interactive Rank Button opening the Rank System window
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, activeAccent.copy(alpha = 0.85f))
                        .background(activeAccent.copy(alpha = 0.14f))
                        .clickable { onOpenRankWindow() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        GlowingText(
                            text = "${state.currentRank.code} • ${state.currentRank.title}",
                            glowColor = activeAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            blurRadius = 12f
                        )
                        Text(
                            text = "Tap to open Rank System Window",
                            color = SystemColors.TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                    GlowingText(
                        text = "VIEW ▶",
                        color = SystemColors.CoreCyan,
                        glowColor = activeAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        blurRadius = 10f
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricBox("STREAK", "${state.streakDays}D", activeAccent)
                    MetricBox("QUESTS", "${state.completedQuests}", activeAccent)
                    MetricBox("SEALED", "${state.totalFocusMinutes}m", activeAccent)
                }

                Spacer(modifier = Modifier.height(16.dp))

                stats.forEach { stat ->
                    StatProgressRow(stat = stat, accentColor = activeAccent)
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // 2. Glowing Focus Growth Chart
        item(key = "growth_chart") {
            SystemGlassPanel(accentColor = activeAccent) {
                GlowingText(
                    text = "WEEKLY FOCUS CURVE",
                    glowColor = activeAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    blurRadius = 14f
                )
                Spacer(modifier = Modifier.height(12.dp))
                GlowingGrowthChart(points = chartPoints, accentColor = activeAccent)
            }
        }

        // 3. Achievement Titles for Study Time
        item(key = "titles_panel") {
            SystemGlassPanel(accentColor = activeAccent) {
                GlowingText(
                    text = "ACHIEVEMENT TITLES",
                    glowColor = activeAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    blurRadius = 14f
                )
                Spacer(modifier = Modifier.height(12.dp))
                achievementTitles.forEach { title ->
                    AchievementTitleRow(
                        title = title,
                        currentMinutes = state.totalFocusMinutes,
                        accentColor = activeAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun GlowingGrowthChart(
    points: List<GrowthPoint>,
    accentColor: Color
) {
    val maxVal = (points.maxOfOrNull { it.minutes } ?: 100f).coerceAtLeast(1f)
    val glowPaint = remember {
        AndroidPaint().apply {
            isAntiAlias = true
            style = AndroidPaint.Style.STROKE
            strokeWidth = 7f
            maskFilter = BlurMaskFilter(16f, BlurMaskFilter.Blur.NORMAL)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(horizontal = 4.dp, vertical = 8.dp)
        ) {
            val w = size.width
            val h = size.height
            val stepX = if (points.size > 1) w / (points.size - 1) else w

            // Subtle holographic gridlines
            for (i in 0..3) {
                val gy = h * (i / 3f)
                drawLine(
                    color = accentColor.copy(alpha = 0.14f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = points.mapIndexed { idx, p ->
                Offset(
                    x = idx * stepX,
                    y = h - (p.minutes / maxVal) * (h * 0.85f)
                )
            }

            val linePath = Path()
            val fillPath = Path()
            val nativePath = android.graphics.Path()

            coords.forEachIndexed { idx, pt ->
                if (idx == 0) {
                    linePath.moveTo(pt.x, pt.y)
                    fillPath.moveTo(pt.x, h)
                    fillPath.lineTo(pt.x, pt.y)
                    nativePath.moveTo(pt.x, pt.y)
                } else {
                    val prev = coords[idx - 1]
                    val cx = (prev.x + pt.x) * 0.5f
                    linePath.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                    fillPath.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                    nativePath.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                }
            }
            fillPath.lineTo(coords.last().x, h)
            fillPath.close()

            // Area gradient under curve
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.34f),
                        Color.Transparent
                    )
                )
            )

            // Optical neon glow under the curve line
            drawIntoCanvas { canvas ->
                glowPaint.color = accentColor.toArgb()
                canvas.nativeCanvas.drawPath(nativePath, glowPaint)
            }

            // Sharp glowing white-cyan curve line
            drawPath(
                path = linePath,
                color = SystemColors.PlasmaWhite,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Glowing milestone dots
            coords.forEach { pt ->
                drawCircle(color = accentColor.copy(alpha = 0.5f), radius = 9.dp.toPx(), center = pt)
                drawCircle(color = SystemColors.CoreCyan, radius = 4.5.dp.toPx(), center = pt)
                drawCircle(color = SystemColors.PlasmaWhite, radius = 2.dp.toPx(), center = pt)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { p ->
                Text(
                    text = p.dayLabel,
                    color = SystemColors.TextSecondary,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun AchievementTitleRow(
    title: AchievementTitle,
    currentMinutes: Int,
    accentColor: Color
) {
    val unlocked = currentMinutes >= title.requirementMinutes
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                0.8.dp,
                if (unlocked) accentColor.copy(alpha = 0.78f) else SystemColors.WireframeBorder.copy(alpha = 0.22f)
            )
            .background(if (unlocked) accentColor.copy(alpha = 0.14f) else Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            GlowingText(
                text = title.name,
                color = if (unlocked) SystemColors.TextPrimary else SystemColors.TextSecondary,
                glowColor = if (unlocked) accentColor else Color.Transparent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                blurRadius = 10f
            )
            Text(
                text = title.subtitle,
                color = SystemColors.TextSecondary,
                fontSize = 10.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (unlocked) "EARNED" else "${title.requirementMinutes}m",
            color = if (unlocked) SystemColors.CoreCyan else SystemColors.TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun MetricBox(label: String, value: String, accentColor: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .border(0.8.dp, accentColor.copy(alpha = 0.55f))
            .background(accentColor.copy(alpha = 0.1f))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        GlowingText(
            text = value,
            glowColor = accentColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            blurRadius = 12f
        )
        Text(
            text = label,
            color = SystemColors.TextSecondary,
            fontSize = 9.sp,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
private fun StatProgressRow(stat: PlayerStat, accentColor: Color) {
    val animatedProgress by animateFloatAsState(
        targetValue = stat.progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "stat_${stat.code}"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${stat.code} // ${stat.label.uppercase(Locale.US)}",
                color = SystemColors.TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            GlowingText(
                text = "${stat.value}",
                color = SystemColors.CoreCyan,
                glowColor = accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                blurRadius = 10f
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            color = SystemColors.CoreCyan,
            trackColor = Color.White.copy(alpha = 0.12f),
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
        )
    }
}

@Composable
private fun CreditsTabContent(activeAccent: Color) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "credits_panel") {
            SystemGlassPanel(accentColor = activeAccent) {
                SystemHeaderRow(title = "CREDITS", accentColor = activeAccent)

                CreditRow("SYSTEM", "Arise Focus")
                CreditRow("VERSION", "v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})")
                CreditRow("UI ENGINE", "Jetpack Compose + Material 3")
                CreditRow("PHYSICS", "Interactive Spring Engine")
                CreditRow("OPTICS", "Gaussian Neon + Caustics")
                CreditRow("PIPELINE", "Termux ARM64 → GitHub CI")

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "This system is designed to assist the development of the Player.",
                    color = SystemColors.TextSecondary,
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CreditRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = SystemColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            color = SystemColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AriseBottomNavBar(
    selectedTab: AriseTab,
    accentColor: Color,
    onSelectTab: (AriseTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .border(1.dp, accentColor.copy(alpha = 0.65f))
            .background(Color(0xE6051123))
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        AriseTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (isPressed) 0.9f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "navScale_${tab.name}"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onSelectTab(tab) }
                    )
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(if (isSelected) 38.dp else 0.dp)
                        .height(2.5.dp)
                        .background(if (isSelected) SystemColors.CoreCyan else Color.Transparent)
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlowingText(
                    text = tab.title,
                    color = if (isSelected) SystemColors.TextPrimary else SystemColors.TextSecondary,
                    glowColor = if (isSelected) accentColor else Color.Transparent,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                    letterSpacing = 2.sp,
                    blurRadius = 12f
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
            .border(1.2.dp, SystemColors.CoreCyan.copy(alpha = 0.9f))
            .background(accentColor.copy(alpha = if (isPressed) 0.4f else 0.2f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        GlowingText(
            text = label,
            glowColor = accentColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp,
            blurRadius = 16f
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
        targetValue = if (app.isBlocked) accentColor.copy(alpha = 0.85f) else SystemColors.WireframeBorder.copy(alpha = 0.25f),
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
                .background(if (app.isBlocked) accentColor.copy(alpha = 0.24f) else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            GlowingText(
                text = if (app.isBlocked) "SEALED" else "OPEN",
                color = if (app.isBlocked) SystemColors.TextPrimary else SystemColors.TextSecondary,
                glowColor = if (app.isBlocked) accentColor else Color.Transparent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                blurRadius = 8f
            )
        }
    }
}
