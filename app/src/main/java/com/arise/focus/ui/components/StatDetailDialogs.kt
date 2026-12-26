package com.arise.focus.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.arise.focus.ui.theme.SystemPalette

private val SystemScrim = Color(0xEA020712)
private val SystemGlass = Color(0xF0050C1B)
private val MutedText = Color(0xFF9EB4D1)
private val SovereignGold = Color(0xFFFFD700)

private fun DrawScope.drawCornerBrackets(
    color: Color,
    armPx: Float,
    strokePx: Float
) {
    val w = size.width
    val h = size.height
    // Top-left
    drawLine(color, Offset(0f, 0f), Offset(armPx, 0f), strokeWidth = strokePx)
    drawLine(color, Offset(0f, 0f), Offset(0f, armPx), strokeWidth = strokePx)
    // Top-right
    drawLine(color, Offset(w, 0f), Offset(w - armPx, 0f), strokeWidth = strokePx)
    drawLine(color, Offset(w, 0f), Offset(w, armPx), strokeWidth = strokePx)
    // Bottom-left
    drawLine(color, Offset(0f, h), Offset(armPx, h), strokeWidth = strokePx)
    drawLine(color, Offset(0f, h), Offset(0f, h - armPx), strokeWidth = strokePx)
    // Bottom-right
    drawLine(color, Offset(w, h), Offset(w - armPx, h), strokeWidth = strokePx)
    drawLine(color, Offset(w, h), Offset(w, h - armPx), strokeWidth = strokePx)
}

/**
 * Upgraded anime System primary button with vertical energy gradient,
 * top specular filament edge, glowing corner L-brackets, and spring press physics.
 */
@Composable
fun SystemActionButton(
    label: String,
    palette: SystemPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 50.dp,
    accentOverride: Color? = null,
    showDiamonds: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.955f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
        label = "sysBtnScale"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (pressed) 0.42f else 0.24f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "sysBtnGlow"
    )

    val coreColor = accentOverride ?: palette.core
    val hiColor = accentOverride?.copy(alpha = 0.95f) ?: palette.highlight
    val filColor = if (accentOverride != null) Color(0xFFFFF0F3) else palette.filament

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(2.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        coreColor.copy(alpha = glowAlpha),
                        coreColor.copy(alpha = 0.14f),
                        palette.deep.copy(alpha = 0.48f)
                    )
                )
            )
            .border(1.dp, coreColor.copy(alpha = 0.72f), RoundedCornerShape(2.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top specular filament edge
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, filColor.copy(alpha = 0.85f), Color.Transparent)
                ),
                start = Offset(0f, 1.dp.toPx()),
                end = Offset(size.width, 1.dp.toPx()),
                strokeWidth = 1.4.dp.toPx()
            )
            drawCornerBrackets(
                color = hiColor,
                armPx = 10.dp.toPx(),
                strokePx = 2.dp.toPx()
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            if (showDiamonds) {
                Text(
                    text = "◆",
                    color = hiColor.copy(alpha = 0.75f),
                    fontSize = 7.sp
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            GlowingText(
                text = label,
                color = filColor,
                glowColor = coreColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.4.sp
            )
            if (showDiamonds) {
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "◆",
                    color = hiColor.copy(alpha = 0.75f),
                    fontSize = 7.sp
                )
            }
        }
    }
}

/**
 * Interactive holographic stat tile (used for STREAK, QUESTS, SEALED).
 */
@Composable
fun InteractiveStatTile(
    value: String,
    label: String,
    palette: SystemPalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "statTileScale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(2.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.core.copy(alpha = if (pressed) 0.28f else 0.16f),
                        palette.deep.copy(alpha = 0.36f)
                    )
                )
            )
            .border(1.dp, palette.core.copy(alpha = 0.55f), RoundedCornerShape(2.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCornerBrackets(
                color = palette.highlight.copy(alpha = 0.85f),
                armPx = 6.dp.toPx(),
                strokePx = 1.4.dp.toPx()
            )
            // Bottom interactive hint filament
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, palette.filament.copy(alpha = 0.7f), Color.Transparent)
                ),
                start = Offset(size.width * 0.28f, size.height - 1.dp.toPx()),
                end = Offset(size.width * 0.72f, size.height - 1.dp.toPx()),
                strokeWidth = 1.5.dp.toPx()
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlowingText(
                text = value,
                color = palette.filament,
                glowColor = palette.core,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = MutedText,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp
            )
        }
    }
}

enum class StatDetailType { STREAK, QUESTS, SEALED }

