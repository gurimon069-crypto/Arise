package com.system.arise.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.system.arise.data.ActiveModal
import com.system.arise.data.AnimSpeed
import com.system.arise.data.AppState
import com.system.arise.data.CardThemePreset
import com.system.arise.data.GlitchLevel
import com.system.arise.data.HudSettings
import com.system.arise.ui.components.GlowingText
import com.system.arise.ui.components.MicroTag
import com.system.arise.ui.components.SubPanel
import com.system.arise.ui.components.SysButton
import com.system.arise.ui.components.SysSlider
import com.system.arise.ui.components.SystemToggleRow
import com.system.arise.ui.components.SystemWindowBlueprint
import com.system.arise.ui.theme.SystemIcons
import com.system.arise.ui.theme.SystemThemeTokens

private data class GuideSection(val title: String, val body: String)

private val guideSections = listOf(
    GuideSection(
        "ATTRIBUTES & BALANCE",
        "Six attributes govern your Player OS: [INT] Intelligence (study & recall), [VIT] Vitality (health & sleep), [DIS] Discipline (streaks & dailies), [FOC] Focus (uninterrupted timer blocks), [CRE] Creativity (projects & skills), and [SOC] Life & Mindset (chores, journaling, finance)."
    ),
    GuideSection(
        "RANK PROGRESSION RULES",
        "Ranks scale from E-RANK ▸ INITIATE up to MONARCH using a balanced blend of Total XP, Active Streak, and Study × Life consistency—so spamming one tiny task never breaks progression."
    ),
    GuideSection(
        "STUDY + DAILY LIFE LOOP",
        "Use Study Hub for timed deep work, Subject Mastery tracking, and spaced-repetition flashcards. Use Daily Life for Morning/Afternoon/Night routines and 5-step Energy Check-Ins that correlate with your Analytics."
    ),
    GuideSection(
        "IMPROVEMENT AREAS & CHARTS",
        "Growth & Analytics automatically detects your weakest 2 attributes, most skipped habit, under-studied subject, and lowest-energy block—offering one-tap Recovery Quests."
    ),
    GuideSection(
        "HUD CUSTOMIZATION & BACKUP",
        "Tune TEXT GLOW, CARD GLOW, OPACITY, GLITCH LEVEL, and ANIM SPEED live. Export your entire progress to portable JSON anytime inside Backup I/O."
    )
)

