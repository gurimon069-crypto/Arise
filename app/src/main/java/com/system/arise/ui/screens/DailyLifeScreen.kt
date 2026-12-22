package com.system.arise.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.ActiveModal
import com.system.arise.data.QuestCategory
import com.system.arise.data.RoutineBlock
import com.system.arise.data.SystemState
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SystemColors
import com.system.arise.theme.SystemPalettes
import com.system.arise.theme.bodyTextStyle
import com.system.arise.ui.components.AnimeSystemWindow
import com.system.arise.ui.components.SystemButton
import com.system.arise.ui.components.SystemChip
import com.system.arise.ui.components.SystemSectionHeader

@Composable
fun DailyLifeScreen(
    state: SystemState,
    onToggleHabit: (String) -> Unit,
    onSetEnergyMood: (Int) -> Unit,
    onCompleteQuest: (String) -> Unit,
    onOpenModal: (ActiveModal) -> Unit
) {
    val palette = LocalSystemVisualConfig.current.activePalette
    var subTab by remember { mutableIntStateOf(0) } // 0=HABITS, 1=ROUTINES, 2=LIFE QUESTS

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = 14.dp)
    ) {
        // 5-Step Energy & Mood Check-In
        AnimeSystemWindow(
            title = "ENERGY CHECK-IN",
            palette = SystemPalettes.QuestAmber,
            headerGlyph = "✦"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("LOW", "DRAINED", "STEADY", "HIGH", "PEAK").forEachIndexed { idx, label ->
                    val level = idx + 1
                    val selected = state.todayEnergyMood == level
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                0.85.dp,
                                if (selected) SystemPalettes.QuestAmber.bright else SystemColors.TextMuted.copy(alpha = 0.5f),
                                RectangleShape
                            )
                            .background(if (selected) SystemPalettes.QuestAmber.mid.copy(alpha = 0.36f) else Color.Transparent)
                            .clickable { onSetEnergyMood(level) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$level",
                                style = bodyTextStyle(12.sp, if (selected) SystemPalettes.QuestAmber.core else SystemColors.TextPrimary, FontWeight.Bold, tabular = true)
                            )
                            Text(
                                text = label.take(4),
                                maxLines = 1,
                                softWrap = false,
                                style = bodyTextStyle(8.5.sp, if (selected) SystemPalettes.QuestAmber.bright else SystemColors.TextSecondary)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("HABITS", "ROUTINES", "LIFE QUESTS").forEachIndexed { idx, label ->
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
                AnimeSystemWindow(title = "DAILY HABITS", palette = palette) {
                    val done = state.habits.count { it.completedToday }
                    SystemSectionHeader("CHECKLIST", palette = palette, trailing = "[ $done / ${state.habits.size} ]")
                    Spacer(modifier = Modifier.height(8.dp))
                    state.habits.forEach { h ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .border(0.75.dp, palette.bright.copy(alpha = if (h.completedToday) 0.25f else 0.45f), RectangleShape)
                                .background(Color(0xFF030B1D).copy(alpha = 0.65f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = h.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = bodyTextStyle(
                                        12.5.sp,
                                        if (h.completedToday) SystemColors.TextSecondary else SystemColors.TextPrimary,
                                        FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = "${h.domain.uppercase()} · [${h.targetStat.code}] · +${h.xpReward} XP · ${h.streak}D STREAK",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = bodyTextStyle(10.sp, SystemColors.TextSecondary, tabular = true)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            SystemButton(
                                text = if (h.completedToday) "DONE" else "LOG",
                                onClick = { onToggleHabit(h.id) },
                                enabled = !h.completedToday,
                                palette = palette,
                                modifier = Modifier.width(68.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SystemButton(
                        text = "+ ADD HABIT",
                        onClick = { onOpenModal(ActiveModal.AddHabit()) },
                        palette = palette,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            1 -> {
                RoutineBlock.entries.forEach { block ->
                    val blockHabits = state.habits.filter { it.routineBlock == block }
                    val blockPalette = when (block) {
                        RoutineBlock.MORNING -> SystemPalettes.QuestAmber
                        RoutineBlock.AFTERNOON -> palette
                        RoutineBlock.NIGHT -> SystemPalettes.MonarchPurple
                    }
                    AnimeSystemWindow(title = "${block.label} ROUTINE", palette = blockPalette) {
                        if (blockHabits.isEmpty()) {
                            Text("No habits assigned to this block.", style = bodyTextStyle(12.sp, SystemColors.TextSecondary))
                        } else {
                            blockHabits.forEach { h ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (h.completedToday) "■ ${h.title}" else "□ ${h.title}",
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = bodyTextStyle(12.5.sp, if (h.completedToday) SystemColors.TextSecondary else SystemColors.TextPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    SystemButton(
                                        text = if (h.completedToday) "OK" else "CHECK",
                                        onClick = { onToggleHabit(h.id) },
                                        enabled = !h.completedToday,
                                        palette = blockPalette,
                                        modifier = Modifier.width(72.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val lifeQuests = state.quests.filter { it.category == QuestCategory.LIFE }
                AnimeSystemWindow(title = "LIFE QUESTS", palette = SystemPalettes.QuestAmber) {
                    if (lifeQuests.isEmpty()) {
                        Text("No active life quests. Create one from Quests.", style = bodyTextStyle(12.sp, SystemColors.TextSecondary))
                    } else {
                        lifeQuests.forEach { q ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(q.title, style = bodyTextStyle(12.5.sp, SystemColors.TextPrimary, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("[${q.difficulty.code}] · +${q.difficulty.xpReward} XP [${q.targetStat.code}]", style = bodyTextStyle(10.5.sp, SystemColors.TextSecondary, tabular = true))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                SystemButton(
                                    text = if (q.completed) "DONE" else "CLAIM",
                                    onClick = { onCompleteQuest(q.id) },
                                    enabled = !q.completed,
                                    palette = SystemPalettes.QuestAmber,
                                    modifier = Modifier.width(74.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
