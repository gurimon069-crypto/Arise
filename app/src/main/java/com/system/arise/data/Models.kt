package com.system.arise.data

import androidx.compose.runtime.Immutable

enum class StatType(val code: String, val label: String, val description: String) {
    INT("INT", "Intelligence", "Study, reading, flashcards, courses, problem-solving."),
    VIT("VIT", "Vitality", "Workouts, walking, sleep, hydration, nutrition."),
    DIS("DIS", "Discipline", "Streaks, wake-up consistency, resisting distractions, Daily Quests."),
    FOC("FOC", "Focus", "Uninterrupted Pomodoro and deep-work timer sessions."),
    CRE("CRE", "Creativity", "Coding, projects, writing, design, music, side skills."),
    SOC("SOC", "Life & Mindset", "Journaling, meditation, chores, errands, finances, check-ins.")
}

enum class RankTier(val title: String, val subtitle: String, val minScore: Int) {
    E("E-RANK", "INITIATE", 0),
    D("D-RANK", "CHALLENGER", 350),
    C("C-RANK", "TACTICIAN", 900),
    B("B-RANK", "VANGUARD", 1800),
    A("A-RANK", "ELITE", 3200),
    S("S-RANK", "APEX", 5200),
    SS("SS-RANK", "SOVEREIGN", 8200),
    MONARCH("MONARCH", "SHADOW ASCENDANT", 12500);

    companion object {
        fun forScore(score: Int): RankTier {
            var current = E
            for (tier in entries) {
                if (score >= tier.minScore) current = tier
            }
            return current
        }

        fun nextAfter(current: RankTier): RankTier? {
            val idx = entries.indexOf(current)
            return if (idx in 0 until entries.lastIndex) entries[idx + 1] else null
        }
    }
}

enum class QuestCategory { STUDY, LIFE, DAILY, BOSS }
enum class QuestDifficulty(val code: String, val xpReward: Int) {
    E("E", 30),
    D("D", 55),
    C("C", 90),
    B("B", 140),
    A("A", 210),
    S("S", 320)
}

enum class RoutineBlock(val label: String) {
    MORNING("MORNING"),
    AFTERNOON("AFTERNOON"),
    NIGHT("NIGHT")
}

enum class AppTab(val label: String) {
    STATUS("STATUS"),
    STUDY("STUDY"),
    LIFE("LIFE"),
    ANALYTICS("ANALYTICS"),
    QUESTS("QUESTS"),
    SYSTEM("SYSTEM")
}

enum class TimerMode(val label: String, val defaultMinutes: Int) {
    POMODORO("POMODORO", 25),
    DEEP_WORK("DEEP WORK", 50),
    STOPWATCH("STOPWATCH", 0)
}

@Immutable
data class StatState(
    val type: StatType,
    val xp: Int = 0,
    val weeklyDelta: Int = 0,
    val previousWeekXp: Int = 0
) {
    val level: Int
        get() = (xp / 120) + 1
    val levelProgress: Float
        get() = ((xp % 120) / 120f).coerceIn(0f, 1f)
    val trendGlyph: String
        get() = when {
            weeklyDelta > 0 -> "↑"
            weeklyDelta < 0 -> "↓"
            else -> "▸"
        }
}

@Immutable
data class QuestItem(
    val id: String,
    val title: String,
    val description: String,
    val category: QuestCategory,
    val difficulty: QuestDifficulty,
    val targetStat: StatType,
    val secondaryStat: StatType? = null,
    val currentProgress: Float = 0f,
    val targetAmount: Float = 1f,
    val unit: String = "done",
    val completed: Boolean = false,
    val isDailyCore: Boolean = false,
    val createdDate: String = ""
)

@Immutable
data class StudySubject(
    val id: String,
    val name: String,
    val masteredTopics: Int = 0,
    val totalTopics: Int = 10,
    val hoursLogged: Float = 0f,
    val examDateIso: String = "",
    val lastStudiedDate: String = ""
) {
    val masteryFraction: Float
        get() = if (totalTopics <= 0) 0f else (masteredTopics.toFloat() / totalTopics).coerceIn(0f, 1f)
}