@Composable
fun SystemGuideWindow(
    state: AppState,
    onUpdateSettings: ((HudSettings) -> HudSettings) -> Unit,
    onOpenModal: (ActiveModal) -> Unit
) {
    val s = state.settings
    var expandedGuide by remember { mutableStateOf<String?>(guideSections.first().title) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // HUD CUSTOMIZATION
        item {
            SystemWindowBlueprint(
                title = "HUD CUSTOMIZATION",
                theme = s.themePreset,
                alertSymbol = "⚙"
            ) {
                Text(
                    text = "THEME PRESET",
                    style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, letterSpacing = 1.sp)
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CardThemePreset.entries) { preset ->
                        MicroTag(
                            label = preset.label,
                            theme = preset,
                            selected = s.themePreset == preset,
                            onClick = { onUpdateSettings { it.copy(themePreset = preset) } }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                SliderLabelRow("TEXT GLOW", "${(s.textGlow * 100).toInt()}%")
                SysSlider(
                    value = s.textGlow,
                    valueRange = 0f..1.5f,
                    theme = s.themePreset,
                    onValueChange = { v -> onUpdateSettings { it.copy(textGlow = v) } }
                )

                SliderLabelRow("CARD GLOW / RAIL BLOOM", "${(s.cardGlow * 100).toInt()}%")
                SysSlider(
                    value = s.cardGlow,
                    valueRange = 0f..1.5f,
                    theme = s.themePreset,
                    onValueChange = { v -> onUpdateSettings { it.copy(cardGlow = v) } }
                )

                SliderLabelRow("CARD OPACITY", "${(s.cardOpacity * 100).toInt()}%")
                SysSlider(
                    value = s.cardOpacity,
                    valueRange = 0.55f..1.0f,
                    theme = s.themePreset,
                    onValueChange = { v -> onUpdateSettings { it.copy(cardOpacity = v) } }
                )

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "GLITCH LEVEL",
                    style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, letterSpacing = 1.sp)
                )
                Spacer(Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GlitchLevel.entries.forEach { gl ->
                        MicroTag(
                            label = gl.label,
                            theme = s.themePreset,
                            selected = s.glitchLevel == gl,
                            onClick = { onUpdateSettings { it.copy(glitchLevel = gl) } }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = "ANIM SPEED",
                    style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, letterSpacing = 1.sp)
                )
                Spacer(Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnimSpeed.entries.forEach { sp ->
                        MicroTag(
                            label = sp.label,
                            theme = s.themePreset,
                            selected = s.animSpeed == sp,
                            onClick = { onUpdateSettings { it.copy(animSpeed = sp) } }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                SystemToggleRow(
                    label = "AMBIENT MANA PARTICLES",
                    enabled = s.particlesEnabled,
                    onToggle = { onUpdateSettings { it.copy(particlesEnabled = !it.particlesEnabled) } }
                )
                SystemToggleRow(
                    label = "COMPACT DENSITY MODE",
                    enabled = s.compactMode,
                    onToggle = { onUpdateSettings { it.copy(compactMode = !it.compactMode) } }
                )
                SystemToggleRow(
                    label = "HAPTIC FEEDBACK",
                    enabled = s.hapticsEnabled,
                    onToggle = { onUpdateSettings { it.copy(hapticsEnabled = !it.hapticsEnabled) } }
                )
                SystemToggleRow(
                    label = "LOCK INFO BADGES",
                    enabled = s.lockInfoVisible,
                    onToggle = { onUpdateSettings { it.copy(lockInfoVisible = !it.lockInfoVisible) } }
                )
            }
        }

        // BACKUP & RESET
        item {
            SystemWindowBlueprint(
                title = "DATA & RESET",
                theme = CardThemePreset.AMBER,
                alertSymbol = "◆"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SysButton(
                        text = "${SystemIcons.BACKUP} BACKUP",
                        theme = CardThemePreset.AMBER,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenModal(ActiveModal.BackupIo) }
                    )
                    SysButton(
                        text = "${SystemIcons.RESET} RESET DATA",
                        theme = CardThemePreset.CRIMSON,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenModal(ActiveModal.ResetConfirm) }
                    )
                }
            }
        }

        // INTERACTIVE [ HOW TO ] MANUAL
        item {
            SystemWindowBlueprint(
                title = "HOW TO MANUAL",
                theme = CardThemePreset.BLUE,
                alertSymbol = "?"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    guideSections.forEach { sec ->
                        val isOpen = expandedGuide == sec.title
                        SubPanel(
                            theme = CardThemePreset.BLUE,
                            borderAlpha = if (isOpen) 0.65f else 0.3f,
                            onClick = { expandedGuide = if (isOpen) null else sec.title }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlowingText(
                                    text = "${if (isOpen) "▾" else "▸"} ${sec.title}",
                                    theme = CardThemePreset.BLUE,
                                    fontSize = 11.sp
                                )
                            }
                            if (isOpen) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = sec.body,
                                    style = SystemThemeTokens.bodyStyle(color = SystemThemeTokens.IceWhite.copy(alpha = 0.88f), fontSize = 11.sp)
                                )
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
private fun SliderLabelRow(label: String, valueText: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = SystemThemeTokens.bodyStyle(fontSize = 10.sp, letterSpacing = 0.9.sp))
        Text(
            valueText,
            style = SystemThemeTokens.bodyStyle(
                color = SystemThemeTokens.IceWhite,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                tabularNums = true
            )
        )
    }
}
