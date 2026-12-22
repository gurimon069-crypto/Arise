package com.system.arise

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.ActiveModal
import com.system.arise.data.AppTab
import com.system.arise.data.QuestCategory
import com.system.arise.data.QuestDifficulty
import com.system.arise.data.RankTier
import com.system.arise.data.RoutineBlock
import com.system.arise.data.StatType
import com.system.arise.data.SystemRepository
import com.system.arise.data.SystemState
import com.system.arise.theme.ProvideSystemConfig
import com.system.arise.theme.SystemColors
import com.system.arise.theme.SystemPalettes
import com.system.arise.theme.bodyTextStyle
import com.system.arise.theme.glowTextStyle
import com.system.arise.ui.components.LivingVoidBackground
import com.system.arise.ui.components.SystemBottomNav
import com.system.arise.ui.components.SystemButton
import com.system.arise.ui.components.SystemChip
import com.system.arise.ui.components.SystemEnergyBar
import com.system.arise.ui.components.SystemInput
import com.system.arise.ui.components.SystemOverlayBox
import com.system.arise.ui.components.SystemSectionHeader
import com.system.arise.ui.screens.AnalyticsScreen
import com.system.arise.ui.screens.DailyLifeScreen
import com.system.arise.ui.screens.QuestsScreen
import com.system.arise.ui.screens.StatusScreen
import com.system.arise.ui.screens.StudyHubScreen
import com.system.arise.ui.screens.SystemSettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = SystemRepository(applicationContext)
        setContent {
            SystemAriseApp(repository)
        }
    }
}

@Composable
private fun SystemAriseApp(repo: SystemRepository) {
    val state by repo.state.collectAsState()
    val view = LocalView.current
    val context = LocalContext.current

    var activeTab by remember { mutableStateOf(AppTab.STATUS) }
    var activeModal by remember { mutableStateOf<ActiveModal?>(null) }

    val onHapticTick: () -> Unit = {
        if (state.settings.hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
    }

    val multipliers = remember(state.streakDays, state.stats, state.focusSessionsCompleted, state.skillNodes) {
        repo.calculateMultipliers(state)
    }
    val diagnostics = remember(state.stats, state.habits, state.subjects) {
        repo.computeDiagnostics(state)
    }

    ProvideSystemConfig(config = state.settings, onHapticTick = onHapticTick) {
        Box(modifier = Modifier.fillMaxSize().background(SystemColors.VoidBlack)) {
            // Persistent Living Void Background behind all tabs
            LivingVoidBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        AppTab.STATUS -> StatusScreen(
                            state = state,
                            multipliers = multipliers,
                            onOpenModal = { activeModal = it },
                            onNavigate = { activeTab = it },
                            onCompleteQuest = repo::toggleQuestComplete
                        )
                        AppTab.STUDY -> StudyHubScreen(
                            state = state,
                            onCompleteFocus = { mins -> repo.completeFocusSession(mins) },
                            onAdvanceTopic = repo::advanceSubjectTopic,
                            onReviewCard = repo::reviewFlashcard,
                            onOpenModal = { activeModal = it }
                        )
                        AppTab.LIFE -> DailyLifeScreen(
                            state = state,
                            onToggleHabit = repo::toggleHabit,
                            onSetEnergyMood = repo::setEnergyMood,
                            onCompleteQuest = repo::toggleQuestComplete,
                            onOpenModal = { activeModal = it }
                        )
                        AppTab.ANALYTICS -> AnalyticsScreen(
                            state = state,
                            multipliers = multipliers,
                            diagnostics = diagnostics,
                            onAddRecoveryQuest = { t, d, cat, diff, stat ->
                                repo.addQuest(t, d, cat, diff, stat)
                            }
                        )
                        AppTab.QUESTS -> QuestsScreen(
                            state = state,
                            onCompleteQuest = repo::toggleQuestComplete,
                            onOpenModal = { activeModal = it }
                        )
                        AppTab.SYSTEM -> SystemSettingsScreen(
                            state = state,
                            onUpdateSettings = repo::updateSettings,
                            onUpdatePlayerName = repo::updatePlayerName,
                            onOpenModal = { activeModal = it }
                        )
                    }
                }

                SystemBottomNav(activeTab = activeTab, onSelect = { activeTab = it })
            }

            // Single Shared Exit-Latch In-Window Modal Host
            SystemOverlayBox(
                activeModal = activeModal,
                onDismissFinished = { activeModal = null },
                paletteForModal = { modal ->
                    when (modal) {
                        ActiveModal.Achievements -> SystemPalettes.QuestAmber
                        ActiveModal.SkillTree -> SystemPalettes.MonarchPurple
                        ActiveModal.ConfirmReset -> SystemPalettes.WarningCrimson
                        ActiveModal.MultiplierBreakdown -> SystemPalettes.QuestAmber
                        else -> state.settings.activePalette
                    }
                },
                titleForModal = { modal ->
                    when (modal) {
                        ActiveModal.RankConstellation -> "RANK CONSTELLATION"
                        ActiveModal.MultiplierBreakdown -> "GLOBAL MULTIPLIER"
                        ActiveModal.Achievements -> "SYSTEM ACHIEVEMENTS"
                        ActiveModal.SkillTree -> "SKILL & GROWTH TREE"
                        ActiveModal.CreateQuest -> "NEW QUEST"
                        is ActiveModal.AddSubject -> "ADD SUBJECT"
                        is ActiveModal.AddFlashcard -> "NEW FLASHCARD"
                        is ActiveModal.AddHabit -> "ADD HABIT"
                        ActiveModal.ExportJson -> "EXPORT BACKUP JSON"
                        ActiveModal.ImportJson -> "IMPORT BACKUP JSON"
                        ActiveModal.ConfirmReset -> "CONFIRM RESET"
                        is ActiveModal.StatDetail -> "[ ${modal.stat.code} ] ${modal.stat.label.uppercase()}"
                        ActiveModal.FocusFullscreen -> "FOCUS MODE"
                    }
                },
                headerGlyphForModal = { modal ->
                    when (modal) {
                        ActiveModal.Achievements -> "★"
                        ActiveModal.SkillTree -> "◈"
                        ActiveModal.MultiplierBreakdown -> "×"
                        else -> "!"
                    }
                }
            ) { modal, close ->
                ModalBodyContent(
                    modal = modal,
                    state = state,
                    repo = repo,
                    context = context,
                    onClose = close
                )
            }
        }
    }
}