@Immutable
data class RecallCard(
    val id: String,
    val subjectId: String,
    val prompt: String,
    val answer: String,
    val intervalDays: Int = 0,
    val reviews: Int = 0,
    val lastRating: String = ""
)

@Immutable
data class HabitItem(
    val id: String,
    val title: String,
    val domain: String,
    val routineBlock: RoutineBlock,
    val targetStat: StatType,
    val xpReward: Int = 25,
    val streak: Int = 0,
    val skippedCount: Int = 0,
    val completedToday: Boolean = false
)

@Immutable
data class SkillNode(
    val id: String,
    val title: String,
    val description: String,
    val branch: StatType,
    val row: Int,
    val col: Int,
    val costPoints: Int = 1,
    val requiredNodeId: String? = null,
    val unlocked: Boolean = false
)

@Immutable
data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val target: Int,
    val progress: Int,
    val unlocked: Boolean,
    val xpBonus: Int
) {
    val fraction: Float
        get() = if (target <= 0) 0f else (progress.toFloat() / target).coerceIn(0f, 1f)
}

@Immutable
data class DayActivityLog(
    val dateIso: String,
    val xpEarned: Int = 0,
    val studyMinutes: Int = 0,
    val lifeTasksDone: Int = 0,
    val focusQuality: Int = 0, // 0..100
    val energyLevel: Int = 0   // 1..5
)

@Immutable
data class MultiplierBreakdown(
    val streakMultiplier: Float,
    val balanceMultiplier: Float,
    val focusMultiplier: Float,
    val skillBonus: Float,
    val globalMultiplier: Float
)

@Immutable
data class DiagnosticIssue(
    val id: String,
    val area: String,
    val detail: String,
    val recommendedQuestTitle: String,
    val targetStat: StatType,
    val category: QuestCategory
)

@Immutable
data class SystemState(
    val playerName: String = "PLAYER",
    val totalXp: Int = 0,
    val skillPoints: Int = 0,
    val streakDays: Int = 0,
    val streakFreezeAvailable: Boolean = true,
    val lastActiveDate: String = "",
    val todayEnergyMood: Int = 0, // 1..5
    val focusSessionsCompleted: Int = 0,
    val totalStudyMinutes: Int = 0,
    val stats: Map<StatType, StatState> = StatType.entries.associateWith { StatState(it) },
    val quests: List<QuestItem> = emptyList(),
    val subjects: List<StudySubject> = emptyList(),
    val flashcards: List<RecallCard> = emptyList(),
    val habits: List<HabitItem> = emptyList(),
    val skillNodes: List<SkillNode> = emptyList(),
    val achievements: List<AchievementItem> = emptyList(),
    val logs: List<DayActivityLog> = emptyList(),
    val settings: com.system.arise.theme.SystemVisualConfig = com.system.arise.theme.SystemVisualConfig()
) {
    val level: Int
        get() = (totalXp / 250) + 1

    val xpIntoLevel: Int
        get() = totalXp % 250

    val xpForNextLevel: Int
        get() = 250

    val levelFraction: Float
        get() = (xpIntoLevel.toFloat() / xpForNextLevel).coerceIn(0f, 1f)

    val rankScore: Int
        get() {
            val consistencyBonus = (streakDays * 25).coerceAtMost(1500)
            val balanceScore = stats.values.minOfOrNull { it.xp } ?: 0
            return totalXp + consistencyBonus + balanceScore / 2
        }

    val rank: RankTier
        get() = RankTier.forScore(rankScore)

    val nextRank: RankTier?
        get() = RankTier.nextAfter(rank)
}

sealed interface ActiveModal {
    data object RankConstellation : ActiveModal
    data object MultiplierBreakdown : ActiveModal
    data object Achievements : ActiveModal
    data object SkillTree : ActiveModal
    data object CreateQuest : ActiveModal
    data class AddSubject(val dummy: Boolean = false) : ActiveModal
    data class AddFlashcard(val subjectId: String) : ActiveModal
    data class AddHabit(val defaultBlock: RoutineBlock = RoutineBlock.MORNING) : ActiveModal
    data object ExportJson : ActiveModal
    data object ImportJson : ActiveModal
    data object ConfirmReset : ActiveModal
    data class StatDetail(val stat: StatType) : ActiveModal
    data object FocusFullscreen : ActiveModal
}
