package com.system.arise.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.system.arise.data.ActiveModal
import com.system.arise.data.SystemState
import com.system.arise.data.TimerMode
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SystemColors
import com.system.arise.theme.SystemPalettes
import com.system.arise.theme.bodyTextStyle
import com.system.arise.theme.glowTextStyle
import com.system.arise.ui.components.AnimeSystemWindow
import com.system.arise.ui.components.SystemButton
import com.system.arise.ui.components.SystemChip
import com.system.arise.ui.components.SystemEnergyBar
import com.system.arise.ui.components.SystemSectionHeader
import kotlinx.coroutines.delay

@Composable
fun StudyHubScreen(
    state: SystemState,
    onCompleteFocus: (Int) -> Unit,
    onAdvanceTopic: (String) -> Unit,
    onReviewCard: (String, String) -> Unit,
    onOpenModal: (ActiveModal) -> Unit
) {
    val config = LocalSystemVisualConfig.current
    val palette = config.activePalette
    var subTab by remember { mutableIntStateOf(0) } // 0=TIMER, 1=SUBJECTS, 2=RECALL

    // Focus timer state
    var mode by remember { mutableStateOf(TimerMode.POMODORO) }
    var running by remember { mutableStateOf(false) }
    var secondsLeft by remember(mode) { mutableIntStateOf(mode.defaultMinutes * 60) }
    var elapsedSec by remember(mode) { mutableIntStateOf(0) }

    LaunchedEffect(running, mode) {
        while (running) {
            delay(1000L)
            if (mode == TimerMode.STOPWATCH) {
                elapsedSec += 1
            } else {
                if (secondsLeft > 0) {
                    secondsLeft -= 1
                    elapsedSec += 1
                } else {
                    running = false
                    onCompleteFocus(mode.defaultMinutes)
                    secondsLeft = mode.defaultMinutes * 60
                    elapsedSec = 0
                }
            }
        }
    }

    var cardIdx by remember { mutableIntStateOf(0) }
    var revealAnswer by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = 14.dp)
    ) {
        // Sub-tab selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("FOCUS TIMER", "SUBJECTS", "RECALL VAULT").forEachIndexed { idx, label ->
                SystemChip(
                    label = label,
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (subTab) {
            0 -> {
                AnimeSystemWindow(title = "FOCUS CHAMBER", palette = palette, heroPadding = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TimerMode.entries.forEach { m ->
                            SystemChip(
                                label = m.label,
                                selected = mode == m,
                                onClick = {
                                    running = false
                                    mode = m
                                    elapsedSec = 0
                                },
                                palette = palette,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Glowing circular holographic Focus Timer
                    val total = (mode.defaultMinutes * 60).coerceAtLeast(1)
                    val progress = if (mode == TimerMode.STOPWATCH) {
                        ((elapsedSec % 3600) / 3600f)
                    } else {
                        ((total - secondsLeft).toFloat() / total).coerceIn(0f, 1f)
                    }
                    val displaySec = if (mode == TimerMode.STOPWATCH) elapsedSec else secondsLeft
                    val mm = displaySec / 60
                    val ss = displaySec % 60

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(190.dp)) {
                            val stroke = 8.dp.toPx()
                            val inset = stroke * 1.4f
                            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                            drawArc(
                                color = palette.deep.copy(alpha = 0.55f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(stroke)
                            )
                            drawArc(
                                color = palette.bright,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(stroke, cap = StrokeCap.Butt)
                            )
                            // Inner hairline ring
                            drawCircle(
                                color = palette.core.copy(alpha = 0.35f),
                                radius = size.minDimension * 0.37f,
                                style = Stroke(1.dp.toPx())
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format("%02d:%02d", mm, ss),
                                style = glowTextStyle(
                                    palette = palette,
                                    glowStrength = config.textGlow,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.06.em,
                                    tabular = true
                                )
                            )
                            Text(
                                text = if (running) "ACTIVE · +INT / +FOC" else "READY",
                                style = bodyTextStyle(10.5.sp, palette.bright, FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SystemButton(
                            text = if (running) "PAUSE" else "START",
                            onClick = { running = !running },
                            palette = palette,
                            accentFilled = true,
                            modifier = Modifier.weight(1f)
                        )
                        SystemButton(
                            text = "LOG SPRINT",
                            onClick = {
                                running = false
                                val mins = (elapsedSec / 60).coerceAtLeast(if (mode == TimerMode.STOPWATCH) 5 else mode.defaultMinutes)
                                onCompleteFocus(mins)
                                elapsedSec = 0
                                secondsLeft = mode.defaultMinutes * 60
                            },
                            palette = SystemPalettes.QuestAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "COMPLETED SESSIONS: ${state.focusSessionsCompleted}  ·  TOTAL STUDY: ${state.totalStudyMinutes} min",
                        style = bodyTextStyle(11.sp, SystemColors.TextSecondary, tabular = true)
                    )
                }
            }

            1 -> {
                AnimeSystemWindow(title = "SUBJECT MASTERY", palette = palette) {
                    SystemSectionHeader(
                        title = "COURSES",
                        palette = palette,
                        trailing = "[ ${state.subjects.size} ]"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    state.subjects.forEach { sub ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .border(0.75.dp, palette.bright.copy(alpha = 0.40f), RectangleShape)
                                .background(Color(0xFF030B1D).copy(alpha = 0.65f))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = sub.name,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = bodyTextStyle(13.sp, SystemColors.TextPrimary, FontWeight.Bold)
                                )
                                Text(
                                    text = "[ ${sub.masteredTopics}/${sub.totalTopics} ]",
                                    maxLines = 1,
                                    softWrap = false,
                                    style = bodyTextStyle(11.sp, palette.core, FontWeight.Bold, tabular = true)
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            SystemEnergyBar(progress = sub.masteryFraction, palette = palette, height = 6.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "LOGGED: ${String.format("%.1f", sub.hoursLogged)}h" +
                                        if (sub.examDateIso.isNotBlank()) " · EXAM ${sub.examDateIso}" else "",
                                    style = bodyTextStyle(10.5.sp, SystemColors.TextSecondary, tabular = true)
                                )
                                SystemButton(
                                    text = if (sub.masteredTopics >= sub.totalTopics) "MAX" else "+ TOPIC",
                                    onClick = { onAdvanceTopic(sub.id) },
                                    palette = palette,
                                    enabled = sub.masteredTopics < sub.totalTopics,
                                    modifier = Modifier.width(84.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SystemButton(
                        text = "+ ADD SUBJECT",
                        onClick = { onOpenModal(ActiveModal.AddSubject()) },
                        palette = palette,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            else -> {
                AnimeSystemWindow(title = "RECALL VAULT", palette = SystemPalettes.MonarchPurple) {
                    val cards = state.flashcards
                    if (cards.isEmpty()) {
                        Text("No flashcards yet. Add your first recall prompt below.", style = bodyTextStyle(12.5.sp, SystemColors.TextSecondary))
                    } else {
                        val safeIdx = cardIdx % cards.size
                        val card = cards[safeIdx]
                        SystemSectionHeader(
                            title = "ACTIVE RECALL",
                            palette = SystemPalettes.MonarchPurple,
                            trailing = "[ ${safeIdx + 1} / ${cards.size} ]"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.9.dp, SystemPalettes.MonarchPurple.bright.copy(alpha = 0.72f), RectangleShape)
                                .background(Color(0xFF0E041C).copy(alpha = 0.85f))
                                .clickable { revealAnswer = !revealAnswer }
                                .padding(16.dp)
                        ) {
                            Column {
                                Text(
                                    text = if (revealAnswer) "ANSWER" else "PROMPT (TAP TO REVEAL)",
                                    style = bodyTextStyle(10.sp, SystemPalettes.MonarchPurple.bright, FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (revealAnswer) card.answer else card.prompt,
                                    style = bodyTextStyle(14.sp, SystemColors.TextPrimary, FontWeight.Medium)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "REVIEWS: ${card.reviews}  ·  INTERVAL: ${card.intervalDays}D",
                                    style = bodyTextStyle(10.sp, SystemColors.TextSecondary, tabular = true)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            listOf("AGAIN", "HARD", "GOOD", "EASY").forEach { rating ->
                                SystemButton(
                                    text = rating,
                                    onClick = {
                                        onReviewCard(card.id, rating)
                                        revealAnswer = false
                                        cardIdx = (safeIdx + 1) % cards.size
                                    },
                                    palette = if (rating == "AGAIN") SystemPalettes.WarningCrimson else SystemPalettes.MonarchPurple,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SystemButton(
                        text = "+ ADD FLASHCARD",
                        onClick = {
                            onOpenModal(ActiveModal.AddFlashcard(state.subjects.firstOrNull()?.id ?: ""))
                        },
                        palette = SystemPalettes.MonarchPurple,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
