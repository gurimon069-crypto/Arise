package com.system.arise.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.AppState
import com.system.arise.data.CardThemePreset
import com.system.arise.data.FlashcardRating
import com.system.arise.data.FocusMode
import com.system.arise.data.FocusTimerState
import com.system.arise.data.RpgEngine
import com.system.arise.ui.components.GlowingText
import com.system.arise.ui.components.MicroTag
import com.system.arise.ui.components.SubPanel
import com.system.arise.ui.components.SysButton
import com.system.arise.ui.components.SystemEnergyBar
import com.system.arise.ui.components.SystemInputField
import com.system.arise.ui.components.SystemWindowBlueprint
import com.system.arise.ui.theme.LocalHudSettings
import com.system.arise.ui.theme.SystemMotion
import com.system.arise.ui.theme.SystemThemeTokens
import java.util.Locale

private enum class StudySubTab(val label: String) {
    TIMER("FOCUS TIMER"),
    SUBJECTS("SUBJECTS"),
    RECALL("RECALL VAULT")
}

@Composable
fun StudyHubWindow(
    state: AppState,
    timer: FocusTimerState,
    onSetMode: (FocusMode) -> Unit,
    onSelectSubject: (String) -> Unit,
    onStartResume: () -> Unit,
    onPause: () -> Unit,
    onRequestAbandon: () -> Unit,
    onCompleteSession: () -> Unit,
    onToggleFullscreen: (Boolean) -> Unit,
    onCompleteTopic: (String) -> Unit,
    onAddSubject: (String, String, Int, Int) -> Unit,
    onRateCard: (String, FlashcardRating) -> Unit,
    onAddFlashcard: (String, String, String) -> Unit
) {
    var subTab by remember { mutableStateOf(StudySubTab.TIMER) }
    val hud = LocalHudSettings.current

    if (timer.isFullscreenOverlay) {
        FocusFullscreenOverlay(
            timer = timer,
            subjectName = state.subjects.find { it.id == timer.subjectId }?.code ?: "GENERAL",
            onStartResume = onStartResume,
            onPause = onPause,
            onComplete = onCompleteSession,
            onExit = { onToggleFullscreen(false) }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // Sub-tab selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StudySubTab.entries.forEach { tab ->
                    Box(modifier = Modifier.weight(1f)) {
                        MicroTag(
                            label = tab.label,
                            theme = CardThemePreset.BLUE,
                            selected = subTab == tab,
                            onClick = { subTab = tab }
                        )
                    }
                }
            }
        }

        when (subTab) {
            StudySubTab.TIMER -> {
                item {
                    SystemWindowBlueprint(
                        title = "FOCUS CORE",
                        theme = CardThemePreset.BLUE,
                        alertSymbol = "◎"
                    ) {
                        // Mode selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FocusMode.entries.forEach { mode ->
                                MicroTag(
                                    label = mode.label,
                                    theme = CardThemePreset.BLUE,
                                    selected = timer.mode == mode,
                                    onClick = { onSetMode(mode) }
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Subject selector
                        if (state.subjects.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                state.subjects.take(3).forEach { subj ->
                                    MicroTag(
                                        label = subj.code,
                                        theme = CardThemePreset.AMBER,
                                        selected = timer.subjectId == subj.id,
                                        onClick = { onSelectSubject(subj.id) }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Glowing circular holographic core
                        val displaySecs = if (timer.mode == FocusMode.STOPWATCH) timer.elapsedSeconds else timer.remainingSeconds
                        val progress = when {
                            timer.mode == FocusMode.STOPWATCH -> ((timer.elapsedSeconds % 3600) / 3600f)
                            timer.totalSeconds <= 0 -> 0f
                            else -> 1f - (timer.remainingSeconds.toFloat() / timer.totalSeconds.toFloat())
                        }
                        HolographicTimerRing(
                            displaySeconds = displaySecs,
                            progress = progress,
                            isRunning = timer.isRunning,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(Modifier.height(10.dp))

                        val estMins = if (timer.mode == FocusMode.STOPWATCH) (timer.elapsedSeconds / 60).coerceAtLeast(1)
                        else timer.mode.defaultMinutes
                        Text(
                            text = "LIVE PREVIEW: +${estMins * 2} INT  •  +${estMins * 3} FOC XP",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            style = SystemThemeTokens.bodyStyle(
                                color = SystemThemeTokens.paletteFor(CardThemePreset.BLUE).bright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                tabularNums = true
                            )
                        )
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!timer.isRunning) {
                                SysButton(
                                    text = if (timer.isPaused) "RESUME" else "INITIATE",
                                    theme = CardThemePreset.BLUE,
                                    filled = true,
                                    modifier = Modifier.weight(1f),
                                    onClick = onStartResume
                                )
                            } else {
                                SysButton(
                                    text = "PAUSE",
                                    theme = CardThemePreset.AMBER,
                                    modifier = Modifier.weight(1f),
                                    onClick = onPause
                                )
                            }
                            SysButton(
                                text = "LOCK IN",
                                theme = CardThemePreset.AMBER,
                                enabled = timer.elapsedSeconds >= 5,
                                modifier = Modifier.weight(1f),
                                onClick = onCompleteSession
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SysButton(
                                text = "FULLSCREEN",
                                theme = hud.themePreset,
                                modifier = Modifier.weight(1f),
                                onClick = { onToggleFullscreen(true) }
                            )
                            SysButton(
                                text = "ABANDON",
                                theme = CardThemePreset.CRIMSON,
                                modifier = Modifier.weight(1f),
                                onClick = onRequestAbandon
                            )
                        }
                    }
                }
            }

            StudySubTab.SUBJECTS -> {
                item {
                    var newName by remember { mutableStateOf("") }
                    var newCode by remember { mutableStateOf("") }
                    var showForm by remember { mutableStateOf(false) }

                    SystemWindowBlueprint(
                        title = "SUBJECT MASTERY",
                        theme = CardThemePreset.BLUE,
                        alertSymbol = "◈",
                        headerTrailing = {
                            MicroTag(
                                label = if (showForm) "CANCEL" else "+ ADD",
                                theme = CardThemePreset.AMBER,
                                selected = showForm,
                                onClick = { showForm = !showForm }
                            )
                        }
                    ) {
                        if (showForm) {
                            SystemInputField(
                                value = newName,
                                onValueChange = { newName = it },
                                placeholder = "Subject Name (e.g. Operating Systems)"
                            )
                            Spacer(Modifier.height(6.dp))
                            SystemInputField(
                                value = newCode,
                                onValueChange = { newCode = it },
                                placeholder = "Code (e.g. CS-402)"
                            )
                            Spacer(Modifier.height(8.dp))
                            SysButton(
                                text = "REGISTER SUBJECT",
                                theme = CardThemePreset.AMBER,
                                filled = true,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    onAddSubject(newName, newCode, 12, 21)
                                    newName = ""
                                    newCode = ""
                                    showForm = false
                                }
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.subjects.forEach { subj ->
                                val cardTheme = if (subj.isWeak) CardThemePreset.CRIMSON else CardThemePreset.BLUE
                                SubPanel(theme = cardTheme, borderAlpha = if (subj.isWeak) 0.65f else 0.38f) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                GlowingText(
                                                    text = subj.code,
                                                    theme = cardTheme,
                                                    fontSize = 11.sp
                                                )
                                                if (subj.isWeak) {
                                                    MicroTag(label = "WEAK", theme = CardThemePreset.CRIMSON, selected = true)
                                                }
                                            }
                                            Text(
                                                text = subj.name,
                                                style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.IceWhite, fontSize = 12.sp)
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "[${String.format(Locale.US, "%.1f", subj.hoursLogged)} / ${String.format(Locale.US, "%.0f", subj.targetHours)}h]  •  [${subj.completedTopics}/${subj.totalTopics} topics]  •  EXAM ${subj.daysToExam}d",
                                                style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, tabularNums = true)
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        SysButton(
                                            text = "+1 TOPIC",
                                            theme = cardTheme,
                                            enabled = subj.completedTopics < subj.totalTopics,
                                            fontSize = 10.sp,
                                            onClick = { onCompleteTopic(subj.id) }
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    SystemEnergyBar(progress = subj.progress, theme = cardTheme, height = 5.dp)
                                }
                            }
                        }
                    }
                }
            }

            StudySubTab.RECALL -> {
                item {
                    val todayEpoch = RpgEngine.todayEpochDay()
                    val dueCards = state.flashcards.filter { it.dueEpochDay <= todayEpoch }
                    var frontText by remember { mutableStateOf("") }
                    var backText by remember { mutableStateOf("") }
                    var showAdd by remember { mutableStateOf(false) }

                    SystemWindowBlueprint(
                        title = "RECALL VAULT",
                        theme = CardThemePreset.MONARCH,
                        alertSymbol = "✧",
                        headerTrailing = {
                            MicroTag(
                                label = if (showAdd) "HIDE" else "+ CARD",
                                theme = CardThemePreset.MONARCH,
                                selected = showAdd,
                                onClick = { showAdd = !showAdd }
                            )
                        }
                    ) {
                        Text(
                            text = "DUE TODAY: [ ${dueCards.size} / ${state.flashcards.size} ]",
                            style = SystemThemeTokens.bodyStyle(
                                color = SystemThemeTokens.paletteFor(CardThemePreset.MONARCH).bright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                tabularNums = true
                            )
                        )

                        if (showAdd) {
                            Spacer(Modifier.height(8.dp))
                            SystemInputField(
                                value = frontText,
                                onValueChange = { frontText = it },
                                placeholder = "Question / Prompt"
                            )
                            Spacer(Modifier.height(6.dp))
                            SystemInputField(
                                value = backText,
                                onValueChange = { backText = it },
                                placeholder = "Answer / Recall Target",
                                singleLine = false,
                                minLines = 2
                            )
                            Spacer(Modifier.height(8.dp))
                            SysButton(
                                text = "ARCHIVE CARD",
                                theme = CardThemePreset.MONARCH,
                                filled = true,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    val subjId = state.subjects.firstOrNull()?.id.orEmpty()
                                    onAddFlashcard(subjId, frontText, backText)
                                    frontText = ""
                                    backText = ""
                                    showAdd = false
                                }
                            )
                        }
                    }
                }

                items(state.flashcards, key = { it.id }) { card ->
                    var revealed by remember(card.id) { mutableStateOf(false) }
                    val isDue = card.dueEpochDay <= RpgEngine.todayEpochDay()
                    SubPanel(
                        theme = if (isDue) CardThemePreset.MONARCH else CardThemePreset.SLATE,
                        borderAlpha = if (isDue) 0.65f else 0.3f,
                        onClick = { revealed = !revealed }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isDue) "[ DUE ]" else "[ SCHEDULED ]",
                                style = SystemThemeTokens.bodyStyle(
                                    color = if (isDue) SystemThemeTokens.paletteFor(CardThemePreset.MONARCH).bright else SystemThemeTokens.SlateLabel,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "REVIEWS: ${card.reviewCount}",
                                style = SystemThemeTokens.bodyStyle(fontSize = 9.sp, tabularNums = true)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        GlowingText(
                            text = card.front,
                            theme = CardThemePreset.MONARCH,
                            fontSize = 13.sp,
                            letterSpacing = 0.3.sp
                        )
                        if (revealed) {
                            Spacer(Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0B051A))
                                    .border(0.8.dp, SystemThemeTokens.paletteFor(CardThemePreset.MONARCH).bright.copy(alpha = 0.4f))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = card.back,
                                    style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.IceWhite, fontSize = 12.sp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                FlashcardRating.entries.forEach { rating ->
                                    val rTheme = when (rating) {
                                        FlashcardRating.AGAIN -> CardThemePreset.CRIMSON
                                        FlashcardRating.HARD -> CardThemePreset.AMBER
                                        FlashcardRating.GOOD -> CardThemePreset.BLUE
                                        FlashcardRating.EASY -> CardThemePreset.MONARCH
                                    }
                                    SysButton(
                                        text = rating.label,
                                        theme = rTheme,
                                        fontSize = 9.sp,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            onRateCard(card.id, rating)
                                            revealed = false
                                        }
                                    )
                                }
                            }
                        } else {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "▸ TAP TO REVEAL ANSWER",
                                style = SystemThemeTokens.bodyStyle(fontSize = 10.sp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(92.dp)) }
    }
}

