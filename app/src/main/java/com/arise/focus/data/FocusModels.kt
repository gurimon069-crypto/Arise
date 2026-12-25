package com.arise.focus.data

enum class SystemMode {
    STANDBY,
    ARISE_ACTIVE,
    PENALTY
}

enum class AriseTab(val title: String) {
    QUEST("QUEST"),
    GROWTH("GROWTH"),
    CREDITS("CREDITS")
}

data class BlockedApp(
    val packageName: String,
    val label: String,
    val category: String,
    val isBlocked: Boolean = true
)

data class PlayerStat(
    val code: String,
    val label: String,
    val value: Int,
    val progress: Float
)

data class FocusUiState(
    val currentTab: AriseTab = AriseTab.QUEST,
    val mode: SystemMode = SystemMode.STANDBY,
    val playerLevel: Int = 12,
    val rankLabel: String = "C-RANK",
    val xpProgress: Float = 0.64f,
    val completedQuests: Int = 18,
    val streakDays: Int = 5,
    val totalFocusMinutes: Int = 450,
    val selectedMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val blockedApps: List<BlockedApp> = defaultBlockedApps(),
    val interceptedAppName: String? = null
)

fun defaultBlockedApps(): List<BlockedApp> = listOf(
    BlockedApp("com.instagram.android", "Instagram", "Social"),
    BlockedApp("com.google.android.youtube", "YouTube", "Video"),
    BlockedApp("com.zhiliaoapp.musically", "TikTok", "Short-Form"),
    BlockedApp("com.twitter.android", "X / Twitter", "Social"),
    BlockedApp("com.reddit.frontpage", "Reddit", "Forum")
)

fun defaultPlayerStats(level: Int): List<PlayerStat> = listOf(
    PlayerStat("FOC", "Focus Depth", 28 + level, 0.82f),
    PlayerStat("WIL", "Willpower", 24 + level, 0.74f),
    PlayerStat("INT", "Discipline", 21 + level, 0.68f),
    PlayerStat("AGI", "Recovery", 19 + level, 0.61f),
    PlayerStat("STR", "Consistency", 17 + level, 0.56f)
)
