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
    val isBlocked: Boolean = true,
    val isCustom: Boolean = false
)

data class PlayerStat(
    val code: String,
    val label: String,
    val value: Int,
    val progress: Float
)

data class RankTier(
    val code: String,
    val title: String,
    val minMinutes: Int,
    val perk: String
)

data class AchievementTitle(
    val name: String,
    val requirementMinutes: Int,
    val subtitle: String
)

data class GrowthPoint(
    val dayLabel: String,
    val minutes: Float
)

data class FocusUiState(
    val currentTab: AriseTab = AriseTab.QUEST,
    val mode: SystemMode = SystemMode.STANDBY,
    val playerLevel: Int = 12,
    val xpProgress: Float = 0.64f,
    val completedQuests: Int = 18,
    val streakDays: Int = 5,
    val totalFocusMinutes: Int = 450,
    val selectedMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val showRankWindow: Boolean = false,
    val showAddAppDialog: Boolean = false,
    val blockedApps: List<BlockedApp> = defaultBlockedApps(),
    val interceptedAppName: String? = null
) {
    val currentRank: RankTier
        get() = rankTiers.lastOrNull { totalFocusMinutes >= it.minMinutes } ?: rankTiers.first()

    val rankLabel: String
        get() = currentRank.code
}

val rankTiers = listOf(
    RankTier("E-RANK", "Awakened Novice", 0, "Basic Distraction Seal"),
    RankTier("D-RANK", "Gate Runner", 120, "2h Focus Threshold"),
    RankTier("C-RANK", "Shadow Striker", 300, "5h Deep Work Unlocked"),
    RankTier("B-RANK", "Dungeon Breaker", 720, "12h Discipline Mastery"),
    RankTier("A-RANK", "Elite Hunter", 1500, "25h Flow State Aura"),
    RankTier("S-RANK", "National Level", 3000, "50h Unbroken Will"),
    RankTier("MONARCH", "Shadow Monarch", 6000, "100h Supreme Focus")
)

val achievementTitles = listOf(
    AchievementTitle("First Awakening", 25, "Complete 1 focus quest"),
    AchievementTitle("Gate Closer", 120, "Seal distractions for 2 hours"),
    AchievementTitle("Awakened Scholar", 300, "Accumulate 5 hours of study"),
    AchievementTitle("Shadow Strategist", 720, "Accumulate 12 hours of study"),
    AchievementTitle("Domain Master", 1500, "Accumulate 25 hours of study"),
    AchievementTitle("Monarch of Focus", 3000, "Accumulate 50 hours of study")
)

val quickAddPresets = listOf(
    BlockedApp("com.discord", "Discord", "Chat", isCustom = true),
    BlockedApp("com.snapchat.android", "Snapchat", "Social", isCustom = true),
    BlockedApp("com.whatsapp", "WhatsApp", "Chat", isCustom = true),
    BlockedApp("com.netflix.mediaclient", "Netflix", "Video", isCustom = true),
    BlockedApp("org.telegram.messenger", "Telegram", "Chat", isCustom = true),
    BlockedApp("com.android.chrome", "Chrome", "Browser", isCustom = true)
)

fun defaultGrowthHistory(): List<GrowthPoint> = listOf(
    GrowthPoint("MON", 35f),
    GrowthPoint("TUE", 50f),
    GrowthPoint("WED", 45f),
    GrowthPoint("THU", 80f),
    GrowthPoint("FRI", 70f),
    GrowthPoint("SAT", 95f),
    GrowthPoint("SUN", 75f)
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