@Composable
private fun ModalBodyContent(
    modal: ActiveModal,
    state: SystemState,
    repo: SystemRepository,
    context: Context,
    onClose: () -> Unit
) {
    val palette = state.settings.activePalette
    when (modal) {
        ActiveModal.RankConstellation -> {
            SystemSectionHeader("ASCENSION TIERS", palette = palette, trailing = "SCORE: ${state.rankScore}")
            Spacer(modifier = Modifier.height(8.dp))
            RankTier.entries.forEach { tier ->
                val achieved = state.rankScore >= tier.minScore
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(0.75.dp, if (tier == state.rank) palette.core else palette.bright.copy(alpha = if (achieved) 0.5f else 0.2f), RectangleShape)
                        .background(if (tier == state.rank) palette.mid.copy(alpha = 0.28f) else Color.Transparent)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${tier.title} ▸ ${tier.subtitle}",
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = bodyTextStyle(11.5.sp, if (achieved) SystemColors.TextPrimary else SystemColors.TextMuted, FontWeight.Bold)
                    )
                    Text(
                        text = "${tier.minScore}+",
                        maxLines = 1,
                        softWrap = false,
                        style = bodyTextStyle(11.sp, if (achieved) palette.bright else SystemColors.TextMuted, tabular = true)
                    )
                }
            }
        }

        ActiveModal.MultiplierBreakdown -> {
            val m = repo.calculateMultipliers(state)
            val rows = listOf(
                "ACTIVE STREAK (${state.streakDays}D)" to String.format("×%.2f", m.streakMultiplier),
                "ATTRIBUTE BALANCE" to String.format("×%.2f", m.balanceMultiplier),
                "FOCUS SESSIONS (${state.focusSessionsCompleted})" to String.format("×%.2f", m.focusMultiplier),
                "SKILL CONDUITS" to String.format("+%.2f", m.skillBonus)
            )
            rows.forEach { (k, v) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(k, style = bodyTextStyle(12.sp, SystemColors.TextPrimary))
                    Text(v, style = bodyTextStyle(12.sp, SystemPalettes.SystemBlue.bright, FontWeight.Bold, tabular = true))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("GLOBAL MULTIPLIER", style = bodyTextStyle(12.5.sp, SystemColors.TextPrimary, FontWeight.Bold))
                Text(
                    text = String.format("×%.2f", m.globalMultiplier),
                    style = glowTextStyle(SystemPalettes.QuestAmber, state.settings.textGlow, fontSize = 20.sp, color = SystemColors.MultiplierGold, tabular = true)
                )
            }
        }

        ActiveModal.Achievements -> {
            var expandedId by remember { mutableStateOf<String?>(null) }
            val unlockedCount = state.achievements.count { it.unlocked }
            SystemSectionHeader("MASTERY", palette = SystemPalettes.QuestAmber, trailing = "[ $unlockedCount / ${state.achievements.size} ]")
            Spacer(modifier = Modifier.height(8.dp))
            state.achievements.forEach { ac ->
                val expanded = expandedId == ac.id
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(0.8.dp, if (ac.unlocked) SystemPalettes.QuestAmber.bright else SystemPalettes.LockedSlate.bright.copy(alpha = 0.45f), RectangleShape)
                        .background(if (ac.unlocked) Color(0xFF281800).copy(alpha = 0.55f) else Color(0xFF0A101D).copy(alpha = 0.65f))
                        .clickable { expandedId = if (expanded) null else ac.id }
                        .padding(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (ac.unlocked) "★ ${ac.title}" else "LOCKED · ${ac.title}",
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = bodyTextStyle(12.sp, if (ac.unlocked) SystemPalettes.QuestAmber.core else SystemPalettes.LockedSlate.core, FontWeight.Bold)
                        )
                        Text(
                            text = "+${ac.xpBonus} XP",
                            maxLines = 1,
                            softWrap = false,
                            style = bodyTextStyle(10.5.sp, if (ac.unlocked) SystemPalettes.QuestAmber.bright else SystemColors.TextSecondary, tabular = true)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    SystemEnergyBar(ac.fraction, palette = if (ac.unlocked) SystemPalettes.QuestAmber else SystemPalettes.LockedSlate, height = 5.dp)
                    if (expanded || state.settings.showLockedDetails) {
                        Spacer(modifier = Modifier.height(5.dp))
                        Text("${ac.description} (${ac.progress}/${ac.target})", style = bodyTextStyle(11.sp, SystemColors.TextSecondary, tabular = true))
                    }
                }
            }
        }

        ActiveModal.SkillTree -> {
            var selectedNodeId by remember { mutableStateOf(state.skillNodes.firstOrNull()?.id) }
            val mp = SystemPalettes.MonarchPurple
            SystemSectionHeader("CONDUIT CONSTELLATION", palette = mp, trailing = "SP: ${state.skillPoints}")
            Spacer(modifier = Modifier.height(10.dp))

            // Node-linked energy conduit Canvas
            val nodes = state.skillNodes
            Box(modifier = Modifier.fillMaxWidth().height(210.dp).border(0.75.dp, mp.bright.copy(alpha = 0.45f), RectangleShape).background(Color(0xFF0A0216))) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    fun nodePos(row: Int, col: Int): Offset = Offset(
                        x = size.width * (0.20f + col * 0.30f),
                        y = size.height * (0.20f + row * 0.32f)
                    )
                    nodes.forEach { n ->
                        val reqId = n.requiredNodeId
                        if (reqId != null) {
                            val parent = nodes.find { it.id == reqId }
                            if (parent != null) {
                                val active = parent.unlocked && n.unlocked
                                drawLine(
                                    color = if (active) mp.core else mp.mid.copy(alpha = 0.45f),
                                    start = nodePos(parent.row, parent.col),
                                    end = nodePos(n.row, n.col),
                                    strokeWidth = if (active) 2.5.dp.toPx() else 1.2.dp.toPx()
                                )
                            }
                        }
                    }
                    nodes.forEach { n ->
                        val p = nodePos(n.row, n.col)
                        drawRect(
                            color = if (n.unlocked) mp.bright else if (n.id == selectedNodeId) mp.core else Color(0xFF1F0A38),
                            topLeft = Offset(p.x - 12.dp.toPx(), p.y - 12.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(24.dp.toPx(), 24.dp.toPx())
                        )
                    }
                }
                // Tappable overlay labels
                nodes.forEach { n ->
                    val xFrac = 0.20f + n.col * 0.30f
                    val yFrac = 0.20f + n.row * 0.32f
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(
                                    start = (xFrac * 240).dp,
                                    top = (yFrac * 175).dp
                                )
                                .width(56.dp)
                                .height(36.dp)
                                .clickable { selectedNodeId = n.id }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            // Node quick selector strip + docked inspector
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                nodes.take(4).forEach { n ->
                    SystemChip(n.branch.code, selectedNodeId == n.id, { selectedNodeId = n.id }, palette = mp, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            val sel = nodes.find { it.id == selectedNodeId }
            if (sel != null) {
                val prereqMet = sel.requiredNodeId == null || nodes.any { it.id == sel.requiredNodeId && it.unlocked }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, mp.bright.copy(alpha = 0.6f), RectangleShape)
                        .background(Color(0xFF120324).copy(alpha = 0.8f))
                        .padding(10.dp)
                ) {
                    Text("${sel.title}  [${sel.branch.code}]", style = bodyTextStyle(12.5.sp, mp.core, FontWeight.Bold))
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(sel.description, style = bodyTextStyle(11.5.sp, SystemColors.TextSecondary))
                    Spacer(modifier = Modifier.height(8.dp))
                    SystemButton(
                        text = when {
                            sel.unlocked -> "UNLOCKED"
                            !prereqMet -> "LOCKED (PREREQ)"
                            state.skillPoints < sel.costPoints -> "NEED ${sel.costPoints} SP"
                            else -> "UNLOCK (${sel.costPoints} SP)"
                        },
                        onClick = { repo.unlockSkillNode(sel.id) },
                        enabled = !sel.unlocked && prereqMet && state.skillPoints >= sel.costPoints,
                        palette = mp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        ActiveModal.CreateQuest -> {
            var title by remember { mutableStateOf("") }
            var desc by remember { mutableStateOf("") }
            var cat by remember { mutableStateOf(QuestCategory.STUDY) }
            var diff by remember { mutableStateOf(QuestDifficulty.D) }
            var stat by remember { mutableStateOf(StatType.INT) }

            SystemInput(title, { title = it }, "QUEST TITLE", palette = palette)
            Spacer(modifier = Modifier.height(8.dp))
            SystemInput(desc, { desc = it }, "BRIEF DESCRIPTION", palette = palette)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                QuestCategory.entries.forEach { c ->
                    SystemChip(c.name, cat == c, { cat = c }, palette = palette, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                QuestDifficulty.entries.forEach { d ->
                    SystemChip(d.code, diff == d, { diff = d }, palette = palette, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                StatType.entries.forEach { st ->
                    SystemChip(st.code, stat == st, { stat = st }, palette = palette, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            SystemButton(
                text = "REGISTER QUEST",
                onClick = {
                    if (title.isNotBlank()) {
                        repo.addQuest(title, desc, cat, diff, stat)
                        onClose()
                    }
                },
                palette = palette,
                accentFilled = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        is ActiveModal.AddSubject -> {
            var name by remember { mutableStateOf("") }
            var topics by remember { mutableStateOf("10") }
            var exam by remember { mutableStateOf("") }
            SystemInput(name, { name = it }, "SUBJECT NAME", palette = palette)
            Spacer(modifier = Modifier.height(8.dp))
            SystemInput(topics, { topics = it.filter { ch -> ch.isDigit() } }, "TOTAL TOPICS", palette = palette)
            Spacer(modifier = Modifier.height(8.dp))
            SystemInput(exam, { exam = it }, "EXAM DATE (YYYY-MM-DD, OPTIONAL)", palette = palette)
            Spacer(modifier = Modifier.height(10.dp))
            SystemButton(
                text = "ADD SUBJECT",
                onClick = {
                    if (name.isNotBlank()) {
                        repo.addSubject(name, topics.toIntOrNull() ?: 10, exam)
                        onClose()
                    }
                },
                palette = palette,
                accentFilled = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        is ActiveModal.AddFlashcard -> {
            var prompt by remember { mutableStateOf("") }
            var answer by remember { mutableStateOf("") }
            SystemInput(prompt, { prompt = it }, "QUESTION / PROMPT", palette = SystemPalettes.MonarchPurple, singleLine = false, minHeight = 56.dp)
            Spacer(modifier = Modifier.height(8.dp))
            SystemInput(answer, { answer = it }, "ANSWER / KEY INSIGHT", palette = SystemPalettes.MonarchPurple, singleLine = false, minHeight = 56.dp)
            Spacer(modifier = Modifier.height(10.dp))
            SystemButton(
                text = "SAVE TO VAULT",
                onClick = {
                    if (prompt.isNotBlank() && answer.isNotBlank()) {
                        repo.addFlashcard(modal.subjectId, prompt, answer)
                        onClose()
                    }
                },
                palette = SystemPalettes.MonarchPurple,
                accentFilled = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        is ActiveModal.AddHabit -> {
            var title by remember { mutableStateOf("") }
            var domain by remember { mutableStateOf("Health") }
            var block by remember { mutableStateOf(modal.defaultBlock) }
            var stat by remember { mutableStateOf(StatType.VIT) }
            SystemInput(title, { title = it }, "HABIT NAME", palette = palette)
            Spacer(modifier = Modifier.height(8.dp))
            SystemInput(domain, { domain = it }, "DOMAIN (HEALTH, SLEEP, CHORES...)", palette = palette)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                RoutineBlock.entries.forEach { b ->
                    SystemChip(b.label, block == b, { block = b }, palette = palette, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                StatType.entries.forEach { st ->
                    SystemChip(st.code, stat == st, { stat = st }, palette = palette, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            SystemButton(
                text = "REGISTER HABIT",
                onClick = {
                    if (title.isNotBlank()) {
                        repo.addHabit(title, domain, block, stat)
                        onClose()
                    }
                },
                palette = palette,
                accentFilled = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        ActiveModal.ExportJson -> {
            val json = remember { repo.exportJson() }
            var copied by remember { mutableStateOf(false) }
            Text(
                text = if (copied) "Copied portable JSON backup to clipboard." else "Copy this JSON string to back up or migrate your progress.",
                style = bodyTextStyle(11.5.sp, if (copied) palette.bright else SystemColors.TextSecondary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            SystemButton(
                text = if (copied) "COPIED" else "COPY TO CLIPBOARD",
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("SystemAriseBackup", json))
                    copied = true
                },
                palette = palette,
                accentFilled = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        ActiveModal.ImportJson -> {
            var raw by remember { mutableStateOf("") }
            var status by remember { mutableStateOf("") }
            SystemInput(raw, { raw = it }, "PASTE JSON BACKUP HERE", palette = palette, singleLine = false, minHeight = 110.dp)
            if (status.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(status, style = bodyTextStyle(11.sp, SystemPalettes.WarningCrimson.bright))
            }
            Spacer(modifier = Modifier.height(10.dp))
            SystemButton(
                text = "RESTORE SAVE",
                onClick = {
                    repo.importJson(raw)
                        .onSuccess { onClose() }
                        .onFailure { status = "Invalid JSON backup: ${it.message ?: "parse error"}" }
                },
                palette = palette,
                accentFilled = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        ActiveModal.ConfirmReset -> {
            var armed by remember { mutableStateOf(false) }
            Text(
                text = "This permanently resets all XP, streaks, quests, habits, subjects, flashcards, and skill nodes to Level 1.",
                style = bodyTextStyle(12.5.sp, SystemColors.TextPrimary)
            )
            Spacer(modifier = Modifier.height(12.dp))
            SystemButton(
                text = if (armed) "CONFIRM PERMANENT RESET" else "ARM RESET",
                onClick = {
                    if (!armed) armed = true else {
                        repo.resetAllData()
                        onClose()
                    }
                },
                palette = SystemPalettes.WarningCrimson,
                accentFilled = armed,
                modifier = Modifier.fillMaxWidth()
            )
        }

        is ActiveModal.StatDetail -> {
            val st = state.stats[modal.stat]
            Text(modal.stat.description, style = bodyTextStyle(12.5.sp, SystemColors.TextPrimary))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "LEVEL ${st?.level ?: 1}  ·  ${st?.xp ?: 0} XP  ·  WEEKLY Δ+${st?.weeklyDelta ?: 0} ${st?.trendGlyph ?: "▸"}",
                style = bodyTextStyle(12.sp, palette.bright, FontWeight.Bold, tabular = true)
            )
            Spacer(modifier = Modifier.height(6.dp))
            SystemEnergyBar(st?.levelProgress ?: 0f, palette = palette)
        }

        ActiveModal.FocusFullscreen -> {
            Text("Use the Study Hub Focus Chamber for Pomodoro, Deep Work, and Stopwatch sprints.", style = bodyTextStyle(12.sp, SystemColors.TextSecondary))
        }
    }
}
