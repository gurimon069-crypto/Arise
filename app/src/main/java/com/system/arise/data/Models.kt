package com.system.arise.data

import androidx.compose.runtime.Immutable

enum class CardThemePreset(val label: String) {
    BLUE("BLUE"),
    MONARCH("MONARCH"),
    AMBER("AMBER"),
    CRIMSON("CRIMSON"),
    SLATE("SLATE")
}

enum class GlitchLevel(val label: String, val intensity: Float) {
    OFF("OFF", 0f),
    LOW("LOW", 0.35f),
    NORM("NORM", 0.7f),
    HIGH("HIGH", 1.0f)
}

enum class AnimSpeed(val label: String, val multiplier: Float) {
    OFF("OFF", 0f),
    SLOW("SLOW", 1.6f),
    NORM("NORM", 1.0f),
    FAST("FAST", 0.55f)
}

enum class AttributeType(val tag: String, val fullName: String, val glyph: String, val domain: String) {
    INT("INT", "Intelligence", "◈", "Study, reading, flashcards, courses"),
    VIT("VIT", "Vitality", "✚", "Workouts, walking, sleep, hydration"),
    DIS("DIS", "Discipline", "▣", "Streaks, wake-up consistency, dailies"),
    FOC("FOC", "Focus", "◎", "Uninterrupted Pomodoro & deep work"),
    CRE("CRE", "Creativity", "✧", "Coding, projects, writing, design"),
    SOC("SOC", "Life & Mindset", "◇", "Journaling, chores, errands, finance")
}

enum class PlayerRank(
    val shortLabel: String,
    val title: String,
    val minScore: Int,
    val accentHex: Long
) {
    E("E-RANK", "INITIATE", 0, 0xFF94A3B8),
    D("D-RANK", "APPRENTICE", 600, 0xFF38BDF8),
    C("C-RANK", "RESEARCHER", 1600, 0xFF00D4FF),
    B("B-RANK", "THEORIST", 3200, 0xFF3B82F6),
    A("A-RANK", "ARCHON", 5800, 0xFFA855F7),
    S("S-RANK", "SOVEREIGN", 9500, 0xFFC084FC),
    SS("SS-RANK", "NATIONAL", 15000, 0xFFFFC442),
    MONARCH("MONARCH", "SHADOW MONARCH", 23000, 0xFFFFE57F);

    val displayName: String
        get() = if (this == MONARCH) "MONARCH" else "$shortLabel ▸ $title"
}

enum class QuestCategory(val label: String) {
    STUDY("STUDY"),
    LIFE("LIFE"),
    DAILY("DAILY"),
    BOSS("BOSS")
}

enum class QuestDifficulty(val code: String, val xpReward: Int, val theme: CardThemePreset) {
    E("E", 40, CardThemePreset.SLATE),
    D("D", 75, CardThemePreset.BLUE),
    C("C", 120, CardThemePreset.BLUE),
    B("B", 180, CardThemePreset.AMBER),
    A("A", 280, CardThemePreset.MONARCH),
    S("S", 450, CardThemePreset.CRIMSON)
}

enum class LifeCategory(val label: String, val glyph: String, val attribute: AttributeType) {
    HEALTH("Health & Fitness", "✚", AttributeType.VIT),
    SLEEP("Sleep & Hydration", "☾", AttributeType.VIT),
    CHORES("Chores & Admin", "▤", AttributeType.SOC),
    MINDFUL("Mindfulness & Journal", "◈", AttributeType.SOC),
    FINANCE("Personal Finance", "◆", AttributeType.DIS),
    SKILL("Side Skills", "✧", AttributeType.CRE)
}

enum class RoutinePeriod(val label: String, val glyph: String) {
    MORNING("MORNING", "◐"),
    AFTERNOON("AFTERNOON", "◑"),
    NIGHT("NIGHT", "◒")
}

enum class FocusMode(val label: String, val defaultMinutes: Int) {
    POMODORO("POMODORO", 25),
    DEEP_WORK("DEEP WORK", 50),
    STOPWATCH("STOPWATCH", 0)
}

enum class FlashcardRating(val label: String, val intervalDays: Int, val xp: Int) {
    AGAIN("AGAIN", 0, 5),
    HARD("HARD", 1, 12),
    GOOD("GOOD", 3, 20),
    EASY("EASY", 7, 28)
}

@Immutable
data class AttributeStat(
    val type: AttributeType,
    val xp: Int = 0,
    val prevWeekXp: Int = 0
) {
    val level: Int get() = (xp / 180) + 1
    val xpInLevel: Int get() = xp % 180
    val xpNeeded: Int get() = 180
    val progress: Float get() = if (xpNeeded <= 0) 0f else (xpInLevel.toFloat() / xpNeeded).coerceIn(0f, 1f)
    val weeklyDelta: Int get() = xp - prevWeekXp
    val trendGlyph: String
        get() = when {
            weeklyDelta > 0 -> "↑"
            weeklyDelta < 0 -> "↓"
            else -> "▸"
        }
}

