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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.system.arise.data.ActiveModal
import com.system.arise.data.AppTab
import com.system.arise.data.MultiplierBreakdown
import com.system.arise.data.StatType
import com.system.arise.data.SystemState
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SystemColors
import com.system.arise.theme.SystemPalettes
import com.system.arise.theme.bodyTextStyle
import com.system.arise.theme.glowTextStyle
import com.system.arise.ui.components.AnimeSystemWindow
import com.system.arise.ui.components.HexRankCrest
import com.system.arise.ui.components.SystemButton
import com.system.arise.ui.components.SystemEnergyBar
import com.system.arise.ui.components.SystemSectionHeader
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

@Composable
fun StatusScreen(
    state: SystemState,
    multipliers: MultiplierBreakdown,
    onOpenModal: (ActiveModal) -> Unit,
    onNavigate: (AppTab) -> Unit,
    onCompleteQuest: (String) -> Unit
) {
    val config = LocalSystemVisualConfig.current
    val palette = config.activePalette
    val dailyQuests = state.quests.filter { it.isDailyCore }
    val doneDaily = dailyQuests.count { it.completed }
    val pendingDaily = dailyQuests.size - doneDaily

    val resetCountdown = remember(state.lastActiveDate) {
        val now = LocalDateTime.now()
        val midnight = now.toLocalDate().plusDays(1).atTime(LocalTime.MIDNIGHT)
        val dur = Duration.between(now, midnight)
        val h = dur.toHours().coerceAtLeast(0)
        val m = (dur.toMinutes() % 60).coerceAtLeast(0)
        String.format("%02dh %02dm", h, m)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = 14.dp)
    ) {
        // HERO STATUS WINDOW
        AnimeSystemWindow(
            title = "STATUS",
            palette = palette,
            heroPadding = true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HexRankCrest(
                    rank = state.rank,
                    palette = palette,
                    onClick = { onOpenModal(ActiveModal.RankConstellation) }
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.playerName,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = glowTextStyle(
                                palette = palette,
                                glowStrength = config.textGlow,
                                fontSize = 18.sp,
                                letterSpacing = 0.10.em
                            )
                        )
                        // Clickable Multiplier Badge
                        Box(
                            modifier = Modifier
                                .border(0.85.dp, SystemColors.MultiplierGold, RectangleShape)
                                .background(Color(0xFF281900).copy(alpha = 0.72f))
                                .clickable { onOpenModal(ActiveModal.MultiplierBreakdown) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = String.format("×%.2f", multipliers.globalMultiplier),
                                maxLines = 1,
                                softWrap = false,
                                style = bodyTextStyle(11.sp, SystemColors.MultiplierGold, FontWeight.Bold, tabular = true)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${state.rank.title} ▸ ${state.rank.subtitle}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = bodyTextStyle(11.sp, palette.bright, FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "LV. ${state.level}",
                            style = bodyTextStyle(12.sp, SystemColors.TextPrimary, FontWeight.Bold, tabular = true)
                        )
                        Text(
                            text = "[ ${state.xpIntoLevel} / ${state.xpForNextLevel} XP ]",
                            maxLines = 1,
                            softWrap = false,
                            style = bodyTextStyle(11.sp, SystemColors.TextSecondary, tabular = true)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    SystemEnergyBar(progress = state.levelFraction, palette = palette)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 6-Stat Grid
            SystemSectionHeader(
                title = "ATTRIBUTES",
                palette = palette,
                trailing = "SP: ${state.skillPoints}  ·  STREAK: ${state.streakDays}D"
            )
            Spacer(modifier = Modifier.height(8.dp))

            StatType.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { statType ->
                        val st = state.stats[statType]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(0.75.dp, palette.bright.copy(alpha = 0.42f), RectangleShape)
                                .background(Color(0xFF030B1D).copy(alpha = 0.66f))
                                .clickable { onOpenModal(ActiveModal.StatDetail(statType)) }
                                .padding(horizontal = 9.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "[ ${statType.code} ]",
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        softWrap = false,
                                        style = bodyTextStyle(11.sp, palette.bright, FontWeight.Bold, tabular = true)
                                    )
                                    Text(
                                        text = "LV.${st?.level ?: 1} ${st?.trendGlyph ?: "▸"}",
                                        maxLines = 1,
                                        softWrap = false,
                                        style = bodyTextStyle(10.5.sp, SystemColors.TextPrimary, FontWeight.SemiBold, tabular = true)
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                SystemEnergyBar(
                                    progress = st?.levelProgress ?: 0f,
                                    palette = palette,
                                    height = 5.dp
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(7.dp))
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SystemButton("▸ FOCUS", onClick = { onNavigate(AppTab.STUDY) }, palette = palette, modifier = Modifier.weight(1f), accentFilled = true)
                SystemButton("+ STUDY", onClick = { onOpenModal(ActiveModal.CreateQuest) }, palette = palette, modifier = Modifier.weight(1f))
                SystemButton("+ LIFE", onClick = { onNavigate(AppTab.LIFE) }, palette = SystemPalettes.QuestAmber, modifier = Modifier.weight(1f))
            }
        }

        // WARNING CRIMSON BANNER (when daily quests pending)
        if (pendingDaily > 0) {
            AnimeSystemWindow(
                title = "WARNING",
                palette = SystemPalettes.WarningCrimson,
                headerGlyph = "!"
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("Daily Quest incomplete. ")
                        withStyle(SpanStyle(color = SystemPalettes.WarningCrimson.bright, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold)) {
                            append("$pendingDaily remaining")
                        }
                        append(" before midnight reset — failing triggers a streak ")
                        withStyle(SpanStyle(color = SystemPalettes.WarningCrimson.bright, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold)) {
                            append("penalty.")
                        }
                    },
                    style = bodyTextStyle(12.5.sp, SystemColors.TextPrimary)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (state.streakFreezeAvailable) "FREEZE SHIELD: ARMED" else "FREEZE SHIELD: SPENT",
                        style = bodyTextStyle(10.5.sp, SystemColors.TextSecondary, fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "RESET IN $resetCountdown",
                        style = bodyTextStyle(10.5.sp, SystemPalettes.WarningCrimson.core, FontWeight.Bold, tabular = true)
                    )
                }
            }
        }

        // DAILY QUEST INFO BLOCK (24120.png inspired)
        AnimeSystemWindow(
            title = "QUEST INFO",
            palette = SystemPalettes.QuestAmber,
            headerGlyph = "!"
        ) {
            SystemSectionHeader(
                title = "GOAL",
                palette = SystemPalettes.QuestAmber,
                trailing = "[ $doneDaily / ${dailyQuests.size} ]"
            )
            Spacer(modifier = Modifier.height(8.dp))
            dailyQuests.forEach { q ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = q.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = bodyTextStyle(
                                12.5.sp,
                                if (q.completed) SystemColors.TextSecondary else SystemColors.TextPrimary,
                                FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = "[ ${String.format("%.2f", q.currentProgress)} / ${q.targetAmount} ${q.unit} ]  ·  +${q.difficulty.xpReward} XP [${q.targetStat.code}]",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = bodyTextStyle(10.5.sp, SystemColors.TextSecondary, tabular = true)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SystemButton(
                        text = if (q.completed) "DONE" else "CLAIM",
                        onClick = { onCompleteQuest(q.id) },
                        palette = SystemPalettes.QuestAmber,
                        enabled = !q.completed,
                        modifier = Modifier.width(74.dp)
                    )
                }
            }
        }
    }
}
