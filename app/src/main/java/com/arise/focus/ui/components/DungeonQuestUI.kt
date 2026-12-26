package com.arise.focus.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.arise.focus.service.DungeonOutcome
import com.arise.focus.service.DungeonQuest
import com.arise.focus.service.DungeonQuestManager
import com.arise.focus.ui.theme.SystemPalette
import kotlinx.coroutines.delay

private val GateGold = Color(0xFFFFD84D)
private val GateAmber = Color(0xFFFFA800)
private val GateScrim = Color(0xEA020712)
private val GateGlass = Color(0xF2080D1A)
private val CrimsonPenalty = Color(0xFFFF1E42)

@Composable
fun DungeonQuestBanner(
    quest: DungeonQuest?,
    palette: SystemPalette,
    onOpenModal: () -> Unit,
    onScanGate: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (quest == null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(3.dp))
                .background(GateGold.copy(alpha = 0.06f))
                .border(1.dp, GateGold.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                .clickable { onScanGate() }
                .padding(horizontal = 14.dp, vertical = 9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NO ACTIVE DUNGEON GATE",
                    color = Color(0xFFB5C4DC),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp
                )
                GlowingText(
                    text = "SCAN GATE",
                    color = GateGold,
                    glowColor = GateAmber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    blurRadius = 8f
                )
            }
        }
        return
    }

    var remainingMs by remember(quest.id, quest.deadlineMillis) {
        mutableLongStateOf(quest.remainingMillis)
    }
    LaunchedEffect(quest.id, quest.deadlineMillis) {
        while (remainingMs > 0L) {
            delay(1000L)
            remainingMs = (quest.deadlineMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(GateAmber.copy(alpha = 0.16f), Color(0xE6060D1E), GateAmber.copy(alpha = 0.12f))
                )
            )
            .border(1.1.dp, GateGold.copy(alpha = 0.85f), RoundedCornerShape(3.dp))
            .clickable { onOpenModal() }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .border(1.2.dp, GateGold, RoundedCornerShape(3.dp))
                    .background(GateAmber.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                GlowingText(
                    text = quest.rankSymbol,
                    color = GateGold,
                    glowColor = GateAmber,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    blurRadius = 10f
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${quest.rankName} • ${quest.title}",
                    color = GateGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF1A253B))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(quest.progressFraction)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Brush.horizontalGradient(listOf(GateAmber, GateGold)))
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                GlowingText(
                    text = DungeonQuestManager.formatRemaining(remainingMs),
                    color = if (remainingMs < 15 * 60_000L) Color(0xFFFF758F) else GateGold,
                    glowColor = GateAmber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    blurRadius = 8f
                )
                Text(
                    text = "${quest.progressMinutes}/${quest.targetMinutes}m",
                    color = Color(0xFFB5C4DC),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun DungeonQuestDialog(
    quest: DungeonQuest,
    palette: SystemPalette,
    onEnterGate: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.88f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "dqScale"
    )
    var remainingMs by remember(quest.id, quest.deadlineMillis) {
        mutableLongStateOf(quest.remainingMillis)
    }
    LaunchedEffect(quest.id, quest.deadlineMillis) {
        while (remainingMs > 0L) {
            delay(1000L)
            remainingMs = (quest.deadlineMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        }
    }

    val suggestedPreset = when {
        quest.targetMinutes - quest.progressMinutes <= 15 -> 15
        quest.targetMinutes - quest.progressMinutes <= 25 -> 25
        quest.targetMinutes - quest.progressMinutes <= 45 -> 45
        else -> 60
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GateScrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(4.dp))
                    .background(GateGlass)
                    .border(1.4.dp, GateGold, RoundedCornerShape(4.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, GateGold, Color.Transparent)),
                        start = Offset(0f, 1.dp.toPx()),
                        end = Offset(size.width, 1.dp.toPx()),
                        strokeWidth = 1.8.dp.toPx()
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .border(1.dp, GateGold, RoundedCornerShape(2.dp))
                            .background(GateAmber.copy(alpha = 0.16f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "SCHEDULED GRIND • ${quest.rankName}",
                            color = GateGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GlowingText(
                        text = "${quest.rankSymbol}  ${quest.title}",
                        color = GateGold,
                        glowColor = GateAmber,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp,
                        blurRadius = 14f
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    GlowingText(
                        text = DungeonQuestManager.formatRemaining(remainingMs),
                        color = Color.White,
                        glowColor = GateAmber,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        blurRadius = 12f
                    )
                    Text(
                        text = "TIME REMAINING",
                        color = Color(0xFFB5C4DC),
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, GateGold.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                            .background(GateAmber.copy(alpha = 0.06f))
                            .padding(14.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("PROGRESS", color = Color(0xFFB5C4DC), fontSize = 12.sp)
                            Text("${quest.progressMinutes}m / ${quest.targetMinutes}m", color = GateGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("CLEAR BONUS", color = Color(0xFFB5C4DC), fontSize = 12.sp)
                            Text("+${quest.rewardBonusMinutes}m XP", color = palette.highlight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("FAILURE PENALTY", color = Color(0xFFB5C4DC), fontSize = 12.sp)
                            Text("-${quest.penaltyMinutes}m + STREAK 0", color = Color(0xFFFF758F), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    SystemActionButton(
                        label = "ENTER GATE (${suggestedPreset}m)",
                        palette = palette,
                        onClick = { onEnterGate(suggestedPreset) },
                        modifier = Modifier.fillMaxWidth(),
                        height = 46.dp,
                        accentOverride = GateAmber
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SystemActionButton(
                        label = "CLOSE",
                        palette = palette,
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        height = 42.dp,
                        showDiamonds = false
                    )
                }
            }
        }
    }
}

@Composable
fun DungeonOutcomeDialog(
    outcome: DungeonOutcome,
    palette: SystemPalette,
    onDismiss: () -> Unit
) {
    val isCleared = outcome is DungeonOutcome.Cleared
    val accent = if (isCleared) GateGold else CrimsonPenalty
    val badge = if (isCleared) "DUNGEON CLEARED" else "GATE FAILED"
    val title = when (outcome) {
        is DungeonOutcome.Cleared -> "${outcome.quest.rankSymbol} ${outcome.quest.title}"
        is DungeonOutcome.Expired -> "${outcome.quest.rankSymbol} ${outcome.quest.title}"
    }
    val detail = when (outcome) {
        is DungeonOutcome.Cleared -> "Mission completed in time. Bonus +${outcome.quest.rewardBonusMinutes}m focus XP awarded."
        is DungeonOutcome.Expired -> "Deadline expired before completion. Penalty applied: -${outcome.actualDeducted}m XP and streak reset from ${outcome.previousStreak}D to 0D."
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GateScrim)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(GateGlass)
                    .border(1.5.dp, accent, RoundedCornerShape(4.dp))
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .border(1.dp, accent, RoundedCornerShape(2.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badge,
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                GlowingText(
                    text = title,
                    color = Color.White,
                    glowColor = accent,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    blurRadius = 12f
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = detail,
                    color = Color(0xFFD0DCF0),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                SystemActionButton(
                    label = if (isCleared) "CLAIM REWARD" else "ACCEPT PENALTY",
                    palette = palette,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    height = 46.dp,
                    accentOverride = accent
                )
            }
        }
    }
}
