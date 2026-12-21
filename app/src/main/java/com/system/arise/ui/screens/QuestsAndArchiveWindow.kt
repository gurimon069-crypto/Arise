package com.system.arise.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.ActiveModal
import com.system.arise.data.AppState
import com.system.arise.data.CardThemePreset
import com.system.arise.data.QuestCategory
import com.system.arise.ui.components.GlowingText
import com.system.arise.ui.components.MicroTag
import com.system.arise.ui.components.SubPanel
import com.system.arise.ui.components.SysButton
import com.system.arise.ui.components.SystemEnergyBar
import com.system.arise.ui.components.SystemWindowBlueprint
import com.system.arise.ui.theme.SystemThemeTokens

private enum class QuestFilter(val label: String) {
    ALL("ALL"),
    STUDY("STUDY"),
    LIFE("LIFE"),
    DAILY("DAILY"),
    BOSS("BOSS"),
    DONE("DONE")
}

@Composable
fun QuestsAndArchiveWindow(
    state: AppState,
    onProgressQuest: (String) -> Unit,
    onDeleteQuest: (String) -> Unit,
    onOpenModal: (ActiveModal) -> Unit
) {
    var filter by remember { mutableStateOf(QuestFilter.ALL) }

    val filtered = remember(state.quests, filter) {
        when (filter) {
            QuestFilter.ALL -> state.quests
            QuestFilter.STUDY -> state.quests.filter { it.category == QuestCategory.STUDY }
            QuestFilter.LIFE -> state.quests.filter { it.category == QuestCategory.LIFE }
            QuestFilter.DAILY -> state.quests.filter { it.category == QuestCategory.DAILY || it.isUrgentDaily }
            QuestFilter.BOSS -> state.quests.filter { it.category == QuestCategory.BOSS }
            QuestFilter.DONE -> state.quests.filter { it.isCompleted }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // QUICK ARCHIVE MODAL LAUNCHERS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SysButton(
                    text = "ACHIEVEMENTS",
                    theme = CardThemePreset.AMBER,
                    filled = true,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenModal(ActiveModal.Achievements) }
                )
                SysButton(
                    text = "SKILL TREE",
                    theme = CardThemePreset.MONARCH,
                    filled = true,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenModal(ActiveModal.SkillTree) }
                )
            }
        }

        // QUEST BOARD HEADER & FILTERS
        item {
            SystemWindowBlueprint(
                title = "QUEST BOARD",
                theme = CardThemePreset.BLUE,
                alertSymbol = "▣",
                headerTrailing = {
                    MicroTag(
                        label = "+ NEW",
                        theme = CardThemePreset.AMBER,
                        selected = true,
                        onClick = { onOpenModal(ActiveModal.QuestCreator(QuestCategory.STUDY)) }
                    )
                }
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(QuestFilter.entries) { f ->
                        MicroTag(
                            label = f.label,
                            theme = when (f) {
                                QuestFilter.BOSS -> CardThemePreset.MONARCH
                                QuestFilter.DAILY -> CardThemePreset.AMBER
                                else -> CardThemePreset.BLUE
                            },
                            selected = filter == f,
                            onClick = { filter = f }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                SubPanel(theme = CardThemePreset.SLATE) {
                    Text(
                        text = "No quests match [${filter.label}]. Tap + NEW to register one.",
                        style = SystemThemeTokens.bodyStyle()
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { q ->
                val theme = when {
                    q.isCompleted -> CardThemePreset.SLATE
                    q.category == QuestCategory.BOSS -> CardThemePreset.MONARCH
                    q.isUrgentDaily -> CardThemePreset.AMBER
                    else -> q.difficulty.theme
                }
                SubPanel(theme = theme, borderAlpha = if (q.isCompleted) 0.25f else 0.6f) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MicroTag(label = "RANK ${q.difficulty.code}", theme = theme, selected = !q.isCompleted)
                            MicroTag(label = q.category.label, theme = theme)
                            MicroTag(label = "[ ${q.attribute.tag} ]", theme = theme)
                        }
                        Text(
                            text = "+${q.xpReward} XP",
                            style = SystemThemeTokens.bodyStyle(
                                color = SystemThemeTokens.GoldBright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                tabularNums = true
                            )
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    GlowingText(
                        text = q.title,
                        theme = theme,
                        color = if (q.isCompleted) SystemThemeTokens.SlateLabel else SystemThemeTokens.IceWhite,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = q.description,
                        style = SystemThemeTokens.bodyStyle(fontSize = 10.sp)
                    )
                    Spacer(Modifier.height(6.dp))
                    if (q.targetCount > 1) {
                        SystemEnergyBar(
                            progress = q.currentCount.toFloat() / q.targetCount.toFloat(),
                            theme = theme,
                            height = 5.dp
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "[${q.currentCount} / ${q.targetCount}]",
                            style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, tabularNums = true)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SysButton(
                                text = "DEL",
                                theme = CardThemePreset.CRIMSON,
                                fontSize = 9.sp,
                                onClick = { onDeleteQuest(q.id) }
                            )
                            SysButton(
                                text = if (q.isCompleted) "CLEARED" else if (q.targetCount > 1) "+1 STEP" else "COMPLETE",
                                theme = theme,
                                enabled = !q.isCompleted,
                                fontSize = 9.sp,
                                onClick = { onProgressQuest(q.id) }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(92.dp)) }
    }
}