@Immutable
data class Quest(
    val id: String,
    val title: String,
    val description: String,
    val category: QuestCategory,
    val difficulty: QuestDifficulty,
    val attribute: AttributeType,
    val xpReward: Int = difficulty.xpReward,
    val targetCount: Int = 1,
    val currentCount: Int = 0,
    val isCompleted: Boolean = false,
    val isUrgentDaily: Boolean = false,
    val createdDate: String = "",
    val completedDate: String = ""
)

@Immutable
data class StudySubject(
    val id: String,
    val name: String,
    val code: String,
    val hoursLogged: Float = 0f,
    val targetHours: Float = 20f,
    val completedTopics: Int = 0,
    val totalTopics: Int = 10,
    val daysToExam: Int = 30
) {
    val progress: Float
        get() = if (totalTopics <= 0) 0f else (completedTopics.toFloat() / totalTopics).coerceIn(0f, 1f)
    val isWeak: Boolean
        get() = progress < 0.45f || (daysToExam <= 14 && progress < 0.7f)
}

@Immutable
data class Flashcard(
    val id: String,
    val subjectId: String,
    val front: String,
    val back: String,
    val dueEpochDay: Long = 0L,
    val reviewCount: Int = 0,
    val lastRating: String = ""
)

@Immutable
data class Habit(
    val id: String,
    val title: String,
    val category: LifeCategory,
    val period: RoutinePeriod,
    val streak: Int = 0,
    val completedToday: Boolean = false,
    val missedCount: Int = 0,
    val xpReward: Int = 25
)

@Immutable
data class DailyLogEntry(
    val date: String,
    val xpEarned: Int = 0,
    val studyMinutes: Int = 0,
    val lifeTasksCompleted: Int = 0,
    val focusQuality: Int = 0, // 0..100
    val energyLevel: Int = 0, // 1..5, 0 = unchecked
    val questsCompleted: Int = 0
)

@Immutable
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val current: Int,
    val target: Int,
    val multiplierBonus: Float,
    val unlocked: Boolean
) {
    val progress: Float get() = if (target <= 0) 0f else (current.toFloat() / target).coerceIn(0f, 1f)
}

@Immutable
data class SkillNode(
    val id: String,
    val title: String,
    val description: String,
    val attribute: AttributeType,
    val costXp: Int,
    val x: Float, // Normalized 0f..1f
    val y: Float, // Normalized 0f..1f
    val parentIds: List<String> = emptyList(),
    val unlocked: Boolean = false,
    val bonusLabel: String = "+5% XP"
)

@Immutable
data class ImprovementArea(
    val id: String,
    val tag: String,
    val title: String,
    val detail: String,
    val severityTheme: CardThemePreset,
    val suggestedQuestTitle: String,
    val suggestedCategory: QuestCategory,
    val suggestedAttribute: AttributeType,
    val suggestedDifficulty: QuestDifficulty
)

@Immutable
data class MultiplierItem(
    val label: String,
    val value: Float,
    val detail: String
)

@Immutable
data class HudSettings(
    val themePreset: CardThemePreset = CardThemePreset.BLUE,
    val textGlow: Float = 0.85f,       // 0f..1.5f
    val cardGlow: Float = 0.9f,        // 0f..1.5f
    val cardOpacity: Float = 0.92f,    // 0.55f..1.0f
    val glitchLevel: GlitchLevel = GlitchLevel.NORM,
    val animSpeed: AnimSpeed = AnimSpeed.NORM,
    val particlesEnabled: Boolean = true,
    val compactMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val lockInfoVisible: Boolean = true
)

@Immutable
data class SystemUiToast(
    val id: Long,
    val text: String,
    val theme: CardThemePreset = CardThemePreset.BLUE
)

@Immutable
data class AppState(
    val playerName: String = "PLAYER",
    val totalXp: Int = 0,
    val spendableXp: Int = 0,
    val streakDays: Int = 0,
    val streakFreezes: Int = 1,
    val lastActiveDate: String = "",
    val todayEnergy: Int = 0, // 0 = unset, 1..5
    val morningEnergy: Int = 0,
    val afternoonEnergy: Int = 0,
    val nightEnergy: Int = 0,
    val totalFocusMinutes: Int = 0,
    val zeroPauseStreak: Int = 0,
    val attributes: List<AttributeStat> = emptyList(),
    val quests: List<Quest> = emptyList(),
    val subjects: List<StudySubject> = emptyList(),
    val flashcards: List<Flashcard> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val dailyLogs: List<DailyLogEntry> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val skillNodes: List<SkillNode> = emptyList(),
    val settings: HudSettings = HudSettings()
)
