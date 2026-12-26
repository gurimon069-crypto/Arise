package com.arise.focus.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.arise.focus.service.JobChangeRequirement
import com.arise.focus.service.TrainingDungeon
import com.arise.focus.ui.theme.SystemPalette

private val ProgScrim = Color(0xEA020712)
private val ProgGlass = Color(0xF2060C1A)
private val ProgMuted = Color(0xFFA0B4D0)
private val GoldAccent = Color(0xFFFFD84D)
private val CrimsonAccent = Color(0xFFFF385C)

@Composable
fun CustomTrainingDungeonsDialog(
    dungeons: List<TrainingDungeon>,
    palette: SystemPalette,
    onAdd: (name: String, symbol: String, rankName: String, minutes: Int) -> Unit,
    onDelete: (id: String) -> Unit,
    onStart: (TrainingDungeon) -> Unit,
    onDismiss: () -> Unit
) {
    val ranks = remember {
        listOf(
            "Ε" to "E-RANK",
            "Δ" to "D-RANK",
            "Γ" to "C-RANK",
            "Β" to "B-RANK",
            "Α" to "A-RANK",
            "Σ" to "S-RANK"
        )
    }
    val durations = remember { listOf(15, 25, 45, 60, 90) }
    var newName by remember { mutableStateOf("") }
    var selectedRankIdx by remember { mutableIntStateOf(0) }
    var selectedDuration by remember { mutableIntStateOf(25) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ProgScrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(ProgGlass)
                    .border(1.4.dp, palette.core, RoundedCornerShape(4.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(18.dp)
            ) {
                GlowingText(
                    text = "TRAINING DUNGEONS",
                    color = palette.filament,
                    glowColor = palette.core,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Creation form
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.core.copy(alpha = 0.4f), RoundedCornerShape(3.dp))
                        .background(palette.deep.copy(alpha = 0.16f))
                        .padding(12.dp)
                ) {
                    Text("NEW TRAINING GATE", color = palette.highlight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.core.copy(alpha = 0.55f), RoundedCornerShape(2.dp))
                            .background(Color(0xCC040914))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        if (newName.isEmpty()) {
                            Text("Dungeon name (e.g. DSA GRIND)", color = ProgMuted.copy(alpha = 0.55f), fontSize = 12.sp)
                        }
                        BasicTextField(
                            value = newName,
                            onValueChange = { if (it.length <= 28) newName = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                            cursorBrush = SolidColor(palette.highlight),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(5.dp)) {
                        ranks.forEachIndexed { idx, pair ->
                            val sel = idx == selectedRankIdx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, if (sel) GoldAccent else palette.core.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                                    .background(if (sel) GoldAccent.copy(alpha = 0.18f) else Color.Transparent)
                                    .clickable { selectedRankIdx = idx }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(pair.first, color = if (sel) GoldAccent else ProgMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(5.dp)) {
                        durations.forEach { d ->
                            val sel = d == selectedDuration
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, if (sel) palette.highlight else palette.core.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                                    .background(if (sel) palette.core.copy(alpha = 0.25f) else Color.Transparent)
                                    .clickable { selectedDuration = d }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${d}m", color = if (sel) palette.filament else ProgMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SystemActionButton(
                        label = "+ CREATE DUNGEON",
                        palette = palette,
                        onClick = {
                            val r = ranks[selectedRankIdx]
                            onAdd(newName, r.first, r.second, selectedDuration)
                            newName = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        height = 40.dp,
                        showDiamonds = false
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (dungeons.isEmpty()) {
                        Text(
                            text = "No custom training dungeons yet.",
                            color = ProgMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        )
                    } else {
                        dungeons.forEach { d ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, palette.core.copy(alpha = 0.45f), RoundedCornerShape(3.dp))
                                    .background(palette.deep.copy(alpha = 0.14f))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .border(1.dp, GoldAccent, RoundedCornerShape(2.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(d.rankSymbol, color = GoldAccent, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(d.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text("${d.durationMinutes}m • CLEARED ${d.completedCount}x", color = ProgMuted, fontSize = 10.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, palette.highlight, RoundedCornerShape(2.dp))
                                        .background(palette.core.copy(alpha = 0.2f))
                                        .clickable { onStart(d) }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Text("RUN", color = palette.filament, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, CrimsonAccent.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                                        .clickable { onDelete(d.id) }
                                        .padding(horizontal = 7.dp, vertical = 5.dp)
                                ) {
                                    Text("×", color = CrimsonAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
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

@Composable
fun JobChangeQuestsDialog(
    totalFocusMinutes: Int,
    completedJobQuests: Int,
    nextGate: JobChangeRequirement?,
    unlockedSymbol: String,
    unlockedRank: String,
    allRequirements: List<JobChangeRequirement>,
    palette: SystemPalette,
    onStartTrial: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ProgScrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(ProgGlass)
                    .border(1.4.dp, GoldAccent, RoundedCornerShape(4.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlowingText(
                        text = "JOB CHANGE QUESTS",
                        color = GoldAccent,
                        glowColor = Color(0xFFFF9E00),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.8.sp,
                        blurRadius = 10f
                    )
                    Text(
                        text = "$unlockedSymbol $unlockedRank",
                        color = palette.highlight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (nextGate != null) {
                    val minsOk = totalFocusMinutes >= nextGate.requiredFocusMinutes
                    val jobsOk = completedJobQuests >= nextGate.minJobChangeQuests
                    val minsFrac = (totalFocusMinutes.toFloat() / nextGate.requiredFocusMinutes).coerceIn(0f, 1f)
                    val jobsFrac = (completedJobQuests.toFloat() / nextGate.minJobChangeQuests).coerceIn(0f, 1f)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, GoldAccent.copy(alpha = 0.65f), RoundedCornerShape(3.dp))
                            .background(GoldAccent.copy(alpha = 0.08f))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "NEXT PROMOTION: ${nextGate.toSymbol} ${nextGate.toRank} (MANDATORY)",
                            color = GoldAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "FOCUS TIME: ${totalFocusMinutes}m / ${nextGate.requiredFocusMinutes}m ${if (minsOk) "✓" else ""}",
                            color = if (minsOk) palette.highlight else Color.White,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF1A253B))) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(minsFrac).background(Brush.horizontalGradient(listOf(palette.core, palette.highlight))))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "MIN JOB QUESTS: $completedJobQuests / ${nextGate.minJobChangeQuests} ${if (jobsOk) "✓" else ""}",
                            color = if (jobsOk) GoldAccent else Color.White,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF1A253B))) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(jobsFrac).background(Brush.horizontalGradient(listOf(Color(0xFFFF9E00), GoldAccent))))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SystemActionButton(
                            label = "ENTER ${nextGate.trialTitle} (${nextGate.trialDurationMinutes}m)",
                            palette = palette,
                            onClick = { onStartTrial(nextGate.trialDurationMinutes) },
                            modifier = Modifier.fillMaxWidth(),
                            height = 42.dp,
                            accentOverride = Color(0xFFFFA800),
                            showDiamonds = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allRequirements.forEach { req ->
                        val unlocked = totalFocusMinutes >= req.requiredFocusMinutes && completedJobQuests >= req.minJobChangeQuests
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, if (unlocked) GoldAccent.copy(alpha = 0.6f) else palette.core.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                                .background(if (unlocked) GoldAccent.copy(alpha = 0.08f) else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${req.toSymbol} ${req.toRank}",
                                color = if (unlocked) GoldAccent else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${req.requiredFocusMinutes}m • MIN ${req.minJobChangeQuests} QUESTS",
                                color = if (unlocked) GoldAccent else ProgMuted,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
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
