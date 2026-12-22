package com.system.arise.ui.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.DayActivityLog
import com.system.arise.data.StatState
import com.system.arise.data.StatType
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SystemColors
import com.system.arise.theme.SystemWindowPalette
import com.system.arise.theme.bodyTextStyle
import java.time.LocalDate
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun HexStatRadarChart(
    stats: Map<StatType, StatState>,
    selectedStat: StatType?,
    onSelectStat: (StatType) -> Unit,
    modifier: Modifier = Modifier,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette
) {
    val types = StatType.entries
    val maxVal = (stats.values.maxOfOrNull { maxOf(it.xp, it.previousWeekXp) } ?: 0).coerceAtLeast(100).toFloat()

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(210.dp)
                    .pointerInput(stats) {
                        detectTapGestures { tap ->
                            val cx = size.width * 0.5f
                            val cy = size.height * 0.5f
                            val r = minOf(size.width, size.height) * 0.39f
                            var nearest = types.first()
                            var bestDist = Float.MAX_VALUE
                            types.forEachIndexed { i, t ->
                                val angle = Math.toRadians((i * 60 - 90).toDouble())
                                val vx = cx + (r * cos(angle)).toFloat()
                                val vy = cy + (r * sin(angle)).toFloat()
                                val d = hypot(tap.x - vx, tap.y - vy)
                                if (d < bestDist) {
                                    bestDist = d
                                    nearest = t
                                }
                            }
                            onSelectStat(nearest)
                        }
                    }
            ) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                val r = minOf(size.width, size.height) * 0.39f

                // Concentric hexagonal guides
                listOf(0.25f, 0.5f, 0.75f, 1.0f).forEach { ring ->
                    val p = Path().apply {
                        types.forEachIndexed { i, _ ->
                            val angle = Math.toRadians((i * 60 - 90).toDouble())
                            val x = cx + (r * ring * cos(angle)).toFloat()
                            val y = cy + (r * ring * sin(angle)).toFloat()
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(p, palette.bright.copy(alpha = if (ring == 1f) 0.32f else 0.14f), style = Stroke(0.9.dp.toPx()))
                }

                // Spokes
                types.forEachIndexed { i, _ ->
                    val angle = Math.toRadians((i * 60 - 90).toDouble())
                    val vx = cx + (r * cos(angle)).toFloat()
                    val vy = cy + (r * sin(angle)).toFloat()
                    drawLine(palette.bright.copy(alpha = 0.18f), Offset(cx, cy), Offset(vx, vy), 0.8.dp.toPx())
                }

                // Previous week dashed polygon
                val prevPath = Path().apply {
                    types.forEachIndexed { i, t ->
                        val frac = ((stats[t]?.previousWeekXp ?: 0) / maxVal).coerceIn(0.08f, 1f)
                        val angle = Math.toRadians((i * 60 - 90).toDouble())
                        val x = cx + (r * frac * cos(angle)).toFloat()
                        val y = cy + (r * frac * sin(angle)).toFloat()
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                drawPath(
                    path = prevPath,
                    color = SystemColors.TextSecondary.copy(alpha = 0.50f),
                    style = Stroke(1.2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                )

                // Current week glowing polygon
                val curPath = Path().apply {
                    types.forEachIndexed { i, t ->
                        val frac = ((stats[t]?.xp ?: 0) / maxVal).coerceIn(0.10f, 1f)
                        val angle = Math.toRadians((i * 60 - 90).toDouble())
                        val x = cx + (r * frac * cos(angle)).toFloat()
                        val y = cy + (r * frac * sin(angle)).toFloat()
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                drawPath(curPath, color = palette.mid.copy(alpha = 0.30f))
                drawPath(curPath, color = palette.bright.copy(alpha = 0.92f), style = Stroke(1.8.dp.toPx()))

                // Vertex nodes
                types.forEachIndexed { i, t ->
                    val frac = ((stats[t]?.xp ?: 0) / maxVal).coerceIn(0.10f, 1f)
                    val angle = Math.toRadians((i * 60 - 90).toDouble())
                    val x = cx + (r * frac * cos(angle)).toFloat()
                    val y = cy + (r * frac * sin(angle)).toFloat()
                    val isSel = t == selectedStat
                    drawCircle(
                        color = if (isSel) palette.core else palette.bright,
                        radius = if (isSel) 5.dp.toPx() else 3.2.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
        }

        // Sharp label strip for reliable readability & zero text clipping
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            types.forEach { t ->
                val isSel = t == selectedStat
                val st = stats[t]
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            0.75.dp,
                            if (isSel) palette.bright else SystemColors.TextMuted.copy(alpha = 0.45f),
                            RectangleShape
                        )
                        .background(if (isSel) palette.mid.copy(alpha = 0.32f) else Color.Transparent)
                        .clickable { onSelectStat(t) }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = t.code,
                            style = bodyTextStyle(10.sp, if (isSel) palette.core else palette.bright, FontWeight.Bold)
                        )
                        Text(
                            text = "${st?.xp ?: 0}",
                            style = bodyTextStyle(9.sp, SystemColors.TextSecondary, tabular = true)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrendLineBarChart(
    points: List<Pair<String, Int>>,
    unitLabel: String,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette,
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember(points) { mutableStateOf(if (points.isNotEmpty()) points.lastIndex else -1) }
    val maxVal = (points.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1).toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        if (selectedIdx in points.indices) {
            val (label, value) = points[selectedIdx]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.75.dp, palette.bright.copy(alpha = 0.45f), RectangleShape)
                    .background(Color(0xFF040D22).copy(alpha = 0.72f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(label, style = bodyTextStyle(11.sp, SystemColors.TextSecondary, tabular = true))
                Text("$value $unitLabel", style = bodyTextStyle(11.sp, palette.core, FontWeight.Bold, tabular = true))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (points.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .border(0.75.dp, SystemColors.TextMuted.copy(alpha = 0.35f), RectangleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NO DATA RECORDED YET — COMPLETE A QUEST OR FOCUS SPRINT",
                    style = bodyTextStyle(10.5.sp, SystemColors.TextSecondary)
                )
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .pointerInput(points) {
                        detectTapGestures { tap ->
                            val step = size.width / points.size.coerceAtLeast(1)
                            selectedIdx = (tap.x / step).toInt().coerceIn(0, points.lastIndex)
                        }
                    }
            ) {
                val n = points.size
                val slotW = size.width / n
                val barW = (slotW * 0.56f).coerceIn(4.dp.toPx(), 20.dp.toPx())
                val chartH = size.height - 12.dp.toPx()

                // Horizontal guide lines
                listOf(0.25f, 0.5f, 0.75f, 1f).forEach { g ->
                    val gy = chartH * (1f - g) + 6.dp.toPx()
                    drawLine(palette.bright.copy(alpha = 0.12f), Offset(0f, gy), Offset(size.width, gy), 0.75.dp.toPx())
                }

                val linePath = Path()
                points.forEachIndexed { i, (_, v) ->
                    val frac = (v / maxVal).coerceIn(0f, 1f)
                    val cx = i * slotW + slotW * 0.5f
                    val barH = chartH * frac
                    val topY = 6.dp.toPx() + (chartH - barH)
                    val isSel = i == selectedIdx
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                if (isSel) palette.core else palette.bright.copy(alpha = 0.85f),
                                palette.deep.copy(alpha = 0.35f)
                            )
                        ),
                        topLeft = Offset(cx - barW * 0.5f, topY),
                        size = Size(barW, barH.coerceAtLeast(2f))
                    )
                    if (i == 0) linePath.moveTo(cx, topY) else linePath.lineTo(cx, topY)
                }
                drawPath(linePath, palette.core.copy(alpha = 0.85f), style = Stroke(1.3.dp.toPx()))
            }
        }
    }
}

@Composable
fun ConsistencyHeatmap(
    logs: List<DayActivityLog>,
    palette: SystemWindowPalette = LocalSystemVisualConfig.current.activePalette,
    modifier: Modifier = Modifier
) {
    val logByDate = remember(logs) { logs.associateBy { it.dateIso } }
    val days = remember {
        val today = LocalDate.now()
        (27 downTo 0).map { today.minusDays(it.toLong()) }
    }
    var selectedDay by remember { mutableStateOf(days.last()) }

    Column(modifier = modifier.fillMaxWidth()) {
        val rows = days.chunked(7)
        rows.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { date ->
                    val entry = logByDate[date.toString()]
                    val xp = entry?.xpEarned ?: 0
                    val isSel = date == selectedDay
                    val cellColor = when {
                        xp >= 200 -> palette.core
                        xp >= 100 -> palette.bright
                        xp >= 40 -> palette.mid
                        xp > 0 -> palette.deep
                        else -> Color(0xFF071126)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(24.dp)
                            .border(
                                width = if (isSel) 1.2.dp else 0.5.dp,
                                color = if (isSel) palette.core else palette.bright.copy(alpha = 0.22f),
                                shape = RectangleShape
                            )
                            .background(cellColor)
                            .clickable { selectedDay = date },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${date.dayOfMonth}",
                            style = bodyTextStyle(
                                fontSize = 8.5.sp,
                                color = if (xp >= 100) SystemColors.VoidBlack else SystemColors.TextSecondary,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                tabular = true
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(6.dp))
        val info = logByDate[selectedDay.toString()]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(0.75.dp, palette.bright.copy(alpha = 0.4f), RectangleShape)
                .background(Color(0xFF040D22).copy(alpha = 0.72f))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedDay.toString(),
                modifier = Modifier.weight(1f),
                style = bodyTextStyle(11.sp, palette.core, FontWeight.Bold, tabular = true)
            )
            Text(
                text = "${info?.xpEarned ?: 0} XP  ·  ${info?.studyMinutes ?: 0}m  ·  ${info?.lifeTasksDone ?: 0} LIFE",
                maxLines = 1,
                softWrap = false,
                style = bodyTextStyle(10.5.sp, SystemColors.TextSecondary, tabular = true)
            )
        }
    }
}
