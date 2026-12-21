package com.system.arise.ui.modals

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.ActiveModal
import com.system.arise.data.AppState
import com.system.arise.data.AttributeType
import com.system.arise.data.CardThemePreset
import com.system.arise.data.PlayerRank
import com.system.arise.data.QuestCategory
import com.system.arise.data.QuestDifficulty
import com.system.arise.data.RpgEngine
import com.system.arise.ui.components.GlowingText
import com.system.arise.ui.components.MicroTag
import com.system.arise.ui.components.SubPanel
import com.system.arise.ui.components.SysButton
import com.system.arise.ui.components.SystemEnergyBar
import com.system.arise.ui.components.SystemInputField
import com.system.arise.ui.components.SystemOverlayBox
import com.system.arise.ui.theme.SystemThemeTokens
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SystemModalHost(
    activeModal: ActiveModal?,
    state: AppState,
    onDismiss: () -> Unit,
    onCreateQuest: (String, String, QuestCategory, QuestDifficulty, AttributeType, Int, Boolean) -> Unit,
    onUnlockSkillNode: (String) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onConfirmReset: () -> Unit,
    onConfirmAbandonFocus: () -> Unit
) {
    SystemOverlayBox(
        activeItem = activeModal,
        onDismiss = onDismiss,
        titleFor = { modal ->
            when (modal) {
                ActiveModal.RankConstellation -> "RANK CONSTELLATION"
                ActiveModal.MultiplierBreakdown -> "GLOBAL MULTIPLIER"
                is ActiveModal.StatDetail -> "STAT // ${modal.attribute.tag}"
                is ActiveModal.QuestCreator -> "QUEST CREATOR"
                ActiveModal.Achievements -> "SYSTEM ACHIEVEMENTS"
                ActiveModal.SkillTree -> "SKILL & GROWTH TREE"
                ActiveModal.BackupIo -> "JSON BACKUP I/O"
                ActiveModal.ResetConfirm -> "SYSTEM RESET"
                ActiveModal.AbandonFocusConfirm -> "ABANDON SESSION"
            }
        },
        themeFor = { modal ->
            when (modal) {
                ActiveModal.RankConstellation,
                ActiveModal.MultiplierBreakdown,
                ActiveModal.Achievements -> CardThemePreset.AMBER
                ActiveModal.SkillTree -> CardThemePreset.MONARCH
                ActiveModal.ResetConfirm,
                ActiveModal.AbandonFocusConfirm -> CardThemePreset.CRIMSON
                else -> CardThemePreset.BLUE
            }
        }
    ) { modal, requestClose ->
        when (modal) {
            ActiveModal.RankConstellation -> RankConstellationBody(state)
            ActiveModal.MultiplierBreakdown -> MultiplierBody(state)
            is ActiveModal.StatDetail -> StatDetailBody(state, modal.attribute)
            is ActiveModal.QuestCreator -> QuestCreatorBody(
                initialCategory = modal.presetCategory,
                onCreate = { title, desc, cat, diff, attr, target, urgent ->
                    onCreateQuest(title, desc, cat, diff, attr, target, urgent)
                    requestClose()
                }
            )
            ActiveModal.Achievements -> AchievementsBody(state)
            ActiveModal.SkillTree -> SkillTreeBody(state, onUnlockSkillNode)
            ActiveModal.BackupIo -> BackupIoBody(
                onExport = onExportJson,
                onImport = { raw ->
                    if (onImportJson(raw)) requestClose()
                }
            )
            ActiveModal.ResetConfirm -> ResetConfirmBody(onConfirmReset, requestClose)
            ActiveModal.AbandonFocusConfirm -> AbandonFocusBody(onConfirmAbandonFocus, requestClose)
        }
    }
}

