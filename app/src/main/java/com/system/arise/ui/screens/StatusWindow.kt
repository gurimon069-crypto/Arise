package com.system.arise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.ActiveModal
import com.system.arise.data.AppState
import com.system.arise.data.AppTab
import com.system.arise.data.CardThemePreset
import com.system.arise.data.QuestCategory
import com.system.arise.data.RpgEngine
import com.system.arise.ui.components.GlowingText
import com.system.arise.ui.components.HexRankCrest
import com.system.arise.ui.components.SubPanel
import com.system.arise.ui.components.SysButton
import com.system.arise.ui.components.SystemEnergyBar
import com.system.arise.ui.components.SystemWindowBlueprint
import com.system.arise.ui.theme.LocalHudSettings
import com.system.arise.ui.theme.SystemThemeTokens
import java.util.Locale

@Composable
fun StatusWindow(
    state: AppState,
    onOpenModal: (ActiveModal) -> Unit,
    onNavigate: (AppTab) -> Unit,
    onCompleteQuest: (String) -> Unit
) {
    val hud = LocalHudSettings.current
    val rank = remember(state) { RpgEngine.currentRank(state) }
    val nextRank = remember(state) { RpgEngine.nextRank(state) }
    val level = RpgEngine.playerLevel(state.totalXp)
    val levelCurr = RpgEngine.levelXpCurrent(state.totalXp)
    val levelTarget = RpgEngine.levelXpTarget()
    val mult = remember(state) { RpgEngine.globalMultiplier(state) }
    val urgentUnfinished = remember(state.quests) {
        state.quests.filter { it.isUrgentDaily && !it.isCompleted }
    }
    val dailyQuests = remember(state.quests) {
        state.quests.filter { it.category == QuestCategory.DAILY || it.isUrgentDaily }
    }
    val cardGap = if (hud.compactMode) 10.dp else 14.dp

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(cardGap)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // HERO STATUS CARD
        item {
            SystemWindowBlueprint(
                title = "STATUS",
                theme = hud.themePreset,
                headerTrailing = {
                    val amberPal = SystemThemeTokens.paletteFor(CardThemePreset.AMBER)
                    Box(
                        modifier = Modifier
                            .background(amberPal.deep.copy(alpha = 0.6f))
                            .border(1.dp, amberPal.bright.copy(alpha = 0.9f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onOpenModal(ActiveModal.MultiplierBreakdown) }
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        GlowingText(
                            text = "x${String.format(Locale.US, "%.2f", mult)}",
                            theme = CardThemePreset.AMBER,
                            color = SystemThemeTokens.GoldCore,
                            fontSize = 11.sp,
                            tabularNums = true,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HexRankCrest(
                        rankLetter = if (rank.name == "MONARCH") "M" else rank.name,
                        theme = CardThemePreset.AMBER,
                        sizeDp = 70.dp,
                        onClick = { onOpenModal(ActiveModal.RankConstellation) }
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TITLE // ${rank.displayName}",
                            style = SystemThemeTokens.bodyStyle(
                                color = SystemThemeTokens.GoldBright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            )
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlowingText(
                                text = "LV.$level",
                                theme = hud.themePreset,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                tabularNums = true
                            )
                            Text(
                                text = "[ $levelCurr / $levelTarget XP ]",
                                modifier = Modifier.padding(bottom = 3.dp),
                                style = SystemThemeTokens.bodyStyle(
                                    color = SystemThemeTokens.SlateLabel,
                                    fontSize = 10.sp,
                                    tabularNums = true
                                )
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        SystemEnergyBar(
                            progress = levelCurr.toFloat() / levelTarget.toFloat(),
                            theme = hud.themePreset,
                            height = 7.dp
                        )
                        Spacer(Modifier.height(5.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "STREAK: ${state.streakDays}D  •  FREEZE: ${state.streakFreezes}",
                                style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, tabularNums = true)
                            )
                            Text(
                                text = nextRank?.let { "NEXT: ${it.shortLabel}" } ?: "APEX",
                                style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.GoldBright, fontSize = 10.sp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // 6-STAT PREVIEW GRID (2 columns × 3 rows)
                val chunks = state.attributes.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    chunks.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { stat ->
                                SubPanel(
                                    modifier = Modifier.weight(1f),
                                    theme = hud.themePreset,
                                    borderAlpha = 0.35f,
                                    onClick = { onOpenModal(ActiveModal.StatDetail(stat.type)) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "[ ${stat.type.tag} ]",
                                            style = SystemThemeTokens.bodyStyle(
                                                color = SystemThemeTokens.paletteFor(hud.themePreset).bright,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp
                                            )
                                        )
                                        GlowingText(
                                            text = "${stat.level} ${stat.trendGlyph}",
                                            theme = hud.themePreset,
                                            color = if (stat.weeklyDelta >= 0) SystemThemeTokens.IceWhite else Color(0xFFFF4769),
                                            fontSize = 12.sp,
                                            tabularNums = true
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    SystemEnergyBar(
                                        progress = stat.progress,
                                        theme = hud.themePreset,
                                        height = 4.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // QUICK-LAUNCH BAR
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SysButton(
                    text = "▸ FOCUS",
                    theme = hud.themePreset,
                    filled = true,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(AppTab.STUDY) }
                )
                SysButton(
                    text = "+ STUDY",
                    theme = CardThemePreset.BLUE,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenModal(ActiveModal.QuestCreator(QuestCategory.STUDY)) }
                )
                SysButton(
                    text = "+ LIFE",
                    theme = CardThemePreset.AMBER,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenModal(ActiveModal.QuestCreator(QuestCategory.LIFE)) }
                )
            }
        }

        // CRIMSON WARNING BANNER (when urgent daily objectives remain unfinished)
        if (urgentUnfinished.isNotEmpty()) {
            item {
                SystemWindowBlueprint(
                    title = "WARNING",
                    theme = CardThemePreset.CRIMSON,
                    alertSymbol = "!"
                ) {
                    GlowingText(
                        text = "${urgentUnfinished.size} URGENT DAILY OBJECTIVE(S) REMAIN BEFORE MIDNIGHT RESET",
                        theme = CardThemePreset.CRIMSON,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Missing urgent quests consumes 1 Streak Freeze (${state.streakFreezes} left) or resets your active streak.",
                        style = SystemThemeTokens.bodyStyle(color = Color(0xFFFFB3C1), fontSize = 11.sp)
                    )
                }
            }
        }

        // AMBER DAILY QUEST CARD
        item {
            SystemWindowBlueprint(
                title = "DAILY QUEST",
                theme = CardThemePreset.AMBER,
                alertSymbol = "▸"
            ) {
                if (dailyQuests.isEmpty()) {
                    Text(
                        text = "No daily quests registered.",
                        style = SystemThemeTokens.bodyStyle()
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        dailyQuests.forEach { q ->
                            SubPanel(
                                theme = CardThemePreset.AMBER,
                                borderAlpha = if (q.isCompleted) 0.25f else 0.55f
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        GlowingText(
                                            text = q.title,
                                            theme = CardThemePreset.AMBER,
                                            color = if (q.isCompleted) SystemThemeTokens.SlateLabel else SystemThemeTokens.IceWhite,
                                            fontSize = 12.sp,
                                            letterSpacing = 0.5.sp
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "[${q.currentCount} / ${q.targetCount}]  •  +${q.xpReward} XP [${q.attribute.tag}]",
                                            style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, tabularNums = true)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    SysButton(
                                        text = if (q.isCompleted) "DONE" else "LOG",
                                        theme = CardThemePreset.AMBER,
                                        enabled = !q.isCompleted,
                                        fontSize = 10.sp,
                                        onClick = { onCompleteQuest(q.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // QUICK ARCHIVE / TREE ACCESS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SysButton(
                    text = "ACHIEVEMENTS",
                    theme = CardThemePreset.AMBER,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenModal(ActiveModal.Achievements) }
                )
                SysButton(
                    text = "SKILL TREE",
                    theme = CardThemePreset.MONARCH,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenModal(ActiveModal.SkillTree) }
                )
            }
        }

        item { Spacer(Modifier.height(92.dp)) }
    }
}
