package com.arise.focus.ui.screens

import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.BlurMaskFilter
import android.graphics.Paint as AndroidPaint
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Slider
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.activity.compose.BackHandler
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.arise.focus.service.PenaltyEvent
import com.arise.focus.service.SessionSafetyManager
import com.arise.focus.service.DungeonOutcome
import com.arise.focus.service.DungeonQuest
import com.arise.focus.service.DungeonQuestManager
import com.arise.focus.service.CustomDungeonManager
import com.arise.focus.service.JobChangeManager
import com.arise.focus.service.TrainingDungeon
import com.arise.focus.ui.components.CustomTrainingDungeonsDialog
import com.arise.focus.ui.components.JobChangeQuestsDialog
import com.arise.focus.ui.components.LightAodOverlay
import com.arise.focus.ui.components.DungeonOutcomeDialog
import com.arise.focus.ui.components.DungeonQuestBanner
import com.arise.focus.ui.components.DungeonQuestDialog
import com.arise.focus.ui.components.LowBatteryExitDialog
import com.arise.focus.ui.components.LowBatteryInlineBadge
import com.arise.focus.ui.components.PenaltyViolationDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.arise.focus.BuildConfig
import com.arise.focus.data.AchievementTitle
import com.arise.focus.data.AriseTab
import com.arise.focus.data.ClockMode
import com.arise.focus.data.FocusUiState
import com.arise.focus.data.GrowthPoint
import com.arise.focus.data.InstalledAppInfo
import com.arise.focus.data.PlayerStat
import com.arise.focus.data.SystemMode
import com.arise.focus.data.achievementTitles
import com.arise.focus.data.defaultGrowthHistory
import com.arise.focus.data.realPlayerStats
import com.arise.focus.data.rankTiers
import com.arise.focus.service.FocusBlockPrefs
import com.arise.focus.ui.components.GlowingText
import com.arise.focus.ui.components.InteractiveStatTile
import com.arise.focus.ui.components.QuestsDetailDialog
import com.arise.focus.ui.components.SealedDetailDialog
import com.arise.focus.ui.components.StatDetailType
import com.arise.focus.ui.components.StreakDetailDialog
import com.arise.focus.ui.components.SystemActionButton
import com.arise.focus.ui.components.SystemGlassPanel
import com.arise.focus.ui.components.SystemHeaderRow
import com.arise.focus.ui.theme.SystemColors
import com.arise.focus.ui.theme.SystemPalette
import com.arise.focus.ui.theme.paletteForMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import java.util.Locale

private val SovereignGoldCore = Color(0xFFFFD700)
private val SovereignGoldFilament = Color(0xFFFFF4B8)
private val SovereignGoldGlow = Color(0xFFFF9E00)

private fun setDndQuietMode(context: Context, enable: Boolean) {
    try {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.isNotificationPolicyAccessGranted) {
            nm.setInterruptionFilter(
                if (enable) NotificationManager.INTERRUPTION_FILTER_ALARMS
                else NotificationManager.INTERRUPTION_FILTER_ALL
            )
        }
    } catch (_: Exception) {
        // Ignore on restricted ROMs
    }
}

private fun toggleScreenPin(context: Context, enable: Boolean) {
    try {
        val activity = context as? Activity ?: return
        if (enable) activity.startLockTask() else activity.stopLockTask()
    } catch (_: Exception) {
        // Safe guard if lock task isn't allowed
    }
}

private fun openSystemSettings(context: Context, action: String) {
    try {
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {}
    }
}