@Composable
private fun HolographicTimerRing(
    displaySeconds: Int,
    progress: Float,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val hud = LocalHudSettings.current
    val pal = SystemThemeTokens.paletteFor(CardThemePreset.BLUE)
    val animated = SystemMotion.isAnimated(hud.animSpeed) && isRunning

    val pulse = if (animated) {
        val inf = rememberInfiniteTransition(label = "ringPulse")
        val p by inf.animateFloat(
            initialValue = 0.7f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "p"
        )
        p
    } else 0.85f

    val mins = displaySeconds / 60
    val secs = displaySeconds % 60
    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)

    Box(modifier = modifier.size(196.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = size.minDimension * 0.43f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pal.bloom.copy(alpha = 0.25f * pulse), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = size.minDimension * 0.52f
                )
            )
            // Outer dashed-style thin reticle ring
            drawCircle(
                color = pal.bright.copy(alpha = 0.24f),
                radius = r + 10.dp.toPx(),
                style = Stroke(width = 1.dp.toPx())
            )
            // Base track
            drawArc(
                color = Color(0xFF0E2242),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Butt)
            )
            // Active sweep
            drawArc(
                brush = Brush.sweepGradient(listOf(pal.deep, pal.bright, pal.ice, pal.bright)),
                startAngle = -90f,
                sweepAngle = (progress.coerceIn(0f, 1f)) * 360f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Butt)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            GlowingText(
                text = formatted,
                theme = CardThemePreset.BLUE,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                tabularNums = true
            )
            Text(
                text = if (isRunning) "[ LOCKED IN ]" else "[ STANDBY ]",
                style = SystemThemeTokens.bodyStyle(
                    color = if (isRunning) pal.bright else SystemThemeTokens.SlateLabel,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp
                )
            )
        }
    }
}

