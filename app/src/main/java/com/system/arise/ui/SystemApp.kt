package com.system.arise.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.system.arise.data.AppTab
import com.system.arise.data.SystemUiToast
import com.system.arise.data.SystemViewModel
import com.system.arise.ui.components.GlowingText
import com.system.arise.ui.components.SystemVoidBackground
import com.system.arise.ui.modals.SystemModalHost
import com.system.arise.ui.screens.DailyLifeWindow
import com.system.arise.ui.screens.GrowthAnalyticsWindow
import com.system.arise.ui.screens.QuestsAndArchiveWindow
import com.system.arise.ui.screens.StatusWindow
import com.system.arise.ui.screens.StudyHubWindow
import com.system.arise.ui.screens.SystemGuideWindow
import com.system.arise.ui.theme.ProvideHudSettings
import com.system.arise.ui.theme.SystemThemeTokens

@Composable
fun SystemApp(vm: SystemViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val activeTab by vm.activeTab.collectAsState()
    val activeModal by vm.activeModal.collectAsState()
    val timer by vm.timer.collectAsState()
    val toast by vm.toast.collectAsState()

    ProvideHudSettings(state.settings) {
        val pal = SystemThemeTokens.paletteFor(state.settings.themePreset)
        Box(modifier = Modifier.fillMaxSize()) {
            // Global persistent animated void background
            SystemVoidBackground()

            // Main screen content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                // Sleek top status bar header
                if (!timer.isFullscreenOverlay) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlowingText(
                            text = "SYSTEM // ARISE",
                            theme = state.settings.themePreset,
                            fontSize = 12.sp,
                            letterSpacing = 2.2.sp
                        )
                        Text(
                            text = "[ ${activeTab.label} ]",
                            style = SystemThemeTokens.bodyStyle(
                                color = pal.bright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            )
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (activeTab) {
                        AppTab.STATUS -> StatusWindow(
                            state = state,
                            onOpenModal = vm::openModal,
                            onNavigate = vm::selectTab,
                            onCompleteQuest = vm::progressOrCompleteQuest
                        )
                        AppTab.STUDY -> StudyHubWindow(
                            state = state,
                            timer = timer,
                            onSetMode = vm::setFocusMode,
                            onSelectSubject = vm::setFocusSubject,
                            onStartResume = vm::startOrResumeTimer,
                            onPause = vm::pauseTimer,
                            onRequestAbandon = vm::requestAbandonTimer,
                            onCompleteSession = { vm.completeFocusSession(auto = false) },
                            onToggleFullscreen = vm::setFocusFullscreen,
                            onCompleteTopic = vm::completeSubjectTopic,
                            onAddSubject = vm::addSubject,
                            onRateCard = vm::rateFlashcard,
                            onAddFlashcard = vm::addFlashcard
                        )
                        AppTab.LIFE -> DailyLifeWindow(
                            state = state,
                            onToggleHabit = vm::toggleHabit,
                            onAddHabit = vm::addHabit,
                            onSetEnergy = vm::setDailyEnergy,
                            onCompleteQuest = vm::progressOrCompleteQuest,
                            onOpenModal = vm::openModal
                        )
                        AppTab.GROWTH -> GrowthAnalyticsWindow(
                            state = state,
                            onAddRecoveryQuest = vm::addRecoveryQuest
                        )
                        AppTab.QUESTS -> QuestsAndArchiveWindow(
                            state = state,
                            onProgressQuest = vm::progressOrCompleteQuest,
                            onDeleteQuest = vm::deleteQuest,
                            onOpenModal = vm::openModal
                        )
                        AppTab.SYSTEM -> SystemGuideWindow(
                            state = state,
                            onUpdateSettings = vm::updateSettings,
                            onOpenModal = vm::openModal
                        )
                    }
                }
            }

            // Sleek bottom navigation dock (1dp glowing cyan top hairline + 20dp x 2dp indicator bar)
            if (!timer.isFullscreenOverlay) {
                SystemBottomDock(
                    activeTab = activeTab,
                    onSelectTab = vm::selectTab,
                    themePreset = state.settings.themePreset,
                    hapticsEnabled = state.settings.hapticsEnabled,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Floating +XP System Toast Banner
            AnimatedVisibility(
                visible = toast != null,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 42.dp, start = 20.dp, end = 20.dp)
            ) {
                toast?.let { ToastBanner(it) }
            }

            // Unified in-window modal overlay host (exit-latch closing animations)
            SystemModalHost(
                activeModal = activeModal,
                state = state,
                onDismiss = vm::closeModal,
                onCreateQuest = vm::addQuest,
                onUnlockSkillNode = vm::unlockSkillNode,
                onExportJson = vm::exportBackupJson,
                onImportJson = vm::importBackupJson,
                onConfirmReset = vm::resetAllData,
                onConfirmAbandonFocus = vm::abandonTimerConfirmed
            )
        }
    }
}

@Composable
private fun SystemBottomDock(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    themePreset: com.system.arise.data.CardThemePreset,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val pal = SystemThemeTokens.paletteFor(themePreset)
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF020712).copy(alpha = 0.96f))
            .navigationBarsPadding()
    ) {
        // 1dp glowing cyan top hairline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, pal.bright.copy(alpha = 0.85f), pal.ice, pal.bright.copy(alpha = 0.85f), Color.Transparent)
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelectTab(tab)
                        }
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Slim 20dp x 2dp active indicator bar above icon
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(2.dp)
                            .background(if (selected) pal.bright else Color.Transparent)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tab.glyph,
                        style = SystemThemeTokens.glowTextStyle(
                            color = if (selected) pal.ice else SystemThemeTokens.SlateLabel,
                            glowColor = pal.bright,
                            glowStrength = if (selected) 0.9f else 0f,
                            fontSize = 14.sp,
                            letterSpacing = 0.sp
                        )
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        maxLines = 1,
                        style = SystemThemeTokens.bodyStyle(
                            color = if (selected) pal.bright else SystemThemeTokens.SlateLabel,
                            fontSize = 8.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            letterSpacing = 0.6.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ToastBanner(toast: SystemUiToast) {
    val pal = SystemThemeTokens.paletteFor(toast.theme)
    Box(
        modifier = Modifier
            .background(Color(0xFF030B1A).copy(alpha = 0.96f))
            .border(1.2.dp, pal.bright)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        GlowingText(
            text = "[ ${toast.text} ]",
            theme = toast.theme,
            color = pal.ice,
            fontSize = 11.sp,
            letterSpacing = 1.sp
        )
    }
}
