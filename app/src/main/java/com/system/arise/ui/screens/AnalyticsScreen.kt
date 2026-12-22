package com.system.arise.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.DiagnosticIssue
import com.system.arise.data.MultiplierBreakdown
import com.system.arise.data.QuestCategory
import com.system.arise.data.QuestDifficulty
import com.system.arise.data.StatType
import com.system.arise.data.SystemState
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SystemColors
import com.system.arise.theme.SystemPalettes
import com.system.arise.theme.bodyTextStyle
import com.system.arise.theme.glowTextStyle
import com.system.arise.ui.charts.ConsistencyHeatmap
import com.system.arise.ui.charts.HexStatRadarChart
import com.system.arise.ui.charts.TrendLineBarChart
import com.system.arise.ui.components.AnimeSystemWindow
import com.system.arise.ui.components.SystemButton
import com.system.arise.ui.components.SystemChip
import com.system.arise.ui.components.SystemSectionHeader

@Composable
fun AnalyticsScreen(
    state: SystemState,
    multipliers: MultiplierBreakdown,
    diagnostics: List<DiagnosticIssue>,
    onAddRecoveryQuest: (String, String, QuestCategory, QuestDifficulty, StatType) -> Unit
) {
    val config = LocalSystemVisualConfig.current
    val palette = config.activePalette

    var selectedStat by remember { mutableStateOf<StatType?>(null) }
    var rangeIdx by remember { mutableIntStateOf(0) } // 0=7D,1=30D,2=90D,3=ALL
    var metricIdx by remember { mutableIntStateOf(0) } // 0=XP,1=STUDY,2=LIFE,3=QUALITY

    val filteredLogs = remember(state.logs, rangeIdx) {
        when (rangeIdx) {
            0 -> state.logs.takeLast(7)
            1 -> state.logs.takeLast(30)
            2 -> state.logs.takeLast(90)
            else -> state.logs
        }
    }

    val chartPoints = remember(filteredLogs, metricIdx) {
        filteredLogs.map { log ->
            val label = log.dateIso.takeLast(5)
            val v = when (metricIdx) {
                0 -> log.xpEarned
                1 -> log.studyMinutes
                2 -> log.lifeTasksDone
                else -> log.focusQuality
            }
            label to v
        }
    }
    val unitLabel = when (metricIdx) {
        0 -> "XP"
        1 -> "MIN"
        2 -> "TASKS"
        else -> "%"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = 14.dp)
    ) {
        // 6-STAT RADAR CHART
        AnimeSystemWindow(title = "ATTRIBUTE RADAR", palette = palette) {
            SystemSectionHeader(
                title = "WEEKLY BALANCE",
                palette = palette,
                trailing = selectedStat?.let { "FILTER: [${it.code}]" } ?: "TAP VERTEX"
            )
            Spacer(modifier = Modifier.height(6.dp))
            HexStatRadarChart(
                stats = state.stats,
                selectedStat = selectedStat,
                onSelectStat = { selectedStat = if (selectedStat == it) null else it },
                palette = palette
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = selectedStat?.let { st ->
                    val s = state.stats[st]
                    "[${st.code}] ${st.label}: Lv.${s?.level ?: 1} · ${s?.xp ?: 0} XP · Δ+${s?.weeklyDelta ?: 0} this week"
                } ?: "Solid polygon = current total. Dashed polygon = prior week baseline.",
                style = bodyTextStyle(11.sp, SystemColors.TextSecondary, tabular = true)
            )
        }

        // TREND LINE / BAR CHART
        AnimeSystemWindow(title = "ACTIVITY TREND", palette = palette) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("7D", "30D", "90D", "ALL").forEachIndexed { idx, label ->
                    SystemChip(label, rangeIdx == idx, { rangeIdx = idx }, palette = palette, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("XP", "STUDY", "LIFE", "FOCUS").forEachIndexed { idx, label ->
                    SystemChip(label, metricIdx == idx, { metricIdx = idx }, palette = palette, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            TrendLineBarChart(points = chartPoints, unitLabel = unitLabel, palette = palette)
        }

        // CONSISTENCY HEATMAP
        AnimeSystemWindow(title = "CONSISTENCY MAP", palette = palette) {
            SystemSectionHeader("LAST 28 DAYS", palette = palette, trailing = "${state.logs.size} ACTIVE")
            Spacer(modifier = Modifier.height(8.dp))
            ConsistencyHeatmap(logs = state.logs, palette = palette)
        }

        // DIAGNOSTICS / IMPROVEMENT AREAS
        AnimeSystemWindow(title = "IMPROVEMENT AREAS", palette = SystemPalettes.WarningCrimson, headerGlyph = "!") {
            if (diagnostics.isEmpty()) {
                Text("All systems balanced. Keep logging daily Study and Life reps.", style = bodyTextStyle(12.sp, SystemColors.TextSecondary))
            } else {
                diagnostics.forEach { issue ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .border(0.75.dp, SystemPalettes.WarningCrimson.bright.copy(alpha = 0.45f), RectangleShape)
                            .background(Color(0xFF1A0308).copy(alpha = 0.60f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = issue.area,
                            style = bodyTextStyle(10.5.sp, SystemPalettes.WarningCrimson.bright, FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = issue.detail,
                            style = bodyTextStyle(12.sp, SystemColors.TextPrimary)
                        )
                        Spacer(modifier = Modifier.height(7.dp))
                        SystemButton(
                            text = "+ ADD RECOVERY QUEST",
                            onClick = {
                                onAddRecoveryQuest(
                                    issue.recommendedQuestTitle,
                                    "Targeted recovery objective generated from diagnostics.",
                                    issue.category,
                                    QuestDifficulty.D,
                                    issue.targetStat
                                )
                            },
                            palette = SystemPalettes.WarningCrimson,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // MULTIPLIER BREAKDOWN (ice-white labels, cyan sub-multipliers, fading hairline, glowing gold total)
        AnimeSystemWindow(title = "MULTIPLIER TELEMETRY", palette = SystemPalettes.QuestAmber, headerGlyph = "×") {
            MultiplierRow("STREAK BONUS", String.format("×%.2f", multipliers.streakMultiplier), palette.bright)
            MultiplierRow("STAT BALANCE", String.format("×%.2f", multipliers.balanceMultiplier), palette.bright)
            MultiplierRow("FOCUS QUALITY", String.format("×%.2f", multipliers.focusMultiplier), palette.bright)
            MultiplierRow("SKILL CONDUITS", String.format("+%.2f", multipliers.skillBonus), palette.bright)
            Spacer(modifier = Modifier.height(8.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, SystemColors.MultiplierGold.copy(alpha = 0.85f), Color.Transparent)
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "GLOBAL MULTIPLIER",
                    style = bodyTextStyle(12.5.sp, SystemColors.TextPrimary, FontWeight.Bold)
                )
                Text(
                    text = String.format("×%.2f", multipliers.globalMultiplier),
                    style = glowTextStyle(
                        palette = SystemPalettes.QuestAmber,
                        glowStrength = config.textGlow,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = SystemColors.MultiplierGold,
                        tabular = true
                    )
                )
            }
        }
    }
}

@Composable
private fun MultiplierRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = bodyTextStyle(12.sp, SystemColors.TextPrimary)
        )
        Text(
            text = value,
            maxLines = 1,
            softWrap = false,
            style = bodyTextStyle(12.sp, valueColor, FontWeight.Bold, tabular = true)
        )
    }
}