@Composable
fun AriseFocusScreen(initialPenaltyApp: String? = null) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var playerName by remember { mutableStateOf(FocusBlockPrefs.getPlayerName(context)) }
    var showSystemSetup by remember { mutableStateOf(!FocusBlockPrefs.isOnboardingDone(context)) }
    var accessibilityOk by remember { mutableStateOf(FocusBlockPrefs.isAccessibilityEnabled(context)) }
    var dndOk by remember { mutableStateOf(FocusBlockPrefs.isDndGranted(context)) }
    var animSpeed by remember { mutableStateOf(FocusBlockPrefs.getAnimSpeed(context)) }

    // Automatically re-check permissions when returning from Android Settings
    DisposableEffect(context) {
        val owner = context as? LifecycleOwner
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                accessibilityOk = FocusBlockPrefs.isAccessibilityEnabled(context)
                dndOk = FocusBlockPrefs.isDndGranted(context)
            }
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }

    var state by remember {
        val mins = FocusBlockPrefs.getTotalMinutes(context)
        val level = FocusBlockPrefs.getLevel(context)
        val quests = FocusBlockPrefs.getQuests(context)
        val streak = FocusBlockPrefs.getStreak(context)
        val savedSealed = FocusBlockPrefs.getSealedPackages(context)
        val installed = FocusBlockPrefs.loadInstalledApps(context)
        FocusUiState(
            mode = if (initialPenaltyApp != null) SystemMode.PENALTY else SystemMode.STANDBY,
            playerLevel = level,
            xpProgress = ((mins % 60) / 60f).coerceIn(0f, 1f),
            completedQuests = quests,
            streakDays = streak,
            totalFocusMinutes = mins,
            installedApps = installed,
            sealedPackages = savedSealed,
            interceptedAppName = initialPenaltyApp
        ).let { mutableStateOf(it) }
    }

    val rawPalette = paletteForMode(state.mode)
    val palette = SystemPalette(
        deep = animateColorAsState(rawPalette.deep, spring(stiffness = Spring.StiffnessLow), label = "scDeep").value,
        core = animateColorAsState(rawPalette.core, spring(stiffness = Spring.StiffnessLow), label = "scCore").value,
        highlight = animateColorAsState(rawPalette.highlight, spring(stiffness = Spring.StiffnessLow), label = "scHi").value,
        filament = animateColorAsState(rawPalette.filament, spring(stiffness = Spring.StiffnessLow), label = "scFil").value,
        glassTop = animateColorAsState(rawPalette.glassTop, spring(stiffness = Spring.StiffnessLow), label = "scGT").value,
        glassMid = animateColorAsState(rawPalette.glassMid, spring(stiffness = Spring.StiffnessLow), label = "scGM").value,
        glassBottom = animateColorAsState(rawPalette.glassBottom, spring(stiffness = Spring.StiffnessLow), label = "scGB").value
    )

    // --- Low-Battery Safe Exit & Force-Restart / Reboot Penalty ---
    var batteryState by remember { mutableStateOf(SessionSafetyManager.readBatterySnapshot(context)) }
    var showLowBatteryExitDialog by remember { mutableStateOf(false) }
    var pendingPenalty by remember { mutableStateOf<PenaltyEvent?>(null) }
    var activeDungeon by remember { mutableStateOf<DungeonQuest?>(null) }
    var showDungeonDialog by remember { mutableStateOf(false) }
    var dungeonOutcome by remember { mutableStateOf<DungeonOutcome?>(null) }
    var showAodOverlay by remember { mutableStateOf(false) }
    var showTrainingDialog by remember { mutableStateOf(false) }
    var showJobChangeDialog by remember { mutableStateOf(false) }
    var customDungeons by remember { mutableStateOf(CustomDungeonManager.getAll(context)) }
    var activeTrainingId by remember { mutableStateOf<String?>(null) }
    var completedJobQuests by remember { mutableStateOf(JobChangeManager.getCompletedCount(context)) }

    LaunchedEffect(Unit) {
        val (quest, outcome) = DungeonQuestManager.checkAndTick(context, state.totalFocusMinutes)
        activeDungeon = quest
        if (outcome != null) {
            dungeonOutcome = outcome
            val updatedTotal = FocusBlockPrefs.getTotalMinutes(context)
            state = state.copy(
                mode = if (outcome is DungeonOutcome.Expired) SystemMode.PENALTY else state.mode,
                totalFocusMinutes = updatedTotal,
                playerLevel = FocusBlockPrefs.getLevel(context),
                streakDays = FocusBlockPrefs.getStreak(context),
                xpProgress = ((updatedTotal % 60) / 60f).coerceIn(0f, 1f)
            )
            if (outcome is DungeonOutcome.Expired) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    LaunchedEffect(Unit) {
        val event = SessionSafetyManager.checkAndApplyInterruptedPenalty(context)
        if (event != null) {
            val newTotal = FocusBlockPrefs.getTotalMinutes(context)
            val newLevel = FocusBlockPrefs.getLevel(context)
            val newStreak = FocusBlockPrefs.getStreak(context)
            state = state.copy(
                mode = SystemMode.PENALTY,
                totalFocusMinutes = newTotal,
                playerLevel = newLevel,
                streakDays = newStreak,
                xpProgress = ((newTotal % 60) / 60f).coerceIn(0f, 1f)
            )
            pendingPenalty = event
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    DisposableEffect(context) {
        val receiver = SessionSafetyManager.registerBatteryReceiver(context) { snapshot ->
            batteryState = snapshot
        }
        onDispose {
            try { context.unregisterReceiver(receiver) } catch (_: Exception) {}
        }
    }

    LaunchedEffect(state.mode, batteryState) {
        if (state.mode == SystemMode.ARISE_ACTIVE && batteryState.isCriticalLow) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            SessionSafetyManager.markSessionEndedCleanly(context)
            SessionSafetyManager.markSessionEndedCleanly(context)
FocusBlockPrefs.setActive(context, false, state.sealedPackages, state.strictLockEnabled)
            setDndQuietMode(context, false)
            toggleScreenPin(context, false)
            state = state.copy(
                mode = SystemMode.STANDBY,
                remainingSeconds = state.selectedMinutes * 60,
                elapsedStopwatchSeconds = 0
            )
            showLowBatteryExitDialog = true
        }
    }


    // iOS Unlock-style staggered spring & momentum choreography
    val headerProgress = remember { Animatable(0f) }
    val heroProgress = remember { Animatable(0f) }
    val navProgress = remember { Animatable(0f) }
    val unlockImpulse = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        val iosSpring = spring<Float>(dampingRatio = 0.74f, stiffness = 220f)
        launch {
            headerProgress.animateTo(1f, animationSpec = iosSpring)
        }
        launch {
            delay(55L)
            heroProgress.animateTo(1f, animationSpec = spring(dampingRatio = 0.70f, stiffness = 195f))
        }
        launch {
            delay(105L)
            navProgress.animateTo(1f, animationSpec = iosSpring)
        }
    }

    LaunchedEffect(state.mode) {
        // Momentum depth pop whenever locking or unlocking (iPhone Face ID feel)
        unlockImpulse.snapTo(0.94f)
        unlockImpulse.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.62f,
                stiffness = 280f
            ),
            initialVelocity = 3.2f
        )
    }

    fun recordSessionMinutes(minutesEarned: Int) {
        if (minutesEarned <= 0) return
        val newTotal = state.totalFocusMinutes + minutesEarned
        val newQuests = state.completedQuests + 1
        val newLevel = 1 + (newTotal / 60)
        val newStreak = if (state.streakDays == 0) 1 else state.streakDays
        FocusBlockPrefs.saveProgress(context, newLevel, newQuests, newStreak, newTotal)
        FocusBlockPrefs.addTodayMinutes(context, minutesEarned)
        val (dqNext, dqOutcome) = DungeonQuestManager.addProgress(context, minutesEarned)
        activeDungeon = dqNext
        activeTrainingId?.let { tdId ->
            customDungeons = CustomDungeonManager.markCompleted(context, tdId)
            activeTrainingId = null
        }
        if (JobChangeManager.isTrialActive(context) &&
            minutesEarned >= JobChangeManager.getActiveTrialMinutes(context)
        ) {
            completedJobQuests = JobChangeManager.incrementCompleted(context)
        }
        if (dqOutcome != null) {
            dungeonOutcome = dqOutcome
        }
        state = state.copy(
            totalFocusMinutes = newTotal,
            completedQuests = newQuests,
            playerLevel = newLevel,
            streakDays = newStreak,
            xpProgress = ((newTotal % 60) / 60f).coerceIn(0f, 1f)
        )
    }

    LaunchedEffect(state.mode, state.clockMode, state.remainingSeconds, state.elapsedStopwatchSeconds) {
        if (state.mode != SystemMode.ARISE_ACTIVE) return@LaunchedEffect

        if (state.clockMode == ClockMode.TIMER) {
            if (state.remainingSeconds > 0) {
                delay(1000L)
                state = state.copy(remainingSeconds = state.remainingSeconds - 1)
            } else {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                FocusBlockPrefs.setActive(context, false, state.sealedPackages, state.strictLockEnabled)
                setDndQuietMode(context, false)
                toggleScreenPin(context, false)
                recordSessionMinutes(state.selectedMinutes)
                state = state.copy(
                    mode = SystemMode.STANDBY,
                    remainingSeconds = state.selectedMinutes * 60
                )
            }
        } else {
            delay(1000L)
            state = state.copy(elapsedStopwatchSeconds = state.elapsedStopwatchSeconds + 1)
        }
    }


    BackHandler(
        enabled = state.showRankWindow || state.showAddAppDialog || state.showResetDialog ||
            state.currentTab != AriseTab.QUEST || state.mode == SystemMode.ARISE_ACTIVE
    ) {
        when {
            state.showRankWindow -> state = state.copy(showRankWindow = false)
            state.showAddAppDialog -> state = state.copy(showAddAppDialog = false)
            state.showResetDialog -> state = state.copy(showResetDialog = false)
            state.currentTab != AriseTab.QUEST -> state = state.copy(currentTab = AriseTab.QUEST)
            // During ARISE_ACTIVE, absorb back press to keep focus locked
        }
    }

    // THEMED PLAYER INTRODUCTION + PERMISSION PROMPTS
    if (showSystemSetup) {
        SystemOnboardingDialog(
            initialName = playerName,
            accessibilityEnabled = accessibilityOk,
            dndEnabled = dndOk,
            palette = palette,
            onSaveName = { newName ->
                playerName = newName.trim().ifEmpty { "Player" }
                FocusBlockPrefs.setPlayerName(context, playerName)
            },
            onOpenAccessibility = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                openSystemSettings(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
            },
            onOpenDnd = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                openSystemSettings(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            },
            onComplete = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                FocusBlockPrefs.setOnboardingDone(context, true)
                showSystemSetup = false
            }
        )
    }

    if (state.showRankWindow) {
        RankWindowDialog(
            totalMinutes = state.totalFocusMinutes,
            palette = palette,
            onDismiss = { state = state.copy(showRankWindow = false) }
        )
    }

    if (state.showAddAppDialog) {
        InstalledAppPickerDialog(
            installedApps = state.installedApps,
            sealedPackages = state.sealedPackages,
            palette = palette,
            onDismiss = { state = state.copy(showAddAppDialog = false) },
            onToggleSeal = { app ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val updated = state.sealedPackages.toMutableSet()
                if (updated.contains(app.packageName)) updated.remove(app.packageName) else updated.add(app.packageName)
                FocusBlockPrefs.saveSealedPackages(context, updated)
                if (state.mode == SystemMode.ARISE_ACTIVE) {
                    FocusBlockPrefs.setActive(context, true, updated, state.strictLockEnabled)
                }
                state = state.copy(sealedPackages = updated)
            }
        )
    }

    if (state.showResetDialog) {
        ResetProgressDialog(
            palette = palette,
            onDismiss = { state = state.copy(showResetDialog = false) },
            onConfirmReset = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                FocusBlockPrefs.resetProgress(context)
                state = state.copy(
                    playerLevel = 1,
                    xpProgress = 0f,
                    completedQuests = 0,
                    streakDays = 0,
                    totalFocusMinutes = 0,
                    showResetDialog = false
                )
            }
        )
    }

    if (showLowBatteryExitDialog) {
        LowBatteryExitDialog(
            batteryPercent = batteryState.percent,
            onDismiss = { showLowBatteryExitDialog = false }
        )
    }

    pendingPenalty?.let { event ->
        PenaltyViolationDialog(
            event = event,
            onAccept = {
                pendingPenalty = null
                state = state.copy(mode = SystemMode.STANDBY)
            }
        )
    }

    if (showDungeonDialog && activeDungeon != null) {
        DungeonQuestDialog(
            quest = activeDungeon!!,
            palette = palette,
            onEnterGate = { suggestedMins ->
                showDungeonDialog = false
                state = state.copy(
                    currentTab = AriseTab.QUEST,
                    clockMode = ClockMode.TIMER,
                    selectedMinutes = suggestedMins,
                    remainingSeconds = suggestedMins * 60
                )
            },
            onDismiss = { showDungeonDialog = false }
        )
    }

    dungeonOutcome?.let { outcome ->
        DungeonOutcomeDialog(
            outcome = outcome,
            palette = palette,
            onDismiss = {
                dungeonOutcome = null
                val updatedTotal = FocusBlockPrefs.getTotalMinutes(context)
                state = state.copy(
                    mode = SystemMode.STANDBY,
                    totalFocusMinutes = updatedTotal,
                    playerLevel = FocusBlockPrefs.getLevel(context),
                    streakDays = FocusBlockPrefs.getStreak(context),
                    xpProgress = ((updatedTotal % 60) / 60f).coerceIn(0f, 1f)
                )
            }
        )
    }

    if (showTrainingDialog) {
        CustomTrainingDungeonsDialog(
            dungeons = customDungeons,
            palette = palette,
            onAdd = { name, sym, rank, mins ->
                customDungeons = CustomDungeonManager.addDungeon(context, name, sym, rank, mins)
            },
            onDelete = { id ->
                customDungeons = CustomDungeonManager.deleteDungeon(context, id)
            },
            onStart = { d ->
                showTrainingDialog = false
                activeTrainingId = d.id
                state = state.copy(
                    currentTab = AriseTab.QUEST,
                    clockMode = ClockMode.TIMER,
                    selectedMinutes = d.durationMinutes,
                    remainingSeconds = d.durationMinutes * 60
                )
            },
            onDismiss = { showTrainingDialog = false }
        )
    }

    if (showJobChangeDialog) {
        val (uSym, uRank) = JobChangeManager.getUnlockedRankLabel(context, state.totalFocusMinutes)
        val nextGate = JobChangeManager.getNextGate(context, state.totalFocusMinutes)
        JobChangeQuestsDialog(
            totalFocusMinutes = state.totalFocusMinutes,
            completedJobQuests = completedJobQuests,
            nextGate = nextGate,
            unlockedSymbol = uSym,
            unlockedRank = uRank,
            allRequirements = JobChangeManager.requirements,
            palette = palette,
            onStartTrial = { trialMins ->
                showJobChangeDialog = false
                JobChangeManager.startTrial(context, trialMins)
                state = state.copy(
                    currentTab = AriseTab.QUEST,
                    clockMode = ClockMode.TIMER,
                    selectedMinutes = trialMins,
                    remainingSeconds = trialMins * 60
                )
            },
            onDismiss = { showJobChangeDialog = false }
        )
    }

    if (showAodOverlay && state.mode == SystemMode.ARISE_ACTIVE) {
        val dispSec = if (state.clockMode == ClockMode.TIMER) state.remainingSeconds else state.elapsedStopwatchSeconds
        val timerStr = "%02d:%02d".format(dispSec / 60, dispSec % 60)
        LightAodOverlay(
            timerText = timerStr,
            modeLabel = if (state.clockMode == ClockMode.TIMER) "FOCUS LOCK" else "STOPWATCH",
            onWake = { showAodOverlay = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (state.mode == SystemMode.ARISE_ACTIVE) Color.Black else SystemColors.VoidBlack)
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (state.mode == SystemMode.ARISE_ACTIVE) Color.Black else SystemColors.VoidBlack)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.core.copy(alpha = 0.25f),
                            palette.deep.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.22f),
                        radius = size.width * 1.0f
                    )
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Persistent Unified Top Status Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .graphicsLayer {
                    alpha = headerProgress.value
                    translationY = (1f - headerProgress.value) * -64f
                    val hs = 0.94f + 0.06f * headerProgress.value
                    scaleX = hs
                    scaleY = hs
                }
                .border(0.9.dp, palette.core.copy(alpha = 0.72f))
                .background(palette.glassTop)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    state = state.copy(showRankWindow = true)
                }
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                val isLevel100Plus = state.playerLevel >= 100
                GlowingText(
                    text = "${playerName.uppercase(Locale.US)} // ${state.rankLabel}",
                    color = if (isLevel100Plus) SovereignGoldFilament else palette.highlight,
                    glowColor = if (isLevel100Plus) SovereignGoldGlow else palette.core,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    blurRadius = 12f
                )
                GlowingText(
                    text = "LEVEL ${state.playerLevel}",
                    color = if (isLevel100Plus) SovereignGoldCore else palette.filament,
                    glowColor = if (isLevel100Plus) SovereignGoldGlow else palette.core,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    blurRadius = 14f
                )
            }
            Column(
                modifier = Modifier.width(120.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = if (state.mode == SystemMode.ARISE_ACTIVE) "DND + LOCKED" else "TAP FOR RANKS",
                    color = SystemColors.TextSecondary,
                    fontSize = 9.sp,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { state.xpProgress },
                    color = palette.highlight,
                    trackColor = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer {
                    val p = heroProgress.value
                    val s = (0.86f + 0.14f * p) * unlockImpulse.value
                    alpha = p.coerceIn(0f, 1f)
                    scaleX = s
                    scaleY = s
                    translationY = (1f - p) * 140f
                }
        ) {
            AnimatedContent(
                targetState = state.currentTab,
                transitionSpec = {
                    val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                    (slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.74f, stiffness = 260f)
                    ) { it / 3 * direction } +
                        scaleIn(
                            initialScale = 0.92f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 240f)
                        ) +
                        fadeIn(tween(220)))
                        .togetherWith(
                            slideOutHorizontally(
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = 320f)
                            ) { -it / 5 * direction } +
                                scaleOut(targetScale = 0.94f) +
                                fadeOut(tween(160))
                        )
                },
                label = "tabTransition"
            ) { tab ->
                when (tab) {
                    AriseTab.QUEST -> QuestTabContent(
                        state = state,
                        palette = palette,
                        animSpeed = animSpeed,
                        onSelectClockMode = { mode ->
                            if (state.mode == SystemMode.STANDBY) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                state = state.copy(clockMode = mode)
                            }
                        },
                        onSelectMinutes = { mins ->
                            if (state.mode == SystemMode.STANDBY) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                state = state.copy(selectedMinutes = mins, remainingSeconds = mins * 60)
                            }
                        },
                        onToggleStrictLock = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            state = state.copy(strictLockEnabled = !state.strictLockEnabled)
                        },
                        onActionClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            when (state.mode) {
                                SystemMode.STANDBY -> {
                                    if (!accessibilityOk || !dndOk) {
                                        showSystemSetup = true
                                    } else {
                                        FocusBlockPrefs.setActive(
                                            context,
                                            true,
                                            state.sealedPackages,
                                            state.strictLockEnabled
                                        )
                                        setDndQuietMode(context, true)
                                        if (state.strictLockEnabled) toggleScreenPin(context, true)
                                        SessionSafetyManager.markSessionStarted(context, state.clockMode.name)
                                        state = state.copy(mode = SystemMode.ARISE_ACTIVE)
                                    }
                                }
                                SystemMode.ARISE_ACTIVE -> {
                                    SessionSafetyManager.markSessionEndedCleanly(context)
FocusBlockPrefs.setActive(
                                        context,
                                        false,
                                        state.sealedPackages,
                                        state.strictLockEnabled
                                    )
                                    setDndQuietMode(context, false)
                                    toggleScreenPin(context, false)
                                    if (state.clockMode == ClockMode.STOPWATCH && state.elapsedStopwatchSeconds >= 60) {
                                        recordSessionMinutes(state.elapsedStopwatchSeconds / 60)
                                    }
                                    state = state.copy(
                                        mode = SystemMode.STANDBY,
                                        remainingSeconds = state.selectedMinutes * 60,
                                        elapsedStopwatchSeconds = 0
                                    )
                                }
                                SystemMode.PENALTY -> {
                                    state = state.copy(
                                        mode = SystemMode.ARISE_ACTIVE,
                                        interceptedAppName = null
                                    )
                                }
                            }
                        },
                        onUnsealApp = { app ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val updated = state.sealedPackages.toMutableSet().apply { remove(app.packageName) }
                            FocusBlockPrefs.saveSealedPackages(context, updated)
                            if (state.mode == SystemMode.ARISE_ACTIVE) {
                                FocusBlockPrefs.setActive(context, true, updated, state.strictLockEnabled)
                            }
                            state = state.copy(sealedPackages = updated)
                        },
                        onOpenAddDialog = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            state = state.copy(
                                installedApps = FocusBlockPrefs.loadInstalledApps(context),
                                showAddAppDialog = true
                            )
                        }
                    ,
                        activeDungeon = activeDungeon,
                        onOpenDungeon = { showDungeonDialog = true },
                        onScanDungeon = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeDungeon = DungeonQuestManager.spawnRandomQuest(context, state.totalFocusMinutes)
                            showDungeonDialog = true
                        }
                    ,
                        trainingCount = customDungeons.size,
                        jobChangeCount = completedJobQuests,
                        onOpenTraining = { showTrainingDialog = true },
                        onOpenJobChange = { showJobChangeDialog = true }
                    )

                    AriseTab.GROWTH -> GrowthTabContent(
                        state = state,
                        palette = palette,
                        animSpeed = animSpeed,
                        onOpenRankWindow = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            state = state.copy(showRankWindow = true)
                        },
                        onOpenResetDialog = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            state = state.copy(showResetDialog = true)
                        }
                    )

                    AriseTab.CREDITS -> CreditsTabContent(
                        palette = palette,
                        animSpeed = animSpeed,
                        onSpeedChange = { spd ->
                            animSpeed = spd
                            FocusBlockPrefs.setAnimSpeed(context, spd)
                        },
                        onOpenSetup = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            accessibilityOk = FocusBlockPrefs.isAccessibilityEnabled(context)
                            dndOk = FocusBlockPrefs.isDndGranted(context)
                            showSystemSetup = true
                        }
                    )
                }
            }
        }

        Box(
            modifier = Modifier.graphicsLayer {
                val p = navProgress.value
                alpha = p.coerceIn(0f, 1f)
                translationY = (1f - p) * 90f
                val ns = 0.94f + 0.06f * p
                scaleX = ns
                scaleY = ns
            }
        ) {
        AriseBottomNavBar(
            selectedTab = state.currentTab,
            palette = palette,
            onSelectTab = { newTab ->
                if (state.currentTab != newTab) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    state = state.copy(currentTab = newTab)
                }
            }
        )
        }
    }

    // Pure-black single-button Monarch Focus Chamber when ARISE_ACTIVE
    AnimatedVisibility(
        visible = state.mode == SystemMode.ARISE_ACTIVE,
        enter = fadeIn(tween(260)) + scaleIn(
            initialScale = 0.90f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f)
        ),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.92f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            SystemGlassPanel(
                palette = paletteForMode(SystemMode.ARISE_ACTIVE),
                animationSpeed = animSpeed,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GlowingText(
                        text = if (state.playerLevel >= 100) "MONARCH // LV.${state.playerLevel}" else "SHADOW LOCK",
                        color = if (state.playerLevel >= 100) SovereignGoldFilament else paletteForMode(SystemMode.ARISE_ACTIVE).filament,
                        glowColor = if (state.playerLevel >= 100) SovereignGoldGlow else paletteForMode(SystemMode.ARISE_ACTIVE).core,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.6.sp,
                        blurRadius = 18f,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    GlowingClockRing(
                        clockMode = state.clockMode,
                        remainingSeconds = state.remainingSeconds,
                        totalSeconds = state.selectedMinutes * 60,
                        elapsedStopwatchSeconds = state.elapsedStopwatchSeconds,
                        isActive = true,
                        palette = paletteForMode(SystemMode.ARISE_ACTIVE)
                    )
                    if (batteryState.isWarningLow) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LowBatteryInlineBadge(batteryPercent = batteryState.percent)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    AriseSpringButton(
                        label = "RELEASE LOCK",
                        palette = paletteForMode(SystemMode.ARISE_ACTIVE),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            SessionSafetyManager.markSessionEndedCleanly(context)
FocusBlockPrefs.setActive(
                                context,
                                false,
                                state.sealedPackages,
                                state.strictLockEnabled
                            )
                            setDndQuietMode(context, false)
                            toggleScreenPin(context, false)
                            if (state.clockMode == ClockMode.STOPWATCH && state.elapsedStopwatchSeconds >= 60) {
                                recordSessionMinutes(state.elapsedStopwatchSeconds / 60)
                            }
                            state = state.copy(
                                mode = SystemMode.STANDBY,
                                remainingSeconds = state.selectedMinutes * 60,
                                elapsedStopwatchSeconds = 0
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .border(1.dp, paletteForMode(SystemMode.ARISE_ACTIVE).core.copy(alpha = 0.55f))
                            .background(Color(0x6608030F))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showAodOverlay = true
                            }
                            .padding(horizontal = 18.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "LIGHT AOD MODE",
                            color = paletteForMode(SystemMode.ARISE_ACTIVE).highlight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun SystemOnboardingDialog(
    initialName: String,
    accessibilityEnabled: Boolean,
    dndEnabled: Boolean,
    palette: SystemPalette,
    onSaveName: (String) -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenDnd: () -> Unit,
    onComplete: () -> Unit
) {
    // 0 = Player Awakening Intro, 1 = Penalty warning on Decline, 2 = Permissions Check
    var step by remember { mutableIntStateOf(0) }
    var nameDraft by remember { mutableStateOf(initialName) }
    val activePalette = if (step == 1) paletteForMode(SystemMode.PENALTY) else palette

    Dialog(onDismissRequest = {}) {
        SystemGlassPanel(palette = activePalette, enableSpringTilt = false) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(spring(stiffness = Spring.StiffnessMedium)) + scaleIn(initialScale = 0.94f))
                        .togetherWith(fadeOut() + scaleOut(targetScale = 0.96f))
                },
                label = "onboardingStep"
            ) { currentStep ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    when (currentStep) {
                        0 -> {
                            SystemHeaderRow(title = "NOTIFICATION", palette = activePalette)
                            Text(
                                text = buildAnnotatedString {
                                    append("You have acquired the qualifications to be a ")
                                    withStyle(
                                        SpanStyle(
                                            color = activePalette.filament,
                                            fontWeight = FontWeight.Bold,
                                            fontStyle = FontStyle.Italic
                                        )
                                    ) {
                                        append("Player")
                                    }
                                    append(". Will you accept?")
                                },
                                color = SystemColors.TextSecondary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedTextField(
                                value = nameDraft,
                                onValueChange = { nameDraft = it },
                                label = { Text("Enter Player Name", fontSize = 12.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = activePalette.highlight,
                                    unfocusedBorderColor = activePalette.core.copy(alpha = 0.45f),
                                    focusedTextColor = SystemColors.TextPrimary,
                                    unfocusedTextColor = SystemColors.TextPrimary,
                                    focusedLabelColor = activePalette.highlight,
                                    unfocusedLabelColor = SystemColors.TextSecondary,
                                    cursorColor = activePalette.highlight
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(0.9.dp, activePalette.core.copy(alpha = 0.5f))
                                        .clickable { step = 1 }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "DECLINE",
                                        color = SystemColors.TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.6.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.1.dp, activePalette.highlight)
                                        .background(activePalette.core.copy(alpha = 0.25f))
                                        .clickable {
                                            onSaveName(nameDraft)
                                            step = 2
                                        }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GlowingText(
                                        text = "ACCEPT",
                                        color = activePalette.filament,
                                        glowColor = activePalette.core,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp,
                                        blurRadius = 12f
                                    )
                                }
                            }
                        }

                        1 -> {
                            SystemHeaderRow(title = "WARNING", palette = activePalette)
                            Text(
                                text = buildAnnotatedString {
                                    append("Failure to comply with the System may result in a ")
                                    withStyle(
                                        SpanStyle(
                                            color = SystemColors.PenaltyRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {
                                        append("penalty")
                                    }
                                    append(". Return and accept your awakening.")
                                },
                                color = SystemColors.TextSecondary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            AriseSpringButton(
                                label = "I ACCEPT",
                                palette = activePalette,
                                onClick = {
                                    onSaveName(nameDraft)
                                    step = 2
                                }
                            )
                        }

                        2 -> {
                            SystemHeaderRow(title = "SYSTEM CHECK", palette = activePalette)
                            Text(
                                text = "Grant permissions below so the System can seal apps and block pop-ups during quests.",
                                color = SystemColors.TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            PermissionCheckRow(
                                title = "Accessibility Shield",
                                subtitle = "Seals apps & blocks switching",
                                granted = accessibilityEnabled,
                                palette = activePalette,
                                onClick = onOpenAccessibility
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            PermissionCheckRow(
                                title = "Do Not Disturb Field",
                                subtitle = "Silences pop-up notifications",
                                granted = dndEnabled,
                                palette = activePalette,
                                onClick = onOpenDnd
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            PermissionCheckRow(
                                title = "Strict Pin Lock",
                                subtitle = "Activated automatically on ARISE",
                                granted = true,
                                palette = activePalette,
                                onClick = {}
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            AriseSpringButton(
                                label = if (accessibilityEnabled && dndEnabled) "ENTER SYSTEM" else "CONTINUE",
                                palette = activePalette,
                                onClick = onComplete
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionCheckRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    palette: SystemPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                0.9.dp,
                if (granted) palette.highlight.copy(alpha = 0.85f) else palette.core.copy(alpha = 0.4f)
            )
            .background(if (granted) palette.core.copy(alpha = 0.18f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            GlowingText(
                text = title,
                color = palette.filament,
                glowColor = if (granted) palette.core else Color.Transparent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                blurRadius = 8f
            )
            Text(text = subtitle, color = SystemColors.TextSecondary, fontSize = 10.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .border(0.8.dp, if (granted) palette.highlight else SystemColors.PenaltyRed.copy(alpha = 0.7f))
                .background(if (granted) palette.core.copy(alpha = 0.2f) else SystemColors.PenaltyRed.copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(if (granted) palette.highlight else SystemColors.PenaltyRed, CircleShape)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = if (granted) "ACTIVE" else "ENABLE",
                color = if (granted) palette.filament else Color(0xFFFFD6DC),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun GlowingClockRing(
    clockMode: ClockMode,
    remainingSeconds: Int,
    totalSeconds: Int,
    elapsedStopwatchSeconds: Int,
    isActive: Boolean,
    palette: SystemPalette
) {
    val infinite = rememberInfiniteTransition(label = "manaCoreDial")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 6500 else 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )
    val counterOrbit by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 11000 else 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "counterOrbit"
    )
    val shimmerSweep by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerSweep"
    )
    val breathPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathPulse"
    )

    val sweepFraction = if (clockMode == ClockMode.TIMER) {
        if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 1f
    } else {
        ((elapsedStopwatchSeconds % 60) / 60f).coerceAtLeast(0.08f)
    }
    val animatedSweep by animateFloatAsState(
        targetValue = sweepFraction * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ringSweep"
    )

    val displaySeconds = if (clockMode == ClockMode.TIMER) remainingSeconds else elapsedStopwatchSeconds
    val hours = displaySeconds / 3600
    val mins = (displaySeconds % 3600) / 60
    val secs = displaySeconds % 60
    val formatted = remember(hours, mins, secs) {
        if (hours > 0) String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
        else String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    val glowPaint = remember {
        AndroidPaint().apply {
            isAntiAlias = true
            style = AndroidPaint.Style.STROKE
            strokeWidth = 11f
            strokeCap = AndroidPaint.Cap.ROUND
            maskFilter = BlurMaskFilter(20f, BlurMaskFilter.Blur.NORMAL)
        }
    }

    Box(
        modifier = Modifier.size(204.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.5f)
            val outerR = size.minDimension * 0.48f
            val mainPad = 20.dp.toPx()
            val arcSize = Size(size.width - mainPad * 2, size.height - mainPad * 2)
            val topLeft = Offset(mainPad, mainPad)
            val mainR = arcSize.width * 0.5f

            // 1. Breathing mana-core ambient glow behind digits
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.core.copy(alpha = (if (isActive) 0.30f else 0.16f) * breathPulse),
                        palette.deep.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = outerR
                ),
                center = center,
                radius = outerR
            )

            // 2. Counter-rotating outer precision tick dial (36 ticks)
            val tickCount = 36
            for (i in 0 until tickCount) {
                val deg = counterOrbit + i * (360f / tickCount)
                val rad = deg * (PI.toFloat() / 180f)
                val isMajor = i % 3 == 0
                val innerLen = if (isMajor) outerR - 6.dp.toPx() else outerR - 3.dp.toPx()
                val startPt = Offset(center.x + cos(rad) * innerLen, center.y + sin(rad) * innerLen)
                val endPt = Offset(center.x + cos(rad) * outerR, center.y + sin(rad) * outerR)
                drawLine(
                    color = if (isMajor) palette.highlight.copy(alpha = 0.65f * breathPulse)
                    else palette.core.copy(alpha = 0.28f),
                    start = startPt,
                    end = endPt,
                    strokeWidth = if (isMajor) 1.5.dp.toPx() else 0.9.dp.toPx()
                )
            }

            // 3. Three rotating orbital HUD bracket arcs outside main ring
            val bracketPad = 10.dp.toPx()
            val bracketSize = Size(size.width - bracketPad * 2, size.height - bracketPad * 2)
            for (k in 0..2) {
                drawArc(
                    color = palette.highlight.copy(alpha = 0.42f * breathPulse),
                    startAngle = orbitAngle + k * 120f,
                    sweepAngle = 48f,
                    useCenter = false,
                    topLeft = Offset(bracketPad, bracketPad),
                    size = bracketSize,
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 4. Main dial background track
            drawArc(
                color = palette.core.copy(alpha = 0.16f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 4.5.dp.toPx())
            )

            // 5. Continuous subtle shimmering inner energy wave
            if (isActive) {
                val innerPad = 30.dp.toPx()
                val innerSize = Size(size.width - innerPad * 2, size.height - innerPad * 2)
                drawArc(
                    color = palette.highlight.copy(alpha = 0.45f),
                    startAngle = shimmerSweep,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = Offset(innerPad, innerPad),
                    size = innerSize,
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            val startAngle = if (clockMode == ClockMode.STOPWATCH && isActive) {
                orbitAngle - 90f
            } else {
                -90f
            }

            // 6. Optical neon Gaussian glow under the main progress arc
            drawIntoCanvas { canvas ->
                glowPaint.color = palette.core.copy(alpha = 0.9f * breathPulse).toArgb()
                canvas.nativeCanvas.drawArc(
                    topLeft.x,
                    topLeft.y,
                    topLeft.x + arcSize.width,
                    topLeft.y + arcSize.height,
                    startAngle,
                    animatedSweep,
                    false,
                    glowPaint
                )
            }

            // 7. Sharp glowing plasma arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(palette.deep, palette.core, palette.highlight, palette.filament)
                ),
                startAngle = startAngle,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // 8. Luminous leading comet flare spark riding the arc tip
            val tipRad = (startAngle + animatedSweep) * (PI.toFloat() / 180f)
            val tipPos = Offset(center.x + cos(tipRad) * mainR, center.y + sin(tipRad) * mainR)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.filament, palette.highlight.copy(alpha = 0.7f), Color.Transparent),
                    center = tipPos,
                    radius = 12.dp.toPx() * breathPulse
                ),
                center = tipPos,
                radius = 12.dp.toPx() * breathPulse
            )
            drawCircle(color = palette.filament, radius = 3.dp.toPx(), center = tipPos)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = clockMode.label,
                color = palette.highlight,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            GlowingText(
                text = formatted,
                color = palette.filament,
                glowColor = palette.core,
                fontSize = if (hours > 0) 28.sp else 36.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp,
                blurRadius = 22f * breathPulse
            )
        }
    }
}

@Composable
private fun AppIconBadge(
    packageName: String,
    label: String,
    palette: SystemPalette,
    sizeDp: Int = 38
) {
    val context = LocalContext.current
    val iconBitmap: ImageBitmap? = remember(packageName) {
        try {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            drawable.toBitmap(width = 96, height = 96).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .border(0.9.dp, palette.highlight.copy(alpha = 0.72f))
            .background(Color(0xCC040D1C))
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            GlowingText(
                text = label.take(1).uppercase(Locale.US),
                color = palette.filament,
                glowColor = palette.core,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                blurRadius = 8f,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun InstalledAppPickerDialog(
    installedApps: List<InstalledAppInfo>,
    sealedPackages: Set<String>,
    palette: SystemPalette,
    onDismiss: () -> Unit,
    onToggleSeal: (InstalledAppInfo) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(installedApps, query) {
        if (query.isBlank()) installedApps
        else installedApps.filter {
            it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xEA020712))
        ) {
            SystemGlassPanel(palette = palette, enableSpringTilt = false) {
                SystemHeaderRow(title = "INSTALLED APPS", palette = palette)

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search installed apps", fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.highlight,
                        unfocusedBorderColor = palette.core.copy(alpha = 0.45f),
                        focusedTextColor = SystemColors.TextPrimary,
                        unfocusedTextColor = SystemColors.TextPrimary,
                        focusedLabelColor = palette.highlight,
                        unfocusedLabelColor = SystemColors.TextSecondary,
                        cursorColor = palette.highlight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 330.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.packageName }) { app ->
                        val isSealed = sealedPackages.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    0.85.dp,
                                    if (isSealed) palette.highlight else SystemColors.WireframeBorder.copy(alpha = 0.28f)
                                )
                                .background(
                                    if (isSealed) palette.core.copy(alpha = 0.22f)
                                    else Color(0x99061224)
                                )
                                .clickable { onToggleSeal(app) }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            ) {
                                AppIconBadge(
                                    packageName = app.packageName,
                                    label = app.label,
                                    palette = palette,
                                    sizeDp = 36
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.label,
                                        color = palette.filament,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = app.packageName,
                                        color = SystemColors.TextSecondary,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .border(
                                        0.8.dp,
                                        if (isSealed) palette.highlight else palette.core.copy(alpha = 0.45f)
                                    )
                                    .background(if (isSealed) palette.core.copy(alpha = 0.28f) else Color.Transparent)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                GlowingText(
                                    text = if (isSealed) "SEALED" else "+ SEAL",
                                    color = if (isSealed) palette.filament else palette.highlight,
                                    glowColor = if (isSealed) palette.core else Color.Transparent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    blurRadius = 8f,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                AriseSpringButton(label = "DONE", palette = palette, onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun ResetProgressDialog(
    palette: SystemPalette,
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        SystemGlassPanel(palette = paletteForMode(SystemMode.PENALTY), enableSpringTilt = false) {
            SystemHeaderRow(title = "WARNING", palette = paletteForMode(SystemMode.PENALTY))
            Text(
                text = "Reset all Player progress, Level, Streak, Quests, and total sealed time back to zero?",
                color = SystemColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(0.9.dp, palette.core.copy(alpha = 0.55f))
                        .clickable { onDismiss() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("CANCEL", color = SystemColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.1.dp, SystemColors.PenaltyRed)
                        .background(SystemColors.PenaltyRed.copy(alpha = 0.25f))
                        .clickable { onConfirmReset() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlowingText(
                        text = "RESET",
                        color = Color.White,
                        glowColor = SystemColors.PenaltyRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        blurRadius = 12f
                    )
                }
            }
        }
    }
}

@Composable
private fun RankWindowDialog(
    totalMinutes: Int,
    palette: SystemPalette,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xEA020712))
        ) {
            SystemGlassPanel(palette = palette, enableSpringTilt = false) {
                SystemHeaderRow(title = "RANK SYSTEM", palette = palette)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rankTiers.forEach { tier ->
                        val unlocked = totalMinutes >= tier.minMinutes
                        val isMonarch = tier.code == "MONARCH"
                        val accentText = if (unlocked && isMonarch) SovereignGoldCore else if (unlocked) palette.filament else SystemColors.TextSecondary
                        val accentGlow = if (unlocked && isMonarch) SovereignGoldGlow else if (unlocked) palette.core else Color.Transparent

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    0.85.dp,
                                    if (unlocked && isMonarch) SovereignGoldCore.copy(alpha = 0.85f)
                                    else if (unlocked) palette.core.copy(alpha = 0.85f)
                                    else SystemColors.WireframeBorder.copy(alpha = 0.25f)
                                )
                                .background(
                                    if (unlocked && isMonarch) SovereignGoldGlow.copy(alpha = 0.14f)
                                    else if (unlocked) palette.core.copy(alpha = 0.18f)
                                    else Color(0x88061224)
                                )
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Greek Rank Sigil Emblem
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(
                                        1.dp,
                                        if (unlocked && isMonarch) SovereignGoldCore
                                        else if (unlocked) palette.highlight
                                        else SystemColors.WireframeBorder.copy(alpha = 0.28f)
                                    )
                                    .background(
                                        if (unlocked && isMonarch) SovereignGoldGlow.copy(alpha = 0.2f)
                                        else if (unlocked) palette.core.copy(alpha = 0.22f)
                                        else Color.Transparent
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                GlowingText(
                                    text = tier.symbol,
                                    color = accentText,
                                    glowColor = accentGlow,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    blurRadius = 12f,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlowingText(
                                        text = tier.code,
                                        color = accentText,
                                        glowColor = accentGlow,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        blurRadius = 10f,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (unlocked) "UNLOCKED" else "${tier.minMinutes / 60}H",
                                        color = if (unlocked && isMonarch) SovereignGoldFilament
                                        else if (unlocked) palette.highlight
                                        else SystemColors.TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${tier.title} • ${tier.perk}",
                                    color = SystemColors.TextSecondary,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                AriseSpringButton(label = "CLOSE", palette = palette, onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun QuestTabContent(
    state: FocusUiState,
    palette: SystemPalette,
    animSpeed: Float,
    onSelectClockMode: (ClockMode) -> Unit,
    onSelectMinutes: (Int) -> Unit,
    onToggleStrictLock: () -> Unit,
    onActionClick: () -> Unit,
    onUnsealApp: (InstalledAppInfo) -> Unit,
    onOpenAddDialog: () -> Unit
,
    activeDungeon: DungeonQuest? = null,
    onOpenDungeon: () -> Unit = {},
    onScanDungeon: () -> Unit = {}
,
    trainingCount: Int = 0,
    jobChangeCount: Int = 0,
    onOpenTraining: () -> Unit = {},
    onOpenJobChange: () -> Unit = {}
) {
    val sealedApps = state.sealedInstalledApps

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "quest_panel") {
            SystemGlassPanel(palette = palette, animationSpeed = animSpeed) {
                AnimatedContent(
                    targetState = state.mode,
                    transitionSpec = {
                        (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                            scaleIn(
                                initialScale = 0.94f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            ))
                            .togetherWith(fadeOut() + scaleOut(targetScale = 0.96f))
                    },
                    label = "questContent"
                ) { mode ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SystemHeaderRow(
                            title = when (mode) {
                                SystemMode.STANDBY -> "QUEST INFO"
                                SystemMode.ARISE_ACTIVE -> "SHADOW LOCK"
                                SystemMode.PENALTY -> "NOTIFICATION"
                            },
                            palette = palette
                        )

                        if (mode == SystemMode.PENALTY) {
                            Text(
                                text = buildAnnotatedString {
                                    append("Access to ")
                                    withStyle(
                                        SpanStyle(
                                            color = palette.filament,
                                            fontWeight = FontWeight.Bold,
                                            fontStyle = FontStyle.Italic
                                        )
                                    ) {
                                        append(state.interceptedAppName ?: "this app")
                                    }
                                    append(" is sealed. App switching is disabled. Failure to comply may result in a ")
                                    withStyle(
                                        SpanStyle(
                                            color = SystemColors.PenaltyRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {
                                        append("penalty")
                                    }
                                    append(".")
                                },
                                color = SystemColors.TextSecondary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.8.dp, palette.core.copy(alpha = 0.55f)),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ClockMode.entries.forEach { cm ->
                                    val selected = state.clockMode == cm
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(if (selected) palette.core.copy(alpha = 0.28f) else Color.Transparent)
                                            .clickable { onSelectClockMode(cm) }
                                            .padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        GlowingText(
                                            text = cm.label,
                                            color = if (selected) palette.filament else SystemColors.TextSecondary,
                                            glowColor = if (selected) palette.core else Color.Transparent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.8.sp,
                                            blurRadius = 10f
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            GlowingClockRing(
                                clockMode = state.clockMode,
                                remainingSeconds = state.remainingSeconds,
                                totalSeconds = state.selectedMinutes * 60,
                                elapsedStopwatchSeconds = state.elapsedStopwatchSeconds,
                                isActive = mode == SystemMode.ARISE_ACTIVE,
                                palette = palette
                            )

                            if (state.clockMode == ClockMode.TIMER && mode == SystemMode.STANDBY) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    listOf(15, 25, 45, 60).forEach { mins ->
                                        val isPicked = state.selectedMinutes == mins
                                        Box(
                                            modifier = Modifier
                                                .border(
                                                    0.8.dp,
                                                    if (isPicked) palette.highlight else palette.core.copy(alpha = 0.35f)
                                                )
                                                .background(if (isPicked) palette.core.copy(alpha = 0.26f) else Color.Transparent)
                                                .clickable { onSelectMinutes(mins) }
                                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = "${mins}m",
                                                color = if (isPicked) palette.filament else SystemColors.TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.7.dp, palette.core.copy(alpha = 0.4f))
                                    .clickable { onToggleStrictLock() }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "STRICT LOCK + DND",
                                    color = SystemColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.4.sp
                                )
                                GlowingText(
                                    text = if (state.strictLockEnabled) "ON" else "OFF",
                                    color = if (state.strictLockEnabled) palette.highlight else SystemColors.TextSecondary,
                                    glowColor = if (state.strictLockEnabled) palette.core else Color.Transparent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    blurRadius = 8f
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        AriseSpringButton(
                            label = when (mode) {
                                SystemMode.STANDBY -> "ARISE"
                                SystemMode.ARISE_ACTIVE -> "RELEASE LOCK"
                                SystemMode.PENALTY -> "RETURN TO QUEST"
                            },
                            palette = palette,
                            onClick = onActionClick
                        )
                    }
                }
            }
        }

        item(key = "apps_header") {
            DungeonQuestBanner(
                quest = activeDungeon,
                palette = palette,
                onOpenModal = onOpenDungeon,
                onScanGate = onScanDungeon
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, palette.core.copy(alpha = 0.55f))
                        .background(palette.deep.copy(alpha = 0.18f))
                        .clickable { onOpenTraining() }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "TRAINING ($trainingCount)",
                        color = palette.highlight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Color(0xFFFFD84D).copy(alpha = 0.65f))
                        .background(Color(0x22FFA800))
                        .clickable { onOpenJobChange() }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "JOB CHANGE ($jobChangeCount)",
                        color = Color(0xFFFFD84D),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlowingText(
                    text = "SEALED APPS (${sealedApps.size})",
                    color = palette.highlight,
                    glowColor = palette.core,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp,
                    blurRadius = 10f
                )
                Box(
                    modifier = Modifier
                        .border(0.9.dp, palette.highlight.copy(alpha = 0.85f))
                        .background(palette.core.copy(alpha = 0.18f))
                        .clickable { onOpenAddDialog() }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    GlowingText(
                        text = "+ ADD APP",
                        color = palette.filament,
                        glowColor = palette.core,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp,
                        blurRadius = 10f
                    )
                }
            }
        }

        if (sealedApps.isEmpty()) {
            item(key = "empty_sealed") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .border(0.8.dp, palette.core.copy(alpha = 0.35f))
                        .background(palette.glassMid)
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No apps sealed yet. Tap + ADD APP to pick from apps installed on your device.",
                        color = SystemColors.TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(sealedApps, key = { it.packageName }) { app ->
                Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                    SealedInstalledAppCard(
                        app = app,
                        palette = palette,
                        onUnseal = { onUnsealApp(app) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SealedInstalledAppCard(
    app: InstalledAppInfo,
    palette: SystemPalette,
    onUnseal: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "appRowScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                val tick = 9.dp.toPx()
                val stroke = 2.dp.toPx()
                drawLine(palette.highlight, Offset(0f, 0f), Offset(tick, 0f), stroke)
                drawLine(palette.highlight, Offset(0f, 0f), Offset(0f, tick), stroke)
                drawLine(palette.highlight, Offset(size.width, size.height), Offset(size.width - tick, size.height), stroke)
                drawLine(palette.highlight, Offset(size.width, size.height), Offset(size.width, size.height - tick), stroke)
            }
            .border(0.9.dp, palette.core.copy(alpha = 0.85f))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(palette.deep.copy(alpha = 0.32f), palette.glassTop, palette.glassMid)
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onUnseal
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            AppIconBadge(
                packageName = app.packageName,
                label = app.label,
                palette = palette,
                sizeDp = 38
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                GlowingText(
                    text = app.label,
                    color = palette.filament,
                    glowColor = palette.core.copy(alpha = 0.6f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    blurRadius = 8f
                )
                Text(
                    text = app.packageName,
                    color = SystemColors.TextSecondary,
                    fontSize = 9.sp
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .border(0.8.dp, palette.highlight.copy(alpha = 0.85f))
                .background(palette.core.copy(alpha = 0.26f))
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(palette.highlight, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            GlowingText(
                text = "SEALED ×",
                color = palette.filament,
                glowColor = palette.core,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                blurRadius = 8f
            )
        }
    }
}

@Composable
private fun GrowthTabContent(
    state: FocusUiState,
    palette: SystemPalette,
    animSpeed: Float,
    onOpenRankWindow: () -> Unit,
    onOpenResetDialog: () -> Unit
) {
    val stats = remember(state.totalFocusMinutes, state.completedQuests, state.streakDays) {
        realPlayerStats(state.totalFocusMinutes, state.completedQuests, state.streakDays)
    }
    val chartContext = LocalContext.current
    val chartPoints = remember(state.totalFocusMinutes) {
        FocusBlockPrefs.getLast7DaysHistory(chartContext).map { (day, mins) -> GrowthPoint(day, mins) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "growth_panel") {
            SystemGlassPanel(palette = palette, animationSpeed = animSpeed) {
                SystemHeaderRow(title = "GROWTH", palette = palette)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.highlight.copy(alpha = 0.85f))
                        .background(palette.core.copy(alpha = 0.16f))
                        .clickable { onOpenRankWindow() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        GlowingText(
                            text = "${state.currentRank.symbol}  ${state.currentRank.code} • ${state.currentRank.title}",
                            color = palette.filament,
                            glowColor = palette.core,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            blurRadius = 12f
                        )
                        Text(
                            text = "Tap to open Rank System Window",
                            color = SystemColors.TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                    GlowingText(
                        text = "VIEW ▶",
                        color = palette.highlight,
                        glowColor = palette.core,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        blurRadius = 10f
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                val tileContext = LocalContext.current
                var activeStatDetail by remember { mutableStateOf<StatDetailType?>(null) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InteractiveStatTile(
                        value = "${state.streakDays}D",
                        label = "STREAK",
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = { activeStatDetail = StatDetailType.STREAK }
                    )
                    InteractiveStatTile(
                        value = "${state.completedQuests}",
                        label = "QUESTS",
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = { activeStatDetail = StatDetailType.QUESTS }
                    )
                    InteractiveStatTile(
                        value = "${state.totalFocusMinutes}m",
                        label = "SEALED",
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = { activeStatDetail = StatDetailType.SEALED }
                    )
                }

                when (activeStatDetail) {
                    StatDetailType.STREAK -> StreakDetailDialog(
                        streakDays = state.streakDays,
                        palette = palette,
                        onDismiss = { activeStatDetail = null }
                    )
                    StatDetailType.QUESTS -> QuestsDetailDialog(
                        completedQuests = state.completedQuests,
                        totalFocusMinutes = state.totalFocusMinutes,
                        violationCount = SessionSafetyManager.getPenaltyCount(tileContext),
                        palette = palette,
                        onDismiss = { activeStatDetail = null }
                    )
                    StatDetailType.SEALED -> SealedDetailDialog(
                        totalFocusMinutes = state.totalFocusMinutes,
                        playerLevel = state.playerLevel,
                        sealedAppsCount = state.sealedPackages.size,
                        palette = palette,
                        onDismiss = { activeStatDetail = null }
                    )
                    null -> Unit
                }

                Spacer(modifier = Modifier.height(16.dp))

                stats.forEach { stat ->
                    StatProgressRow(stat = stat, palette = palette)
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))

                SystemActionButton(
                    label = "RESET PROGRESS",
                    palette = palette,
                    onClick = onOpenResetDialog,
                    modifier = Modifier.fillMaxWidth(),
                    height = 44.dp,
                    accentOverride = SystemColors.PenaltyRed
                )
            }
        }

        item(key = "growth_chart") {
            InteractiveGrowthChartCard(
                totalMinutes = state.totalFocusMinutes,
                palette = palette
            )
        }

        item(key = "titles_panel") {
            SystemGlassPanel(palette = palette, animationSpeed = animSpeed) {
                GlowingText(
                    text = "ACHIEVEMENT TITLES",
                    color = palette.filament,
                    glowColor = palette.core,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    blurRadius = 14f
                )
                Spacer(modifier = Modifier.height(12.dp))
                achievementTitles.forEach { title ->
                    AchievementTitleRow(
                        title = title,
                        currentMinutes = state.totalFocusMinutes,
                        palette = palette
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun InteractiveGrowthChartCard(
    totalMinutes: Int,
    palette: SystemPalette
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val fields = remember { listOf("FOCUS", "QUESTS", "STREAK") }
    val periods = remember { listOf("7D", "1M", "1Y", "ALL") }

    var selectedField by remember { mutableStateOf("FOCUS") }
    var selectedPeriod by remember { mutableStateOf("7D") }

    val points = remember(selectedField, selectedPeriod, totalMinutes) {
        FocusBlockPrefs.getHistoryForRange(context, selectedField, selectedPeriod)
            .map { (lbl, value) -> GrowthPoint(lbl, value) }
    }

    // Re-trigger line drawing animation on every field/period switch
    val drawProgress = remember { Animatable(0f) }
    LaunchedEffect(selectedField, selectedPeriod, totalMinutes) {
        drawProgress.snapTo(0f)
        drawProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
        )
    }

    val summaryTotal = remember(points, selectedField) {
        val v = if (selectedPeriod == "ALL") (points.lastOrNull()?.minutes ?: 0f) else points.sumOf { it.minutes.toDouble() }.toFloat()
        when (selectedField) {
            "FOCUS" -> "${v.toInt()}m"
            "QUESTS" -> "${v.toInt()}Q"
            else -> "${v.toInt()}D"
        }
    }

    SystemGlassPanel(palette = palette) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlowingText(
                text = "GROWTH CURVE",
                color = palette.filament,
                glowColor = palette.core,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                blurRadius = 14f,
                maxLines = 1
            )
            GlowingText(
                text = summaryTotal,
                color = palette.highlight,
                glowColor = palette.core,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                blurRadius = 10f,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Field toggle buttons: FOCUS | QUESTS | STREAK
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            fields.forEach { field ->
                val isSelected = selectedField == field
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            0.8.dp,
                            if (isSelected) palette.highlight else palette.core.copy(alpha = 0.35f)
                        )
                        .background(if (isSelected) palette.core.copy(alpha = 0.28f) else Color.Transparent)
                        .clickable {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedField = field
                            }
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlowingText(
                        text = field,
                        color = if (isSelected) palette.filament else SystemColors.TextSecondary,
                        glowColor = if (isSelected) palette.core else Color.Transparent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        blurRadius = 8f,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Time period toggle buttons: 7D | 1M | 1Y | ALL
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            periods.forEach { period ->
                val isSelected = selectedPeriod == period
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            0.8.dp,
                            if (isSelected) palette.highlight else palette.core.copy(alpha = 0.3f)
                        )
                        .background(if (isSelected) palette.core.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedPeriod = period
                            }
                        }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = period,
                        color = if (isSelected) palette.filament else SystemColors.TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                        letterSpacing = 1.sp,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val yUnit = when (selectedField) {
            "FOCUS" -> "m"
            "QUESTS" -> "Q"
            else -> "D"
        }
        GlowingGrowthChart(
            points = points,
            palette = palette,
            drawProgress = drawProgress.value,
            unitSuffix = yUnit
        )
    }
}

@Composable
private fun GlowingGrowthChart(
    points: List<GrowthPoint>,
    palette: SystemPalette,
    drawProgress: Float = 1f,
    unitSuffix: String = "m"
) {
    val rawMax = points.maxOfOrNull { it.minutes } ?: 0f
    val defaultMax = if (unitSuffix == "m") 60f else 1f
    val maxVal = if (rawMax <= 0f) defaultMax else rawMax
    val yTicks = remember(maxVal, unitSuffix) {
        val topInt = maxVal.toInt().coerceAtLeast(1)
        val rawTicks = listOf(
            topInt,
            ((topInt * 2) / 3),
            (topInt / 3),
            0
        )
        rawTicks.mapIndexed { idx, v ->
            if (idx in 1..2 && (v == rawTicks[idx - 1] || v == rawTicks.last())) "" else "${v}$unitSuffix"
        }
    }
    val glowPaint = remember {
        AndroidPaint().apply {
            isAntiAlias = true
            style = AndroidPaint.Style.STROKE
            strokeWidth = 7f
            maskFilter = BlurMaskFilter(16f, BlurMaskFilter.Blur.NORMAL)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .width(36.dp)
                    .height(150.dp)
                    .padding(top = 2.dp, bottom = 6.dp, end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                yTicks.forEach { tick ->
                    GlowingText(
                        text = tick,
                        color = Color(0xFFFFE566),
                        glowColor = Color(0xFFFFAE00),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        blurRadius = 10f,
                        maxLines = 1
                    )
                }
            }
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(150.dp)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
            val w = size.width
            val h = size.height
            val stepX = if (points.size > 1) w / (points.size - 1) else w

            for (i in 0..3) {
                val gy = h * (i / 3f)
                drawLine(
                    color = palette.core.copy(alpha = 0.16f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = points.mapIndexed { idx, p ->
                Offset(
                    x = idx * stepX,
                    y = if (p.minutes <= 0f) h - 4.dp.toPx() else h - 4.dp.toPx() - (p.minutes / maxVal) * (h * 0.82f)
                )
            }

            val linePath = Path()
            val fillPath = Path()
            val nativePath = android.graphics.Path()

            coords.forEachIndexed { idx, pt ->
                if (idx == 0) {
                    linePath.moveTo(pt.x, pt.y)
                    fillPath.moveTo(pt.x, h)
                    fillPath.lineTo(pt.x, pt.y)
                    nativePath.moveTo(pt.x, pt.y)
                } else {
                    val prev = coords[idx - 1]
                    val cx = (prev.x + pt.x) * 0.5f
                    linePath.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                    fillPath.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                    nativePath.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
                }
            }
            fillPath.lineTo(coords.last().x, h)
            fillPath.close()

            // Animated left-to-right neon line drawing sweep
            clipRect(right = (w * drawProgress).coerceIn(0f, w)) {
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.core.copy(alpha = 0.36f), Color.Transparent)
                    )
                )

                drawIntoCanvas { canvas ->
                    glowPaint.color = palette.core.toArgb()
                    canvas.nativeCanvas.drawPath(nativePath, glowPaint)
                }

                drawPath(
                    path = linePath,
                    color = palette.filament,
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                )

                coords.forEach { pt ->
                    drawCircle(color = palette.core.copy(alpha = 0.5f), radius = 8.dp.toPx(), center = pt)
                    drawCircle(color = palette.highlight, radius = 4.dp.toPx(), center = pt)
                    drawCircle(color = palette.filament, radius = 1.8.dp.toPx(), center = pt)
                }
            }
        }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 42.dp, end = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { p ->
                GlowingText(
                    text = p.dayLabel,
                    color = Color(0xFFFFE566),
                    glowColor = Color(0xFFFFAE00),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    blurRadius = 10f,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AchievementTitleRow(
    title: AchievementTitle,
    currentMinutes: Int,
    palette: SystemPalette
) {
    val unlocked = currentMinutes >= title.requirementMinutes
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                0.8.dp,
                if (unlocked) palette.core.copy(alpha = 0.8f) else SystemColors.WireframeBorder.copy(alpha = 0.22f)
            )
            .background(if (unlocked) palette.core.copy(alpha = 0.14f) else Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            GlowingText(
                text = title.name,
                color = if (unlocked) palette.filament else SystemColors.TextSecondary,
                glowColor = if (unlocked) palette.core else Color.Transparent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                blurRadius = 10f
            )
            Text(
                text = title.subtitle,
                color = SystemColors.TextSecondary,
                fontSize = 10.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (unlocked) "EARNED" else "${title.requirementMinutes}m",
            color = if (unlocked) palette.highlight else SystemColors.TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun MetricBox(label: String, value: String, palette: SystemPalette) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .border(0.8.dp, palette.core.copy(alpha = 0.55f))
            .background(palette.core.copy(alpha = 0.12f))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        GlowingText(
            text = value,
            color = palette.filament,
            glowColor = palette.core,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            blurRadius = 12f
        )
        Text(
            text = label,
            color = SystemColors.TextSecondary,
            fontSize = 9.sp,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
private fun StatProgressRow(stat: PlayerStat, palette: SystemPalette) {
    val animatedProgress by animateFloatAsState(
        targetValue = stat.progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "stat_${stat.code}"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${stat.code} // ${stat.label.uppercase(Locale.US)}",
                color = palette.filament,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            GlowingText(
                text = "${stat.value}",
                color = palette.highlight,
                glowColor = palette.core,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                blurRadius = 10f
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            color = palette.highlight,
            trackColor = Color.White.copy(alpha = 0.12f),
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
        )
    }
}

@Composable
private fun CreditsTabContent(
    palette: SystemPalette,
    animSpeed: Float,
    onSpeedChange: (Float) -> Unit,
    onOpenSetup: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "credits_panel") {
            SystemGlassPanel(palette = palette, animationSpeed = animSpeed) {
                SystemHeaderRow(title = "CREDITS", palette = palette)

                CreditRow("SYSTEM", "Arise Focus")
                CreditRow("VERSION", "v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})")
                CreditRow("UI ENGINE", "Compose + Material 3")
                CreditRow("PHYSICS", "Interactive Spring Engine")
                CreditRow("OPTICS", "Gaussian Neon + Caustics")
                CreditRow("PIPELINE", "Termux ARM64 → GitHub CI")

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PLASMA SPEED",
                        color = SystemColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp
                    )
                    GlowingText(
                        text = String.format(Locale.US, "%.1fx", animSpeed),
                        color = palette.highlight,
                        glowColor = palette.core,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        blurRadius = 10f
                    )
                }
                Slider(
                    value = animSpeed,
                    onValueChange = onSpeedChange,
                    valueRange = 0.4f..2.5f,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.highlight,
                        activeTrackColor = palette.core,
                        inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))
                AriseSpringButton(
                    label = "SYSTEM SETUP",
                    palette = palette,
                    onClick = onOpenSetup
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "This system is designed to assist the development of the Player.",
                    color = SystemColors.TextSecondary,
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CreditRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = SystemColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            color = SystemColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AriseBottomNavBar(
    selectedTab: AriseTab,
    palette: SystemPalette,
    onSelectTab: (AriseTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .border(1.dp, palette.core.copy(alpha = 0.72f))
            .background(palette.glassTop)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        AriseTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (isPressed) 0.9f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "navScale_${tab.name}"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onSelectTab(tab) }
                    )
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(if (isSelected) 38.dp else 0.dp)
                        .height(2.5.dp)
                        .background(if (isSelected) palette.highlight else Color.Transparent)
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlowingText(
                    text = tab.title,
                    color = if (isSelected) palette.filament else SystemColors.TextSecondary,
                    glowColor = if (isSelected) palette.core else Color.Transparent,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                    letterSpacing = 2.sp,
                    blurRadius = 12f
                )
            }
        }
    }
}

@Composable
private fun AriseSpringButton(
    label: String,
    palette: SystemPalette,
    onClick: () -> Unit
) {
    SystemActionButton(
        label = label,
        palette = palette,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    )
}