@Composable
private fun RankConstellationBody(state: AppState) {
    val score = RpgEngine.rankScore(state)
    val curr = RpgEngine.currentRank(state)
    Text(
        text = "RANK SCORE: $score  (Total XP + Streak + Study×Life Balance)",
        style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.GoldBright, fontSize = 11.sp, tabularNums = true)
    )
    Spacer(Modifier.height(10.dp))
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        PlayerRank.entries.forEach { rank ->
            val reached = score >= rank.minScore
            val isCurr = rank == curr
            SubPanel(
                theme = if (isCurr) CardThemePreset.AMBER else if (reached) CardThemePreset.BLUE else CardThemePreset.SLATE,
                borderAlpha = if (isCurr) 0.9f else if (reached) 0.45f else 0.25f
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlowingText(
                        text = "${if (isCurr) "▸ " else ""}${rank.displayName}",
                        theme = if (isCurr) CardThemePreset.AMBER else CardThemePreset.BLUE,
                        color = if (reached) SystemThemeTokens.IceWhite else SystemThemeTokens.SlateLabel,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${rank.minScore} PTS",
                        style = SystemThemeTokens.bodyStyle(
                            color = if (isCurr) SystemThemeTokens.GoldCore else SystemThemeTokens.SlateLabel,
                            fontSize = 10.sp,
                            tabularNums = true
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MultiplierBody(state: AppState) {
    val items = RpgEngine.multiplierBreakdown(state)
    val total = RpgEngine.globalMultiplier(state)
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        items.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(item.label, style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.IceWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold))
                    Text(item.detail, style = SystemThemeTokens.bodyStyle(fontSize = 9.sp))
                }
                Text(
                    text = String.format(Locale.US, "+%.2fx", item.value),
                    style = SystemThemeTokens.bodyStyle(color = Color(0xFFD8F8FF), fontSize = 12.sp, fontWeight = FontWeight.Bold, tabularNums = true)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(SystemThemeTokens.GoldBright, Color.Transparent)))
        )
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            GlowingText("GLOBAL MULTIPLIER", theme = CardThemePreset.AMBER, color = SystemThemeTokens.GoldCore, fontSize = 12.sp)
            GlowingText(String.format(Locale.US, "x%.2f", total), theme = CardThemePreset.AMBER, color = SystemThemeTokens.GoldCore, fontSize = 16.sp, tabularNums = true)
        }
    }
}

@Composable
private fun StatDetailBody(state: AppState, attrType: AttributeType) {
    val stat = state.attributes.find { it.type == attrType } ?: return
    GlowingText(
        text = "[ ${stat.type.tag} ] ${stat.type.fullName.uppercase()}",
        theme = CardThemePreset.BLUE,
        fontSize = 14.sp
    )
    Spacer(Modifier.height(4.dp))
    Text(stat.type.domain, style = SystemThemeTokens.bodyStyle(fontSize = 11.sp))
    Spacer(Modifier.height(10.dp))
    Text(
        text = "LEVEL ${stat.level}   •   ${stat.xp} TOTAL XP   •   WEEKLY DELTA ${if (stat.weeklyDelta >= 0) "+" else ""}${stat.weeklyDelta}",
        style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.IceWhite, fontSize = 11.sp, tabularNums = true)
    )
    Spacer(Modifier.height(6.dp))
    SystemEnergyBar(progress = stat.progress, theme = CardThemePreset.BLUE, height = 8.dp)
    Spacer(Modifier.height(4.dp))
    Text(
        text = "[ ${stat.xpInLevel} / ${stat.xpNeeded} XP TO LV.${stat.level + 1} ]",
        style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, tabularNums = true)
    )
}

