package com.system.arise.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.AppState
import com.system.arise.data.AttributeStat
import com.system.arise.data.AttributeType
import com.system.arise.data.CardThemePreset
import com.system.arise.data.DailyLogEntry
import com.system.arise.data.ImprovementArea
import com.system.arise.data.RpgEngine
import com.system.arise.ui.components.GlowingText
import com.system.arise.ui.components.MicroTag
import com.system.arise.ui.components.SubPanel
import com.system.arise.ui.components.SysButton
import com.system.arise.ui.components.SystemWindowBlueprint
import com.system.arise.ui.theme.SystemThemeTokens
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class TrendRange(val label: String, val days: Int) {
    D7("7D", 7),
    D30("30D", 30),
    D90("90D", 90),
    ALL("ALL", 3650)
}

private enum class TrendMetric(val label: String) {
    XP("XP"),
    STUDY("STUDY"),
    LIFE("LIFE"),
    FOCUS("FOCUS")
}

@Composable
fun GrowthAnalyticsWindow(
    state: AppState,
    onAddRecoveryQuest: (ImprovementArea) -> Unit
) {
    var selectedAttr by remember { mutableStateOf<AttributeType?>(null) }
    var trendRange by remember { mutableStateOf(TrendRange.D7) }
    var trendMetric by remember { mutableStateOf(TrendMetric.XP) }
    var selectedBarIdx by remember { mutableIntStateOf(-1) }
    var selectedHeatDay by remember { mutableStateOf<DailyLogEntry?>(null) }

    val improvementAreas = remember(state) { RpgEngine.computeImprovementAreas(state) }
    val multipliers = remember(state) { RpgEngine.multiplierBreakdown(state) }
    val globalMult = remember(state) { RpgEngine.globalMultiplier(state) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // 1. 6-STAT ATTRIBUTE RADAR CHART (HEXAGON)
        item {
            SystemWindowBlueprint(
                title = "ATTRIBUTE RADAR",
                theme = CardThemePreset.BLUE,
                alertSymbol = "◬"
            ) {
                AttributeRadarCanvas(
                    attributes = state.attributes,
                    selectedType = selectedAttr,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                )
                Spacer(Modifier.height(8.dp))
                // Tappable attribute filter strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AttributeType.entries.forEach { t ->
                        Box(modifier = Modifier.weight(1f)) {
                            MicroTag(
                                label = t.tag,
                                theme = CardThemePreset.BLUE,
                                selected = selectedAttr == t,
                                onClick = { selectedAttr = if (selectedAttr == t) null else t }
                            )
                        }
                    }
                }
                val chosen = selectedAttr?.let { type -> state.attributes.find { it.type == type } }
                if (chosen != null) {
                    Spacer(Modifier.height(8.dp))
                    SubPanel(theme = CardThemePreset.BLUE, borderAlpha = 0.5f) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            GlowingText(
                                text = "[ ${chosen.type.tag} ] ${chosen.type.fullName.uppercase()}",
                                theme = CardThemePreset.BLUE,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "LV.${chosen.level}  •  ${chosen.xp} XP (${if (chosen.weeklyDelta >= 0) "+" else ""}${chosen.weeklyDelta})",
                                style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.IceWhite, fontSize = 10.sp, tabularNums = true)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(chosen.type.domain, style = SystemThemeTokens.bodyStyle(fontSize = 10.sp))
                    }
                } else {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "SOLID CYAN: CURRENT   •   DASHED SLATE: PREV WEEK   •   TAP STAT TO INSPECT",
                        style = SystemThemeTokens.bodyStyle(fontSize = 9.sp)
                    )
                }
            }
        }

        // 2. GROWTH TREND CHART
        item {
            val filteredLogs = remember(state.dailyLogs, trendRange) {
                state.dailyLogs.takeLast(trendRange.days.coerceAtMost(state.dailyLogs.size.coerceAtLeast(1)))
            }
            SystemWindowBlueprint(
                title = "GROWTH TRENDS",
                theme = CardThemePreset.BLUE,
                alertSymbol = "↑"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    TrendRange.entries.forEach { r ->
                        MicroTag(
                            label = r.label,
                            theme = CardThemePreset.BLUE,
                            selected = trendRange == r,
                            onClick = {
                                trendRange = r
                                selectedBarIdx = -1
                            }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    TrendMetric.entries.forEach { m ->
                        MicroTag(
                            label = m.label,
                            theme = CardThemePreset.AMBER,
                            selected = trendMetric == m,
                            onClick = {
                                trendMetric = m
                                selectedBarIdx = -1
                            }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                val values = filteredLogs.map { log ->
                    when (trendMetric) {
                        TrendMetric.XP -> log.xpEarned.toFloat()
                        TrendMetric.STUDY -> (log.studyMinutes / 60f)
                        TrendMetric.LIFE -> log.lifeTasksCompleted.toFloat()
                        TrendMetric.FOCUS -> log.focusQuality.toFloat()
                    }
                }
                val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
                val barColor = if (trendMetric == TrendMetric.STUDY || trendMetric == TrendMetric.XP)
                    SystemThemeTokens.paletteFor(CardThemePreset.BLUE).bright
                else SystemThemeTokens.paletteFor(CardThemePreset.AMBER).bright

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(Color(0xFF030A18))
                        .border(0.8.dp, barColor.copy(alpha = 0.25f))
                        .padding(8.dp)
                ) {
                    // Tappable bar columns
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        filteredLogs.forEachIndexed { idx, log ->
                            val frac = (values[idx] / maxVal).coerceIn(0.05f, 1f)
                            val isSel = selectedBarIdx == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { selectedBarIdx = idx },
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(frac)
                                        .background(
                                            if (isSel) SystemThemeTokens.GoldBright
                                            else barColor.copy(alpha = 0.65f)
                                        )
                                )
                            }
                        }
                    }
                }

                val selLog = filteredLogs.getOrNull(selectedBarIdx) ?: filteredLogs.lastOrNull()
                if (selLog != null) {
                    Spacer(Modifier.height(6.dp))
                    val readVal = when (trendMetric) {
                        TrendMetric.XP -> "${selLog.xpEarned} XP"
                        TrendMetric.STUDY -> String.format(Locale.US, "%.1fh", selLog.studyMinutes / 60f)
                        TrendMetric.LIFE -> "${selLog.lifeTasksCompleted} tasks"
                        TrendMetric.FOCUS -> "${selLog.focusQuality}%"
                    }
                    Text(
                        text = "[ ${selLog.date} ]  ${trendMetric.label}: $readVal  •  ENERGY: ${if (selLog.energyLevel > 0) "${selLog.energyLevel}/5" else "N/A"}",
                        style = SystemThemeTokens.bodyStyle(
                            color = SystemThemeTokens.IceWhite,
                            fontSize = 10.sp,
                            tabularNums = true
                        )
                    )
                }
            }
        }

        // 3. CONSISTENCY HEATMAP CALENDAR (SHARP 0DP SQUARES)
        item {
            SystemWindowBlueprint(
                title = "CONSISTENCY HEATMAP",
                theme = CardThemePreset.BLUE,
                alertSymbol = "▣"
            ) {
                val recent = state.dailyLogs.takeLast(14)
                val rows = recent.chunked(7)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { entry ->
                                val tileColor = when {
                                    entry.xpEarned >= 220 -> SystemThemeTokens.GoldBright
                                    entry.xpEarned >= 130 -> Color(0xFF00D4FF)
                                    entry.xpEarned >= 50 -> Color(0xFF0052CC)
                                    else -> Color(0xFF0A1426)
                                }
                                val isSel = selectedHeatDay?.date == entry.date
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .background(tileColor)
                                        .border(
                                            width = if (isSel) 1.6.dp else 0.8.dp,
                                            color = if (isSel) SystemThemeTokens.IceWhite else Color(0xFF1D3557)
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { selectedHeatDay = entry }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                val h = selectedHeatDay ?: recent.lastOrNull()
                if (h != null) {
                    Text(
                        text = "[ ${h.date} ]  XP: ${h.xpEarned}  •  STUDY: ${h.studyMinutes}m  •  LIFE: ${h.lifeTasksCompleted}  •  QUESTS: ${h.questsCompleted}",
                        style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.IceWhite, fontSize = 10.sp, tabularNums = true)
                    )
                }
            }
        }

        // 4. [ IMPROVEMENT AREAS ] DIAGNOSTIC PANEL
        item {
            SystemWindowBlueprint(
                title = "IMPROVEMENT AREAS",
                theme = CardThemePreset.CRIMSON,
                alertSymbol = "!"
            ) {
                if (improvementAreas.isEmpty()) {
                    Text("All systems balanced. Keep up the streak!", style = SystemThemeTokens.bodyStyle())
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        improvementAreas.forEach { area ->
                            SubPanel(theme = area.severityTheme, borderAlpha = 0.55f) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = area.tag,
                                        style = SystemThemeTokens.bodyStyle(
                                            color = SystemThemeTokens.paletteFor(area.severityTheme).bright,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                GlowingText(
                                    text = area.title,
                                    theme = area.severityTheme,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.4.sp
                                )
                                Text(
                                    text = area.detail,
                                    style = SystemThemeTokens.bodyStyle(fontSize = 10.sp)
                                )
                                Spacer(Modifier.height(6.dp))
                                SysButton(
                                    text = "+ ADD RECOVERY QUEST",
                                    theme = area.severityTheme,
                                    fontSize = 10.sp,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { onAddRecoveryQuest(area) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. MULTIPLIER BREAKDOWN TABLE
        item {
            SystemWindowBlueprint(
                title = "MULTIPLIER BREAKDOWN",
                theme = CardThemePreset.AMBER,
                alertSymbol = "×"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    multipliers.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = item.label,
                                    style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.IceWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                )
                                Text(item.detail, style = SystemThemeTokens.bodyStyle(fontSize = 9.sp))
                            }
                            Text(
                                text = String.format(Locale.US, "+%.2fx", item.value),
                                style = SystemThemeTokens.bodyStyle(
                                    color = SystemThemeTokens.paletteFor(CardThemePreset.BLUE).ice,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    tabularNums = true
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(SystemThemeTokens.GoldBright, SystemThemeTokens.GoldBright.copy(alpha = 0.2f), Color.Transparent)
                                )
                            )
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlowingText(
                            text = "GLOBAL MULTIPLIER",
                            theme = CardThemePreset.AMBER,
                            color = SystemThemeTokens.GoldCore,
                            fontSize = 12.sp
                        )
                        GlowingText(
                            text = String.format(Locale.US, "x%.2f", globalMult),
                            theme = CardThemePreset.AMBER,
                            color = SystemThemeTokens.GoldCore,
                            fontSize = 16.sp,
                            tabularNums = true
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(92.dp)) }
    }
}

@Composable
private fun AttributeRadarCanvas(
    attributes: List<AttributeStat>,
    selectedType: AttributeType?,
    modifier: Modifier = Modifier
) {
    val pal = SystemThemeTokens.paletteFor(CardThemePreset.BLUE)
    val maxVal = (attributes.maxOfOrNull { maxOf(it.xp, it.prevWeekXp) } ?: 100).coerceAtLeast(100).toFloat()

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = size.minDimension * 0.40f
        val count = attributes.size.coerceAtLeast(6)

        fun pointAt(idx: Int, ratio: Float): Offset {
            val angle = (2.0 * PI * idx / count) - PI / 2.0
            return Offset(
                cx + (maxR * ratio * cos(angle)).toFloat(),
                cy + (maxR * ratio * sin(angle)).toFloat()
            )
        }

        // Grid rings
        listOf(0.33f, 0.66f, 1.0f).forEach { r ->
            val ringPath = Path().apply {
                for (i in 0 until count) {
                    val p = pointAt(i, r)
                    if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
                close()
            }
            drawPath(ringPath, color = pal.bright.copy(alpha = 0.16f), style = Stroke(width = 1f))
        }

        // Axis spokes
        for (i in 0 until count) {
            drawLine(pal.bright.copy(alpha = 0.16f), Offset(cx, cy), pointAt(i, 1f), strokeWidth = 1f)
        }

        if (attributes.isNotEmpty()) {
            // Previous week dashed polygon
            val prevPath = Path().apply {
                attributes.forEachIndexed { idx, stat ->
                    val p = pointAt(idx, (stat.prevWeekXp / maxVal).coerceIn(0.1f, 1f))
                    if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
                close()
            }
            drawPath(
                path = prevPath,
                color = Color(0xFF94A3B8).copy(alpha = 0.55f),
                style = Stroke(
                    width = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
            )

            // Current glowing polygon
            val currPath = Path().apply {
                attributes.forEachIndexed { idx, stat ->
                    val p = pointAt(idx, (stat.xp / maxVal).coerceIn(0.12f, 1f))
                    if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
                close()
            }
            drawPath(currPath, color = pal.mid.copy(alpha = 0.28f))
            drawPath(currPath, color = pal.bright, style = Stroke(width = 2.dp.toPx()))

            // Vertices + glowing attribute labels outside each corner
            attributes.forEachIndexed { idx, stat ->
                val p = pointAt(idx, (stat.xp / maxVal).coerceIn(0.12f, 1f))
                val isSel = selectedType == stat.type
                drawCircle(
                    color = if (isSel) SystemThemeTokens.GoldCore else pal.ice,
                    radius = if (isSel) 5.5.dp.toPx() else 3.4.dp.toPx(),
                    center = p
                )
                val labelPos = pointAt(idx, 1.19f)
                drawIntoCanvas { canvas ->
                    val paint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 10.sp.toPx()
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                        color = if (isSel) android.graphics.Color.parseColor("#FFE57F")
                        else android.graphics.Color.parseColor("#B8E4FF")
                    }
                    canvas.nativeCanvas.drawText(
                        stat.type.tag,
                        labelPos.x,
                        labelPos.y + 4.dp.toPx(),
                        paint
                    )
                }
            }
        }
    }
}
