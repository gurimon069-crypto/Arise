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

enum class ClockMode(val label: String) {
    TIMER("TIMER"),
    STOPWATCH("STOPWATCH")
}

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val isSystemApp: Boolean = false
)

data class PlayerStat(
    val code: String,
    val label: String,
    val value: Int,
    val progress: Float
)

data class RankTier(
    val symbol: String,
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
    val clockMode: ClockMode = ClockMode.TIMER,
    val playerLevel: Int = 1,
    val xpProgress: Float = 0f,
    val completedQuests: Int = 0,
    val streakDays: Int = 0,
    val totalFocusMinutes: Int = 0,
    val selectedMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val elapsedStopwatchSeconds: Int = 0,
    val strictLockEnabled: Boolean = true,
    val showRankWindow: Boolean = false,
    val showAddAppDialog: Boolean = false,
    val showResetDialog: Boolean = false,
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val sealedPackages: Set<String> = emptySet(),
    val interceptedAppName: String? = null
) {
    val currentRank: RankTier
        get() = rankTiers.lastOrNull { totalFocusMinutes >= it.minMinutes } ?: rankTiers.first()

    val rankLabel: String
        get() = currentRank.code

    // Only actually installed apps that are currently sealed/disabled
    val sealedInstalledApps: List<InstalledAppInfo>
        get() = installedApps.filter { sealedPackages.contains(it.packageName) }
}

val rankTiers = listOf(
    RankTier("Ε", "E-RANK", "Awakened Novice", 0, "Basic Distraction Seal"),
    RankTier("Δ", "D-RANK", "Gate Runner", 120, "2h Focus Threshold"),
    RankTier("Γ", "C-RANK", "Shadow Striker", 300, "5h Deep Work Unlocked"),
    RankTier("Β", "B-RANK", "Dungeon Breaker", 720, "12h Discipline Mastery"),
    RankTier("Α", "A-RANK", "Elite Hunter", 1500, "25h Flow State Aura"),
    RankTier("Σ", "S-RANK", "National Level", 3000, "50h Unbroken Will"),
    RankTier("Ω", "MONARCH", "Shadow Monarch", 6000, "100h Supreme Focus")
)

val achievementTitles = listOf(
    AchievementTitle("First Awakening", 25, "Complete 1 focus quest"),
    AchievementTitle("Gate Closer", 120, "Seal distractions for 2 hours"),
    AchievementTitle("Awakened Scholar", 300, "Accumulate 5 hours of study"),
    AchievementTitle("Shadow Strategist", 720, "Accumulate 12 hours of study"),
    AchievementTitle("Domain Master", 1500, "Accumulate 25 hours of study"),
    AchievementTitle("Monarch of Focus", 3000, "Accumulate 50 hours of study")
)

fun defaultGrowthHistory(totalMinutes: Int): List<GrowthPoint> {
    val base = (totalMinutes / 7f).coerceAtLeast(1f)
    return listOf(
        GrowthPoint("MON", (base * 0.6f).coerceAtLeast(0f)),
        GrowthPoint("TUE", (base * 0.9f).coerceAtLeast(0f)),
        GrowthPoint("WED", (base * 0.7f).coerceAtLeast(0f)),
        GrowthPoint("THU", (base * 1.3f).coerceAtLeast(0f)),
        GrowthPoint("FRI", (base * 1.1f).coerceAtLeast(0f)),
        GrowthPoint("SAT", (base * 1.4f).coerceAtLeast(0f)),
        GrowthPoint("SUN", base)
    )
}

fun realPlayerStats(totalMinutes: Int, quests: Int, streakDays: Int): List<PlayerStat> {
    val foc = totalMinutes / 10
    val wil = quests
    val intel = totalMinutes / 15
    val agi = streakDays
    val str = (quests + streakDays) / 2
    return listOf(
        PlayerStat("FOC", "Focus Depth", foc, (foc / 50f).coerceIn(0f, 1f)),
        PlayerStat("WIL", "Willpower", wil, (wil / 50f).coerceIn(0f, 1f)),
        PlayerStat("INT", "Discipline", intel, (intel / 50f).coerceIn(0f, 1f)),
        PlayerStat("AGI", "Recovery", agi, (agi / 30f).coerceIn(0f, 1f)),
        PlayerStat("STR", "Consistency", str, (str / 40f).coerceIn(0f, 1f))
    )
}