@Composable
private fun StatFloatingWindowFrame(
    badgeTitle: String,
    heroValue: String,
    heroSubtitle: String,
    palette: SystemPalette,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.88f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "statWinScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "statWinAlpha"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SystemScrim)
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
                        this.alpha = alpha
                    }
                    .clip(RoundedCornerShape(3.dp))
                    .background(SystemGlass)
                    .border(1.2.dp, palette.core.copy(alpha = 0.85f), RoundedCornerShape(3.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { /* consume taps inside panel */ }
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, palette.filament.copy(alpha = 0.9f), Color.Transparent)
                        ),
                        start = Offset(0f, 1.dp.toPx()),
                        end = Offset(size.width, 1.dp.toPx()),
                        strokeWidth = 1.6.dp.toPx()
                    )
                    drawCornerBrackets(
                        color = palette.highlight,
                        armPx = 14.dp.toPx(),
                        strokePx = 2.2.dp.toPx()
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
                            .border(1.dp, palette.core.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                            .background(palette.core.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = badgeTitle,
                            color = palette.highlight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.8.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GlowingText(
                        text = heroValue,
                        color = palette.filament,
                        glowColor = palette.core,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = heroSubtitle,
                        color = MutedText,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    content()

                    Spacer(modifier = Modifier.height(18.dp))

                    SystemActionButton(
                        label = "CLOSE",
                        palette = palette,
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        height = 44.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMetricRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = MutedText,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun StatProgressBar(
    progress: Float,
    palette: SystemPalette
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xFF10203A))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(clamped)
                .clip(RoundedCornerShape(3.dp))
                .background(
                    Brush.horizontalGradient(listOf(palette.deep, palette.core, palette.filament))
                )
        )
    }
}

@Composable
fun StreakDetailDialog(
    streakDays: Int,
    palette: SystemPalette,
    onDismiss: () -> Unit
) {
    val milestones = listOf(3, 7, 14, 30, 60, 100)
    val nextMilestone = milestones.firstOrNull { it > streakDays } ?: (streakDays + 30)
    val progress = if (nextMilestone > 0) streakDays.toFloat() / nextMilestone else 0f

    StatFloatingWindowFrame(
        badgeTitle = "STREAK LOG",
        heroValue = "${streakDays}D",
        heroSubtitle = "ACTIVE DAILY STREAK",
        palette = palette,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.core.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                .background(palette.deep.copy(alpha = 0.16f))
                .padding(14.dp)
        ) {
            StatMetricRow("STATUS", if (streakDays > 0) "ACTIVE" else "UNSTARTED", palette.highlight)
            StatMetricRow("NEXT MILESTONE", "${nextMilestone}D", palette.filament)
            Spacer(modifier = Modifier.height(8.dp))
            StatProgressBar(progress = progress, palette = palette)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (streakDays > 0) {
                    "Maintain at least 1 completed focus session daily. Low-battery safe exits protect your streak."
                } else {
                    "Complete your first focus session today to ignite your streak counter."
                },
                color = MutedText,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
fun QuestsDetailDialog(
    completedQuests: Int,
    totalFocusMinutes: Int,
    violationCount: Int,
    palette: SystemPalette,
    onDismiss: () -> Unit
) {
    val avgMinutes = if (completedQuests > 0) totalFocusMinutes / completedQuests else 0
    data class RankStep(val symbol: String, val title: String, val requiredMinutes: Int)
    val tiers = listOf(
        RankStep("Ε", "E-RANK", 0),
        RankStep("Δ", "D-RANK", 120),
        RankStep("Γ", "C-RANK", 300),
        RankStep("Β", "B-RANK", 720),
        RankStep("Α", "A-RANK", 1500),
        RankStep("Σ", "S-RANK", 3000),
        RankStep("Ω", "MONARCH", 6000)
    )
    val currentTier = tiers.lastOrNull { totalFocusMinutes >= it.requiredMinutes } ?: tiers.first()
    val nextTier = tiers.firstOrNull { it.requiredMinutes > totalFocusMinutes }
    val rankProgress = if (nextTier != null) {
        val span = (nextTier.requiredMinutes - currentTier.requiredMinutes).coerceAtLeast(1)
        ((totalFocusMinutes - currentTier.requiredMinutes).toFloat() / span).coerceIn(0f, 1f)
    } else 1f

    StatFloatingWindowFrame(
        badgeTitle = "QUEST RECORD",
        heroValue = "$completedQuests",
        heroSubtitle = "COMPLETED SESSIONS",
        palette = palette,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.core.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                .background(palette.deep.copy(alpha = 0.16f))
                .padding(14.dp)
        ) {
            StatMetricRow("AVG DURATION", "${avgMinutes}m / QUEST", palette.filament)
            StatMetricRow("CURRENT RANK", "${currentTier.symbol}  ${currentTier.title}", palette.highlight)
            StatMetricRow("PENALTIES", "$violationCount", if (violationCount > 0) Color(0xFFFF758F) else palette.highlight)
            Spacer(modifier = Modifier.height(8.dp))
            StatProgressBar(progress = rankProgress, palette = palette)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (nextTier != null) {
                    "${nextTier.requiredMinutes - totalFocusMinutes}m remaining to reach ${nextTier.symbol} ${nextTier.title}"
                } else {
                    "Peak rank achieved. Levels continue infinitely."
                },
                color = MutedText,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun SealedDetailDialog(
    totalFocusMinutes: Int,
    playerLevel: Int,
    sealedAppsCount: Int,
    palette: SystemPalette,
    onDismiss: () -> Unit
) {
    val hours = totalFocusMinutes / 60
    val mins = totalFocusMinutes % 60
    val formatted = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    val xpProgress = ((totalFocusMinutes % 60) / 60f).coerceIn(0f, 1f)
    val minsToNextLevel = 60 - (totalFocusMinutes % 60)
    val isSovereign = playerLevel >= 100

    StatFloatingWindowFrame(
        badgeTitle = "SEALED TIME",
        heroValue = formatted,
        heroSubtitle = "TOTAL DEEP FOCUS",
        palette = palette,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.core.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                .background(palette.deep.copy(alpha = 0.16f))
                .padding(14.dp)
        ) {
            StatMetricRow("PLAYER LEVEL", "LV. $playerLevel", if (isSovereign) SovereignGold else palette.filament)
            StatMetricRow("NEXT LEVEL IN", "${minsToNextLevel}m", palette.highlight)
            StatMetricRow("SEALED APPS", "$sealedAppsCount ACTIVE", palette.filament)
            StatMetricRow(
                "SOVEREIGN GOLD",
                if (isSovereign) "UNLOCKED" else "LV. 100 (${(100 - playerLevel).coerceAtLeast(0)} LV LEFT)",
                if (isSovereign) SovereignGold else MutedText
            )
            Spacer(modifier = Modifier.height(8.dp))
            StatProgressBar(progress = xpProgress, palette = palette)
        }
    }
}
