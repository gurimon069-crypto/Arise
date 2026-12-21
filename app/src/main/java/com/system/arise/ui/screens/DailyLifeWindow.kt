package com.system.arise.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.ActiveModal
import com.system.arise.data.AppState
import com.system.arise.data.CardThemePreset
import com.system.arise.data.Habit
import com.system.arise.data.LifeCategory
import com.system.arise.data.QuestCategory
import com.system.arise.data.RoutinePeriod
import com.system.arise.ui.components.GlowingText
import com.system.arise.ui.components.MicroTag
import com.system.arise.ui.components.SubPanel
import com.system.arise.ui.components.SysButton
import com.system.arise.ui.components.SystemInputField
import com.system.arise.ui.components.SystemWindowBlueprint
import com.system.arise.ui.theme.SystemMotion
import com.system.arise.ui.theme.SystemThemeTokens
import kotlinx.coroutines.launch

private enum class LifeSubTab(val label: String) {
    HABITS("HABITS"),
    ROUTINES("ROUTINES"),
    LIFE_QUESTS("LIFE QUESTS")
}

@Composable
fun DailyLifeWindow(
    state: AppState,
    onToggleHabit: (String) -> Unit,
    onAddHabit: (String, LifeCategory, RoutinePeriod) -> Unit,
    onSetEnergy: (Int, RoutinePeriod?) -> Unit,
    onCompleteQuest: (String) -> Unit,
    onOpenModal: (ActiveModal) -> Unit
) {
    var subTab by remember { mutableStateOf(LifeSubTab.ROUTINES) }
    var showHabitForm by remember { mutableStateOf(false) }
    var newHabitTitle by remember { mutableStateOf("") }
    var newHabitCat by remember { mutableStateOf(LifeCategory.HEALTH) }
    var newHabitPeriod by remember { mutableStateOf(RoutinePeriod.MORNING) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // DAILY ENERGY & MOOD 5-STEP CHECK-IN
        item {
            SystemWindowBlueprint(
                title = "ENERGY CHECK-IN",
                theme = CardThemePreset.AMBER,
                alertSymbol = "◈"
            ) {
                Text(
                    text = "LOG CURRENT ENERGY TO CORRELATE WITH FOCUS OUTPUT",
                    style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, letterSpacing = 0.8.sp)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..5).forEach { lvl ->
                        val selected = state.todayEnergy == lvl
                        val pal = SystemThemeTokens.paletteFor(CardThemePreset.AMBER)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (selected) pal.mid.copy(alpha = 0.55f) else Color(0xFF040D1E))
                                .border(if (selected) 1.4.dp else 0.9.dp, if (selected) pal.ice else pal.bright.copy(alpha = 0.4f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSetEnergy(lvl, null) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GlowingText(
                                text = "$lvl",
                                theme = CardThemePreset.AMBER,
                                color = if (selected) pal.ice else SystemThemeTokens.SlateLabel,
                                fontSize = 14.sp,
                                tabularNums = true
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("DEPLETED", style = SystemThemeTokens.bodyStyle(fontSize = 9.sp))
                    Text("PEAK FLOW", style = SystemThemeTokens.bodyStyle(fontSize = 9.sp))
                }
            }
        }

        // Sub-tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LifeSubTab.entries.forEach { tab ->
                    Box(modifier = Modifier.weight(1f)) {
                        MicroTag(
                            label = tab.label,
                            theme = CardThemePreset.AMBER,
                            selected = subTab == tab,
                            onClick = { subTab = tab }
                        )
                    }
                }
            }
        }

        when (subTab) {
            LifeSubTab.ROUTINES -> {
                RoutinePeriod.entries.forEach { period ->
                    item(key = "period_${period.name}") {
                        val periodHabits = state.habits.filter { it.period == period }
                        val doneCount = periodHabits.count { it.completedToday }
                        SystemWindowBlueprint(
                            title = "${period.glyph} ${period.label}",
                            theme = if (doneCount == periodHabits.size && periodHabits.isNotEmpty())
                                CardThemePreset.AMBER else CardThemePreset.BLUE,
                            alertSymbol = period.glyph,
                            headerTrailing = {
                                Text(
                                    text = "[$doneCount / ${periodHabits.size}]",
                                    style = SystemThemeTokens.bodyStyle(
                                        color = SystemThemeTokens.IceWhite,
                                        fontSize = 10.sp,
                                        tabularNums = true
                                    )
                                )
                            }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                periodHabits.forEach { habit ->
                                    HabitScanlineRow(habit = habit, onToggle = { onToggleHabit(habit.id) })
                                }
                            }
                        }
                    }
                }
            }

            LifeSubTab.HABITS -> {
                item {
                    SystemWindowBlueprint(
                        title = "HABIT MATRIX",
                        theme = CardThemePreset.BLUE,
                        alertSymbol = "✚",
                        headerTrailing = {
                            MicroTag(
                                label = if (showHabitForm) "HIDE" else "+ NEW",
                                theme = CardThemePreset.AMBER,
                                selected = showHabitForm,
                                onClick = { showHabitForm = !showHabitForm }
                            )
                        }
                    ) {
                        if (showHabitForm) {
                            SystemInputField(
                                value = newHabitTitle,
                                onValueChange = { newHabitTitle = it },
                                placeholder = "Habit name (e.g. Read 20 pages)"
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                RoutinePeriod.entries.forEach { p ->
                                    MicroTag(
                                        label = p.label,
                                        theme = CardThemePreset.BLUE,
                                        selected = newHabitPeriod == p,
                                        onClick = { newHabitPeriod = p }
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                LifeCategory.entries.take(3).forEach { cat ->
                                    MicroTag(
                                        label = cat.glyph + " " + cat.attribute.tag,
                                        theme = CardThemePreset.AMBER,
                                        selected = newHabitCat == cat,
                                        onClick = { newHabitCat = cat }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            SysButton(
                                text = "LINK HABIT",
                                theme = CardThemePreset.AMBER,
                                filled = true,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    onAddHabit(newHabitTitle, newHabitCat, newHabitPeriod)
                                    newHabitTitle = ""
                                    showHabitForm = false
                                }
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            state.habits.forEach { habit ->
                                HabitScanlineRow(habit = habit, onToggle = { onToggleHabit(habit.id) })
                            }
                        }
                    }
                }
            }

            LifeSubTab.LIFE_QUESTS -> {
                item {
                    val lifeQuests = state.quests.filter { it.category == QuestCategory.LIFE }
                    SystemWindowBlueprint(
                        title = "LIFE QUESTS",
                        theme = CardThemePreset.AMBER,
                        alertSymbol = "◇",
                        headerTrailing = {
                            MicroTag(
                                label = "+ ADD",
                                theme = CardThemePreset.AMBER,
                                onClick = { onOpenModal(ActiveModal.QuestCreator(QuestCategory.LIFE)) }
                            )
                        }
                    ) {
                        if (lifeQuests.isEmpty()) {
                            Text("No Life Quests queued. Tap + ADD to create one.", style = SystemThemeTokens.bodyStyle())
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                lifeQuests.forEach { q ->
                                    SubPanel(theme = CardThemePreset.AMBER, borderAlpha = 0.45f) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                GlowingText(
                                                    text = q.title,
                                                    theme = CardThemePreset.AMBER,
                                                    fontSize = 12.sp,
                                                    letterSpacing = 0.5.sp
                                                )
                                                Text(
                                                    text = "[${q.difficulty.code}]  •  +${q.xpReward} XP [${q.attribute.tag}]",
                                                    style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, tabularNums = true)
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            SysButton(
                                                text = if (q.isCompleted) "DONE" else "COMPLETE",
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
            }
        }

        item { Spacer(Modifier.height(92.dp)) }
    }
}

@Composable
private fun HabitScanlineRow(
    habit: Habit,
    onToggle: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val sweep = remember { Animatable(0f) }
    val theme = if (habit.completedToday) CardThemePreset.AMBER else CardThemePreset.BLUE
    val pal = SystemThemeTokens.paletteFor(theme)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (habit.completedToday) pal.deep.copy(alpha = 0.35f) else Color(0xFF030B1A))
            .border(
                width = if (habit.completedToday) 1.2.dp else 0.9.dp,
                color = if (habit.completedToday) pal.bright.copy(alpha = 0.85f) else pal.bright.copy(alpha = 0.32f)
            )
            .drawWithContent {
                drawContent()
                val s = sweep.value
                if (s > 0.01f && s < 0.99f) {
                    val x = size.width * s
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, pal.ice.copy(alpha = 0.55f), Color.Transparent),
                            startX = x - 36f,
                            endX = x + 36f
                        ),
                        topLeft = Offset(x - 36f, 0f),
                        size = Size(72f, size.height)
                    )
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                scope.launch {
                    sweep.snapTo(0f)
                    sweep.animateTo(1f, tween(340, easing = SystemMotion.SnapEase))
                }
                onToggle()
            }
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = habit.category.glyph,
                        style = SystemThemeTokens.bodyStyle(color = pal.bright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    )
                    GlowingText(
                        text = habit.title,
                        theme = theme,
                        color = if (habit.completedToday) pal.ice else SystemThemeTokens.IceWhite,
                        fontSize = 12.sp,
                        letterSpacing = 0.4.sp
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${habit.category.label}  •  +${habit.xpReward} [${habit.category.attribute.tag}]  •  STREAK ${habit.streak}D",
                    style = SystemThemeTokens.bodyStyle(fontSize = 9.sp, tabularNums = true)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (habit.completedToday) "[ ✓ ]" else "[   ]",
                style = SystemThemeTokens.glowTextStyle(
                    color = if (habit.completedToday) pal.ice else SystemThemeTokens.SlateLabel,
                    glowColor = pal.bright,
                    glowStrength = if (habit.completedToday) 0.9f else 0f,
                    fontSize = 12.sp,
                    tabularNums = true
                )
            )
        }
    }
}
