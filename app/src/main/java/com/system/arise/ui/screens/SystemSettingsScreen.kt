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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.ActiveModal
import com.system.arise.data.SystemState
import com.system.arise.theme.LocalSystemVisualConfig
import com.system.arise.theme.SystemColors
import com.system.arise.theme.SystemPalettes
import com.system.arise.theme.SystemVisualConfig
import com.system.arise.theme.bodyTextStyle
import com.system.arise.ui.components.AnimeSystemWindow
import com.system.arise.ui.components.SystemButton
import com.system.arise.ui.components.SystemInput
import com.system.arise.ui.components.SystemSectionHeader
import com.system.arise.ui.components.SystemSlider
import com.system.arise.ui.components.SystemToggleRow

@Composable
fun SystemSettingsScreen(
    state: SystemState,
    onUpdateSettings: ((SystemVisualConfig) -> SystemVisualConfig) -> Unit,
    onUpdatePlayerName: (String) -> Unit,
    onOpenModal: (ActiveModal) -> Unit
) {
    val config = LocalSystemVisualConfig.current
    val palette = config.activePalette
    var nameDraft by remember(state.playerName) { mutableStateOf(state.playerName) }
    var openGuideIdx by remember { mutableStateOf(-1) }

    val guideItems = remember {
        listOf(
            "STATUS & RANKS" to "Your Rank scales from E-RANK to MONARCH based on total XP, active streak consistency, and your lowest attribute balance. Tap the hexagonal crest to view the Rank Constellation.",
            "STUDY HUB" to "Run Pomodoro or Deep Work sprints to gain +FOC and +INT XP automatically. Log subject topics and review Recall Vault flashcards with AGAIN / HARD / GOOD / EASY spacing.",
            "DAILY LIFE & DIAGNOSTICS" to "Check in your 1–5 Energy level daily and log habits across Morning, Afternoon, and Night blocks. Open STATS to inspect auto-detected Improvement Areas and spawn one-tap Recovery Quests.",
            "SKILL TREE & BACKUP" to "Each Player Level grants 1 Skill Point (SP) to unlock glowing conduit nodes inside the Monarch Purple Skill Tree. Export your JSON backup anytime to transfer saves across devices."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = 14.dp)
    ) {
        // PLAYER PROFILE
        AnimeSystemWindow(title = "PLAYER IDENTITY", palette = palette, headerGlyph = "◈") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SystemInput(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    placeholder = "PLAYER NAME",
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
                SystemButton(
                    text = "SAVE",
                    onClick = { onUpdatePlayerName(nameDraft) },
                    palette = palette,
                    accentFilled = true
                )
            }
        }

        // THEME PRESETS
        AnimeSystemWindow(title = "WINDOW THEME", palette = palette, headerGlyph = "⚙") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SystemPalettes.AllSelectable.forEach { preset ->
                    val selected = config.themeId == preset.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = if (selected) 1.5.dp else 0.75.dp,
                                color = if (selected) preset.core else preset.bright.copy(alpha = 0.55f),
                                shape = RectangleShape
                            )
                            .background(preset.deep.copy(alpha = if (selected) 0.85f else 0.45f))
                            .clickable { onUpdateSettings { it.copy(themeId = preset.id) } }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.label.split(" ").first(),
                            maxLines = 1,
                            softWrap = false,
                            style = bodyTextStyle(10.sp, preset.core, FontWeight.Bold)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            SystemSectionHeader("HOLOGRAPHIC CALIBRATION", palette = palette)
            Spacer(modifier = Modifier.height(8.dp))

            SystemSlider("TEXT GLOW", config.textGlow, { v -> onUpdateSettings { it.copy(textGlow = v) } }, valueRange = 0f..1.2f, palette = palette)
            Spacer(modifier = Modifier.height(8.dp))
            SystemSlider("CARD GLOW", config.cardGlow, { v -> onUpdateSettings { it.copy(cardGlow = v) } }, valueRange = 0f..1.3f, palette = palette)
            Spacer(modifier = Modifier.height(8.dp))
            SystemSlider("CARD OPACITY", config.cardOpacity, { v -> onUpdateSettings { it.copy(cardOpacity = v) } }, valueRange = 0.55f..0.98f, palette = palette)
            Spacer(modifier = Modifier.height(8.dp))
            SystemSlider("GLITCH LEVEL", config.glitchLevel, { v -> onUpdateSettings { it.copy(glitchLevel = v) } }, valueRange = 0f..1f, palette = palette)
            Spacer(modifier = Modifier.height(8.dp))
            SystemSlider(
                "ANIM SPEED",
                config.animSpeed,
                { v -> onUpdateSettings { it.copy(animSpeed = v) } },
                valueRange = 0.5f..2.0f,
                valueFormatter = { String.format("%.1f×", it) },
                palette = palette
            )

            Spacer(modifier = Modifier.height(8.dp))
            SystemToggleRow("AMBIENT PARTICLES", config.particlesEnabled, { b -> onUpdateSettings { it.copy(particlesEnabled = b) } }, palette = palette)
            SystemToggleRow("COMPACT MODE", config.compactMode, { b -> onUpdateSettings { it.copy(compactMode = b) } }, palette = palette)
            SystemToggleRow("HAPTIC TICKS", config.hapticsEnabled, { b -> onUpdateSettings { it.copy(hapticsEnabled = b) } }, palette = palette)
            SystemToggleRow("LOCK INFO DETAILS", config.showLockedDetails, { b -> onUpdateSettings { it.copy(showLockedDetails = b) } }, palette = palette)
        }

        // DATA & BACKUP
        AnimeSystemWindow(title = "SAVE & BACKUP", palette = palette) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SystemButton("EXPORT JSON", onClick = { onOpenModal(ActiveModal.ExportJson) }, palette = palette, modifier = Modifier.weight(1f))
                SystemButton("IMPORT JSON", onClick = { onOpenModal(ActiveModal.ImportJson) }, palette = palette, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            SystemButton(
                text = "RESET ALL SYSTEM DATA",
                onClick = { onOpenModal(ActiveModal.ConfirmReset) },
                palette = SystemPalettes.WarningCrimson,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // COLLAPSIBLE [ HOW TO ] MANUAL ACCORDIONS
        AnimeSystemWindow(title = "HOW TO", palette = palette, headerGlyph = "?") {
            guideItems.forEachIndexed { idx, (title, body) ->
                val expanded = openGuideIdx == idx
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(0.75.dp, palette.bright.copy(alpha = if (expanded) 0.7f else 0.35f), RectangleShape)
                        .background(Color(0xFF030B1D).copy(alpha = 0.6f))
                        .clickable { openGuideIdx = if (expanded) -1 else idx }
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, style = bodyTextStyle(11.5.sp, if (expanded) palette.core else SystemColors.TextPrimary, FontWeight.Bold))
                        Text(if (expanded) "−" else "+", style = bodyTextStyle(13.sp, palette.bright, FontWeight.Bold))
                    }
                    if (expanded) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(body, style = bodyTextStyle(11.5.sp, SystemColors.TextSecondary))
                    }
                }
            }
        }
    }
}