@Composable
private fun FocusFullscreenOverlay(
    timer: FocusTimerState,
    subjectName: String,
    onStartResume: () -> Unit,
    onPause: () -> Unit,
    onComplete: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF01040A).copy(alpha = 0.96f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            GlowingText(
                text = "[ FOCUS MODE // $subjectName ]",
                theme = CardThemePreset.BLUE,
                fontSize = 14.sp,
                letterSpacing = 2.sp
            )
            val displaySecs = if (timer.mode == FocusMode.STOPWATCH) timer.elapsedSeconds else timer.remainingSeconds
            val progress = if (timer.mode == FocusMode.STOPWATCH) ((timer.elapsedSeconds % 3600) / 3600f)
            else if (timer.totalSeconds <= 0) 0f else 1f - (timer.remainingSeconds.toFloat() / timer.totalSeconds.toFloat())

            HolographicTimerRing(
                displaySeconds = displaySecs,
                progress = progress,
                isRunning = timer.isRunning
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (timer.isRunning) {
                    SysButton(text = "PAUSE", theme = CardThemePreset.AMBER, onClick = onPause)
                } else {
                    SysButton(text = "RESUME", theme = CardThemePreset.BLUE, filled = true, onClick = onStartResume)
                }
                SysButton(text = "LOCK IN", theme = CardThemePreset.AMBER, enabled = timer.elapsedSeconds >= 5, onClick = onComplete)
            }
            SysButton(text = "← EXIT FULLSCREEN", theme = CardThemePreset.SLATE, onClick = onExit)
        }
    }
}