@Composable
private fun QuestCreatorBody(
    initialCategory: QuestCategory,
    onCreate: (String, String, QuestCategory, QuestDifficulty, AttributeType, Int, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(initialCategory) }
    var difficulty by remember { mutableStateOf(QuestDifficulty.C) }
    var attribute by remember {
        mutableStateOf(if (initialCategory == QuestCategory.STUDY) AttributeType.INT else AttributeType.VIT)
    }

    SystemInputField(value = title, onValueChange = { title = it }, placeholder = "Quest Title")
    Spacer(Modifier.height(6.dp))
    SystemInputField(value = desc, onValueChange = { desc = it }, placeholder = "Brief objective / note", singleLine = false, minLines = 2)
    Spacer(Modifier.height(8.dp))

    Text("CATEGORY", style = SystemThemeTokens.bodyStyle(fontSize = 9.sp, letterSpacing = 1.sp))
    Spacer(Modifier.height(4.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        QuestCategory.entries.forEach { cat ->
            MicroTag(label = cat.label, theme = CardThemePreset.BLUE, selected = category == cat, onClick = { category = cat })
        }
    }
    Spacer(Modifier.height(8.dp))

    Text("DIFFICULTY RANK", style = SystemThemeTokens.bodyStyle(fontSize = 9.sp, letterSpacing = 1.sp))
    Spacer(Modifier.height(4.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        items(QuestDifficulty.entries) { diff ->
            MicroTag(label = "${diff.code} (+${diff.xpReward})", theme = diff.theme, selected = difficulty == diff, onClick = { difficulty = diff })
        }
    }
    Spacer(Modifier.height(8.dp))

    Text("PRIMARY ATTRIBUTE", style = SystemThemeTokens.bodyStyle(fontSize = 9.sp, letterSpacing = 1.sp))
    Spacer(Modifier.height(4.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        items(AttributeType.entries) { attr ->
            MicroTag(label = "[ ${attr.tag} ]", theme = CardThemePreset.AMBER, selected = attribute == attr, onClick = { attribute = attr })
        }
    }
    Spacer(Modifier.height(12.dp))
    SysButton(
        text = "REGISTER QUEST",
        theme = CardThemePreset.AMBER,
        filled = true,
        enabled = title.isNotBlank(),
        modifier = Modifier.fillMaxWidth(),
        onClick = { onCreate(title, desc, category, difficulty, attribute, 1, category == QuestCategory.DAILY) }
    )
}

@Composable
private fun AchievementsBody(state: AppState) {
    var filter by remember { mutableStateOf("ALL") }
    val cats = listOf("ALL", "UNLOCKED", "STUDY", "LIFE", "RANK")
    val filtered = state.achievements.filter { a ->
        when (filter) {
            "UNLOCKED" -> a.unlocked
            "STUDY" -> a.category == "STUDY"
            "LIFE" -> a.category == "LIFE"
            "RANK" -> a.category == "RANK" || a.category == "DISCIPLINE"
            else -> true
        }
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        items(cats) { c ->
            MicroTag(label = c, theme = CardThemePreset.AMBER, selected = filter == c, onClick = { filter = c })
        }
    }
    Spacer(Modifier.height(10.dp))
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        filtered.forEach { ach ->
            var expanded by remember(ach.id) { mutableStateOf(false) }
            SubPanel(
                theme = if (ach.unlocked) CardThemePreset.AMBER else CardThemePreset.SLATE,
                borderAlpha = if (ach.unlocked) 0.75f else 0.3f,
                onClick = { expanded = !expanded }
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    GlowingText(
                        text = "${if (ach.unlocked) "★ " else "◇ "}${ach.title}",
                        theme = if (ach.unlocked) CardThemePreset.AMBER else CardThemePreset.SLATE,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "+${String.format(Locale.US, "%.2fx", ach.multiplierBonus)}",
                        style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.GoldCore, fontSize = 10.sp, tabularNums = true)
                    )
                }
                Spacer(Modifier.height(4.dp))
                SystemEnergyBar(progress = ach.progress, theme = if (ach.unlocked) CardThemePreset.AMBER else CardThemePreset.SLATE, height = 5.dp)
                if (expanded || !ach.unlocked) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${ach.description}  [${ach.current} / ${ach.target}]",
                        style = SystemThemeTokens.bodyStyle(fontSize = 9.sp, tabularNums = true)
                    )
                }
            }
        }
    }
}

@Composable
private fun SkillTreeBody(
    state: AppState,
    onUnlockNode: (String) -> Unit
) {
    var selectedNodeId by remember { mutableStateOf(state.skillNodes.firstOrNull()?.id) }
    val nodes = state.skillNodes
    val pal = SystemThemeTokens.paletteFor(CardThemePreset.MONARCH)

    Text(
        text = "SPENDABLE XP: [ ${state.spendableXp} ]   •   TAP A NODE TO INSPECT",
        style = SystemThemeTokens.bodyStyle(color = pal.bright, fontSize = 10.sp, fontWeight = FontWeight.Bold, tabularNums = true)
    )
    Spacer(Modifier.height(8.dp))

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .background(Color(0xFF060212))
            .border(1.dp, pal.bright.copy(alpha = 0.4f))
    ) {
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()

        // Energy conduits canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            nodes.forEach { node ->
                val to = Offset(node.x * size.width, node.y * size.height)
                node.parentIds.forEach { pid ->
                    val parent = nodes.find { it.id == pid } ?: return@forEach
                    val from = Offset(parent.x * size.width, parent.y * size.height)
                    val color = when {
                        node.unlocked && parent.unlocked -> pal.bright
                        parent.unlocked -> pal.bright.copy(alpha = 0.6f)
                        else -> Color(0xFF334155)
                    }
                    val effect = if (!node.unlocked && parent.unlocked)
                        PathEffect.dashPathEffect(floatArrayOf(8f, 6f)) else null
                    drawLine(color = color, start = from, end = to, strokeWidth = if (node.unlocked) 2.6.dp.toPx() else 1.5.dp.toPx(), pathEffect = effect)
                }
            }
        }

        // Interactive Nodes
        nodes.forEach { node ->
            val parentReady = node.parentIds.all { pid -> nodes.any { it.id == pid && it.unlocked } }
            val isSel = selectedNodeId == node.id
            val nodeTheme = when {
                node.unlocked -> CardThemePreset.MONARCH
                parentReady -> CardThemePreset.AMBER
                else -> CardThemePreset.SLATE
            }
            val nodePal = SystemThemeTokens.paletteFor(nodeTheme)
            val nodeSize = 36.dp
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (node.x * wPx - nodeSize.toPx() / 2f).roundToInt(),
                            y = (node.y * hPx - nodeSize.toPx() / 2f).roundToInt()
                        )
                    }
                    .size(nodeSize)
                    .background(if (node.unlocked) nodePal.mid.copy(alpha = 0.65f) else Color(0xFF0A0F1F))
                    .border(if (isSel) 2.dp else 1.dp, if (isSel) SystemThemeTokens.IceWhite else nodePal.bright)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { selectedNodeId = node.id },
                contentAlignment = Alignment.Center
            ) {
                GlowingText(
                    text = node.attribute.tag,
                    theme = nodeTheme,
                    fontSize = 9.sp,
                    letterSpacing = 0.2.sp
                )
            }
        }
    }

    Spacer(Modifier.height(10.dp))
    val sel = nodes.find { it.id == selectedNodeId }
    if (sel != null) {
        val parentsOk = sel.parentIds.all { pid -> nodes.any { it.id == pid && it.unlocked } }
        SubPanel(theme = CardThemePreset.MONARCH, borderAlpha = 0.65f) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                GlowingText(sel.title, theme = CardThemePreset.MONARCH, fontSize = 12.sp)
                Text(sel.bonusLabel, style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.GoldCore, fontSize = 10.sp))
            }
            Spacer(Modifier.height(3.dp))
            Text(sel.description, style = SystemThemeTokens.bodyStyle(fontSize = 10.sp))
            Spacer(Modifier.height(8.dp))
            SysButton(
                text = when {
                    sel.unlocked -> "UNLOCKED"
                    !parentsOk -> "LOCKED (NEED PARENT)"
                    else -> "UNLOCK (${sel.costXp} XP)"
                },
                theme = CardThemePreset.MONARCH,
                filled = !sel.unlocked && parentsOk,
                enabled = !sel.unlocked && parentsOk && state.spendableXp >= sel.costXp,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onUnlockNode(sel.id) }
            )
        }
    }
}

