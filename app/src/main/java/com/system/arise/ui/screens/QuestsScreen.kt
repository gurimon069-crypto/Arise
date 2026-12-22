package com.system.arise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.mutableStateOf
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
fun QuestsScreen(
    state: SystemState,
    onCompleteQuest: (String) -> Unit,
    onOpenModal: (ActiveModal) -> Unit
) {
    val palette = LocalSystemVisualConfig.current.activePalette
    var filter by remember { mutableStateOf("ALL") }

    val filteredQuests = remember(state.quests, filter) {
        when (filter) {
            "STUDY" -> state.quests.filter { it.category == QuestCategory.STUDY && !it.completed }
            "LIFE" -> state.quests.filter { it.category == QuestCategory.LIFE && !it.completed }
            "DAILY" -> state.quests.filter { it.isDailyCore }
            "BOSS" -> state.quests.filter { it.category == QuestCategory.BOSS }
            "DONE" -> state.quests.filter { it.completed }
            else -> state.quests
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = 14.dp)
    ) {
        // Quick Overlay Entry Buttons: Achievements + Skill Tree + Create Quest
        AnimeSystemWindow(title = "COMMAND OVERLAYS", palette = SystemPalettes.MonarchPurple, headerGlyph = "◈") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SystemButton(
                    text = "SKILL TREE",
                    onClick = { onOpenModal(ActiveModal.SkillTree) },
                    palette = SystemPalettes.MonarchPurple,
                    accentFilled = true,
                    modifier = Modifier.weight(1f)
                )
                SystemButton(
                    text = "ACHIEVEMENTS",
                    onClick = { onOpenModal(ActiveModal.Achievements) },
                    palette = SystemPalettes.QuestAmber,
                    accentFilled = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            SystemButton(
                text = "+ CREATE NEW QUEST",
                onClick = { onOpenModal(ActiveModal.CreateQuest) },
                palette = palette,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("ALL", "STUDY", "LIFE", "DAILY", "BOSS", "DONE").forEach { f ->
                SystemChip(label = f, selected = filter == f, onClick = { filter = f }, palette = palette)
            }
        }

        AnimeSystemWindow(
            title = "QUEST BOARD",
            palette = if (filter == "BOSS") SystemPalettes.MonarchPurple else palette
        ) {
            val boardPalette = if (filter == "BOSS") SystemPalettes.MonarchPurple else palette
            SystemSectionHeader("OBJECTIVES", palette = boardPalette, trailing = "[ ${filteredQuests.size} ]")
            Spacer(modifier = Modifier.height(8.dp))

            if (filteredQuests.isEmpty()) {
                Text(
                    text = "No quests match [$filter]. Tap '+ CREATE NEW QUEST' to add an objective.",
                    style = bodyTextStyle(12.sp, SystemColors.TextSecondary)
                )
            } else {
                filteredQuests.forEach { q ->
                    val tierPalette = when (q.category) {
                        QuestCategory.BOSS -> SystemPalettes.MonarchPurple
                        QuestCategory.DAILY -> SystemPalettes.QuestAmber
                        else -> boardPalette
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .border(0.75.dp, tierPalette.bright.copy(alpha = if (q.completed) 0.25f else 0.50f), RectangleShape)
                            .background(Color(0xFF030B1D).copy(alpha = 0.65f))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "[${q.difficulty.code}] ${q.title}",
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = bodyTextStyle(
                                    12.5.sp,
                                    if (q.completed) SystemColors.TextSecondary else SystemColors.TextPrimary,
                                    FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "+${q.difficulty.xpReward} XP",
                                maxLines = 1,
                                softWrap = false,
                                style = bodyTextStyle(11.sp, tierPalette.bright, FontWeight.Bold, tabular = true)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = q.description,
                            style = bodyTextStyle(11.5.sp, SystemColors.TextSecondary)
                        )
                        Spacer(modifier = Modifier.height(7.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${q.category.name} · [${q.targetStat.code}] · [ ${String.format("%.1f", q.currentProgress)} / ${q.targetAmount} ${q.unit} ]",
                                style = bodyTextStyle(10.sp, SystemColors.TextSecondary, tabular = true)
                            )
                            SystemButton(
                                text = if (q.completed) "DONE" else "CLAIM",
                                onClick = { onCompleteQuest(q.id) },
                                enabled = !q.completed,
                                palette = tierPalette,
                                modifier = Modifier.width(74.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