@Composable
private fun BackupIoBody(
    onExport: () -> String,
    onImport: (String) -> Unit
) {
    var payload by remember { mutableStateOf(onExport()) }
    Text(
        text = "Copy this JSON to save your offline backup, or paste a saved JSON payload below and tap IMPORT.",
        style = SystemThemeTokens.bodyStyle(fontSize = 10.sp)
    )
    Spacer(Modifier.height(8.dp))
    SystemInputField(
        value = payload,
        onValueChange = { payload = it },
        placeholder = "Paste backup JSON here...",
        singleLine = false,
        minLines = 6
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SysButton(
            text = "REFRESH EXPORT",
            theme = CardThemePreset.BLUE,
            modifier = Modifier.weight(1f),
            onClick = { payload = onExport() }
        )
        SysButton(
            text = "IMPORT JSON",
            theme = CardThemePreset.AMBER,
            filled = true,
            modifier = Modifier.weight(1f),
            onClick = { onImport(payload) }
        )
    }
}

@Composable
private fun ResetConfirmBody(onConfirm: () -> Unit, onCancel: () -> Unit) {
    GlowingText("⚠ CONFIRM SYSTEM REINITIALIZATION", theme = CardThemePreset.CRIMSON, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    Text(
        text = "This wipes all quests, habits, study logs, XP, and settings back to Day 1 defaults. Export a JSON backup first if you want to keep your progress.",
        style = SystemThemeTokens.bodyStyle(color = Color(0xFFFFB3C1), fontSize = 11.sp)
    )
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SysButton(text = "CANCEL", theme = CardThemePreset.SLATE, modifier = Modifier.weight(1f), onClick = onCancel)
        SysButton(text = "WIPE & RESET", theme = CardThemePreset.CRIMSON, filled = true, modifier = Modifier.weight(1f), onClick = onConfirm)
    }
}

@Composable
private fun AbandonFocusBody(onConfirm: () -> Unit, onCancel: () -> Unit) {
    GlowingText("ABANDON ACTIVE FOCUS SESSION?", theme = CardThemePreset.CRIMSON, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Elapsed time in this session will be discarded and zero XP will be awarded.",
        style = SystemThemeTokens.bodyStyle(color = Color(0xFFFFB3C1), fontSize = 11.sp)
    )
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SysButton(text = "KEEP GOING", theme = CardThemePreset.BLUE, modifier = Modifier.weight(1f), onClick = onCancel)
        SysButton(text = "ABANDON", theme = CardThemePreset.CRIMSON, filled = true, modifier = Modifier.weight(1f), onClick = onConfirm)
    }
}
