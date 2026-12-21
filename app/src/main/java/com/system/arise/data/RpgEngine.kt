package com.system.arise.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object RpgEngine {

    val dateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayKey(): String = LocalDate.now().format(dateFormatter)

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun playerLevel(totalXp: Int): Int = (totalXp / 350) + 1

    fun levelXpCurrent(totalXp: Int): Int = totalXp % 350

    fun levelXpTarget(): Int = 350

    fun rankScore(state: AppState): Int {
        val studyCount = state.quests.count { it.isCompleted && it.category == QuestCategory.STUDY }
        val lifeCount = state.quests.count { it.isCompleted && it.category == QuestCategory.LIFE } +
            state.habits.count { it.completedToday }
        val balanceRatio = if (max(studyCount, lifeCount) == 0) 0.5f
        else min(studyCount, lifeCount).toFloat() / max(studyCount, lifeCount).toFloat()
        val streakBonus = state.streakDays * 45
        val consistencyBonus = (balanceRatio * 400f).roundToInt()
        return state.totalXp + streakBonus + consistencyBonus
    }

    fun currentRank(state: AppState): PlayerRank {
        val score = rankScore(state)
        return PlayerRank.entries.lastOrNull { score >= it.minScore } ?: PlayerRank.E
    }

    fun nextRank(state: AppState): PlayerRank? {
        val curr = currentRank(state)
        val idx = PlayerRank.entries.indexOf(curr)
        return PlayerRank.entries.getOrNull(idx + 1)
    }

    fun multiplierBreakdown(state: AppState): List<MultiplierItem> {
        val streakBonus = (state.streakDays.coerceAtMost(30) * 0.02f)
        val unlockedAchBonus = state.achievements.filter { it.unlocked }.sumOf { it.multiplierBonus.toDouble() }.toFloat()
        val skillBonus = state.skillNodes.count { it.unlocked } * 0.04f
        val studyDone = state.quests.any { it.isCompleted && it.category == QuestCategory.STUDY } ||
            state.dailyLogs.lastOrNull { it.date == todayKey() }?.studyMinutes ?: 0 > 0
        val lifeDone = state.habits.any { it.completedToday } ||
            state.quests.any { it.isCompleted && it.category == QuestCategory.LIFE }
        val balanceBonus = if (studyDone && lifeDone) 0.10f else 0f

        return listOf(
            MultiplierItem("BASE OUTPUT", 1.00f, "Standard System rate"),
            MultiplierItem("STREAK BONUS", streakBonus, "${state.streakDays}d active streak (+0.02x/day)"),
            MultiplierItem("ACHIEVEMENTS", unlockedAchBonus, "${state.achievements.count { it.unlocked }} unlocked badges"),
            MultiplierItem("SKILL CONDUITS", skillBonus, "${state.skillNodes.count { it.unlocked }} active tree nodes"),
            MultiplierItem("STUDY × LIFE SYNC", balanceBonus, if (balanceBonus > 0f) "Balanced day bonus active" else "Complete Study + Life today")
        )
    }

    fun globalMultiplier(state: AppState): Float {
        return multiplierBreakdown(state).sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1.0f)
    }

    fun computeImprovementAreas(state: AppState): List<ImprovementArea> {
        val areas = mutableListOf<ImprovementArea>()

        // 1. Weakest 2 attributes
        val sortedAttrs = state.attributes.sortedBy { it.xp }
        sortedAttrs.take(2).forEachIndexed { idx, stat ->
            val theme = if (idx == 0) CardThemePreset.CRIMSON else CardThemePreset.AMBER
            areas += ImprovementArea(
                id = "attr_${stat.type.name}",
                tag = "[ ${stat.type.tag} ]",
                title = "Low ${stat.type.fullName} (Lv.${stat.level})",
                detail = "${stat.xp} XP logged • Delta ${if (stat.weeklyDelta >= 0) "+" else ""}${stat.weeklyDelta} this week.",
                severityTheme = theme,
                suggestedQuestTitle = when (stat.type) {
                    AttributeType.INT -> "30m Focused Concept Review"
                    AttributeType.VIT -> "25m Walk / Mobility Reset"
                    AttributeType.DIS -> "Finish Daily Core Before 8PM"
                    AttributeType.FOC -> "Zero-Pause 25m Pomodoro Block"
                    AttributeType.CRE -> "Build 1 Small Feature / Sketch"
                    AttributeType.SOC -> "10m Journal + Space Reset"
                },
                suggestedCategory = if (stat.type == AttributeType.INT || stat.type == AttributeType.FOC)
                    QuestCategory.STUDY else QuestCategory.LIFE,
                suggestedAttribute = stat.type,
                suggestedDifficulty = QuestDifficulty.C
            )
        }

        // 2. Most skipped habit
        val skippedHabit = state.habits.maxByOrNull { it.missedCount }
        if (skippedHabit != null && (skippedHabit.missedCount > 0 || !skippedHabit.completedToday)) {
            areas += ImprovementArea(
                id = "habit_${skippedHabit.id}",
                tag = "[ HABIT ]",
                title = "Skipped: ${skippedHabit.title}",
                detail = "${skippedHabit.missedCount} misses tracked • Streak: ${skippedHabit.streak}d.",
                severityTheme = CardThemePreset.AMBER,
                suggestedQuestTitle = "Recover: ${skippedHabit.title}",
                suggestedCategory = QuestCategory.LIFE,
                suggestedAttribute = skippedHabit.category.attribute,
                suggestedDifficulty = QuestDifficulty.D
            )
        }

        // 3. Under-studied subject
        val weakSubject = state.subjects.minByOrNull { it.progress }
        if (weakSubject != null) {
            areas += ImprovementArea(
                id = "subj_${weakSubject.id}",
                tag = "[ STUDY ]",
                title = "Under-Studied: ${weakSubject.code}",
                detail = "${weakSubject.completedTopics}/${weakSubject.totalTopics} topics • Exam in ${weakSubject.daysToExam}d.",
                severityTheme = if (weakSubject.isWeak) CardThemePreset.CRIMSON else CardThemePreset.BLUE,
                suggestedQuestTitle = "Clear 1 Topic in ${weakSubject.name}",
                suggestedCategory = QuestCategory.STUDY,
                suggestedAttribute = AttributeType.INT,
                suggestedDifficulty = QuestDifficulty.B
            )
        }

        // 4. Lowest-energy time block
        val blocks = listOf(
            "Morning" to state.morningEnergy,
            "Afternoon" to state.afternoonEnergy,
            "Night" to state.nightEnergy
        ).filter { it.second > 0 }
        val lowestBlock = blocks.minByOrNull { it.second }
        if (lowestBlock != null) {
            areas += ImprovementArea(
                id = "energy_${lowestBlock.first}",
                tag = "[ ENERGY ]",
                title = "Lowest Energy: ${lowestBlock.first}",
                detail = "Rated ${lowestBlock.second}/5 • Schedule light admin or recovery here.",
                severityTheme = CardThemePreset.MONARCH,
                suggestedQuestTitle = "${lowestBlock.first} Hydration & Reset Check",
                suggestedCategory = QuestCategory.LIFE,
                suggestedAttribute = AttributeType.VIT,
                suggestedDifficulty = QuestDifficulty.E
            )
        }

        return areas
    }

    fun evaluateAchievements(state: AppState): List<Achievement> {
        val totalQuestsDone = state.quests.count { it.isCompleted }
        val studyQuestsDone = state.quests.count { it.isCompleted && it.category == QuestCategory.STUDY }
        val habitsDone = state.habits.count { it.completedToday }
        val focusHours = state.totalFocusMinutes / 60
        val level = playerLevel(state.totalXp)
        val flashcardsReviewed = state.flashcards.sumOf { it.reviewCount }

        return listOf(
            Achievement(
                id = "ach_first_quest",
                title = "AWAKENED PLAYER",
                description = "Complete your first System quest.",
                category = "GENERAL",
                current = totalQuestsDone.coerceAtMost(1),
                target = 1,
                multiplierBonus = 0.05f,
                unlocked = totalQuestsDone >= 1
            ),
            Achievement(
                id = "ach_streak_7",
                title = "IRON DISCIPLINE",
                description = "Maintain a 7-day active streak.",
                category = "DISCIPLINE",
                current = state.streakDays.coerceAtMost(7),
                target = 7,
                multiplierBonus = 0.10f,
                unlocked = state.streakDays >= 7
            ),
            Achievement(
                id = "ach_focus_10",
                title = "DEEP WORK ADEPT",
                description = "Log 10 total hours of uninterrupted focus.",
                category = "STUDY",
                current = focusHours.coerceAtMost(10),
                target = 10,
                multiplierBonus = 0.10f,
                unlocked = focusHours >= 10
            ),
            Achievement(
                id = "ach_study_5",
                title = "ARCHIVIST",
                description = "Complete 5 Study quests.",
                category = "STUDY",
                current = studyQuestsDone.coerceAtMost(5),
                target = 5,
                multiplierBonus = 0.06f,
                unlocked = studyQuestsDone >= 5
            ),
            Achievement(
                id = "ach_recall_20",
                title = "MEMORY VAULT",
                description = "Review 20 active recall flashcards.",
                category = "STUDY",
                current = flashcardsReviewed.coerceAtMost(20),
                target = 20,
                multiplierBonus = 0.08f,
                unlocked = flashcardsReviewed >= 20
            ),
            Achievement(
                id = "ach_life_sync",
                title = "BALANCED VESSEL",
                description = "Complete 3 Daily Life habits in one day.",
                category = "LIFE",
                current = habitsDone.coerceAtMost(3),
                target = 3,
                multiplierBonus = 0.07f,
                unlocked = habitsDone >= 3
            ),
            Achievement(
                id = "ach_lv_10",
                title = "RISING SOVEREIGN",
                description = "Reach Player Level 10.",
                category = "RANK",
                current = level.coerceAtMost(10),
                target = 10,
                multiplierBonus = 0.15f,
                unlocked = level >= 10
            )
        )
    }

    fun ensureDailyRollover(state: AppState): AppState {
        val today = todayKey()
        if (state.lastActiveDate == today) return state

        val yesterday = LocalDate.now().minusDays(1).format(dateFormatter)
        val urgentUnfinished = state.quests.any { it.isUrgentDaily && !it.isCompleted && it.createdDate.isNotBlank() && it.createdDate != today }

        var newStreak = state.streakDays
        var newFreezes = state.streakFreezes
        if (state.lastActiveDate.isNotBlank()) {
            if (state.lastActiveDate == yesterday) {
                if (urgentUnfinished && newFreezes > 0) {
                    newFreezes -= 1
                } else if (urgentUnfinished) {
                    newStreak = 0
                }
            } else if (newFreezes > 0) {
                newFreezes -= 1
            } else {
                newStreak = 0
            }
        }

        val updatedHabits = state.habits.map { habit ->
            if (state.lastActiveDate.isNotBlank() && !habit.completedToday) {
                habit.copy(
                    completedToday = false,
                    streak = 0,
                    missedCount = habit.missedCount + 1
                )
            } else {
                habit.copy(completedToday = false)
            }
        }

        val updatedQuests = state.quests.map { q ->
            if (q.category == QuestCategory.DAILY && q.isUrgentDaily) {
                q.copy(isCompleted = false, currentCount = 0, createdDate = today, completedDate = "")
            } else q
        }

        val updatedLogs = if (state.dailyLogs.none { it.date == today }) {
            (state.dailyLogs + DailyLogEntry(date = today)).takeLast(120)
        } else state.dailyLogs

        return state.copy(
            lastActiveDate = today,
            streakDays = newStreak,
            streakFreezes = newFreezes,
            todayEnergy = 0,
            habits = updatedHabits,
            quests = updatedQuests,
            dailyLogs = updatedLogs
        )
    }

    fun createStarterState(): AppState {
        val today = LocalDate.now()
        val todayStr = today.format(dateFormatter)
        val epochToday = today.toEpochDay()

        val logs = (13 downTo 0).map { offset ->
            val d = today.minusDays(offset.toLong()).format(dateFormatter)
            val wave = ((13 - offset) % 4)
            DailyLogEntry(
                date = d,
                xpEarned = if (offset == 0) 60 else 90 + wave * 55,
                studyMinutes = if (offset == 0) 25 else 35 + wave * 25,
                lifeTasksCompleted = if (offset == 0) 1 else 2 + (offset % 3),
                focusQuality = 62 + wave * 9,
                energyLevel = 2 + (offset % 4),
                questsCompleted = if (offset == 0) 0 else 1 + (offset % 3)
            )
        }

        val base = AppState(
            playerName = "PLAYER",
            totalXp = 1120,
            spendableXp = 480,
            streakDays = 5,
            streakFreezes = 1,
            lastActiveDate = todayStr,
            todayEnergy = 3,
            morningEnergy = 4,
            afternoonEnergy = 3,
            nightEnergy = 2,
            totalFocusMinutes = 240,
            zeroPauseStreak = 3,
            attributes = listOf(
                AttributeStat(AttributeType.INT, xp = 340, prevWeekXp = 210),
                AttributeStat(AttributeType.VIT, xp = 190, prevWeekXp = 175),
                AttributeStat(AttributeType.DIS, xp = 290, prevWeekXp = 180),
                AttributeStat(AttributeType.FOC, xp = 260, prevWeekXp = 195),
                AttributeStat(AttributeType.CRE, xp = 140, prevWeekXp = 145),
                AttributeStat(AttributeType.SOC, xp = 165, prevWeekXp = 120)
            ),
            quests = listOf(
                Quest(
                    id = "q_daily_study",
                    title = "Deep Focus Session (25m+)",
                    description = "Complete one uninterrupted Pomodoro or Deep Work block.",
                    category = QuestCategory.DAILY,
                    difficulty = QuestDifficulty.C,
                    attribute = AttributeType.FOC,
                    xpReward = 120,
                    isUrgentDaily = true,
                    createdDate = todayStr
                ),
                Quest(
                    id = "q_daily_life",
                    title = "Complete 3 Core Habits",
                    description = "Finish three Morning, Afternoon, or Night routine items.",
                    category = QuestCategory.DAILY,
                    difficulty = QuestDifficulty.D,
                    attribute = AttributeType.DIS,
                    xpReward = 90,
                    targetCount = 3,
                    currentCount = 1,
                    isUrgentDaily = true,
                    createdDate = todayStr
                ),
                Quest(
                    id = "q_study_1",
                    title = "Clear 2 Active Recall Cards Sets",
                    description = "Review all due flashcards inside Recall Vault.",
                    category = QuestCategory.STUDY,
                    difficulty = QuestDifficulty.D,
                    attribute = AttributeType.INT,
                    xpReward = 80,
                    createdDate = todayStr
                ),
                Quest(
                    id = "q_life_1",
                    title = "Desk Reset & Finance Check",
                    description = "Clear workspace clutter and log today's expenses.",
                    category = QuestCategory.LIFE,
                    difficulty = QuestDifficulty.E,
                    attribute = AttributeType.SOC,
                    xpReward = 55,
                    createdDate = todayStr
                ),
                Quest(
                    id = "q_boss_1",
                    title = "SOVEREIGN WEEKEND SPRINT",
                    description = "Log 6 hours of deep study and keep a 100% habit streak.",
                    category = QuestCategory.BOSS,
                    difficulty = QuestDifficulty.A,
                    attribute = AttributeType.INT,
                    xpReward = 320,
                    targetCount = 6,
                    currentCount = 2,
                    createdDate = todayStr
                )
            ),
            subjects = listOf(
                StudySubject("sub_dsa", "Algorithms & Data Structures", "CS-301", 8.5f, 24f, 6, 14, 18),
                StudySubject("sub_math", "Linear Algebra & Probability", "MATH-204", 4.0f, 18f, 3, 12, 11),
                StudySubject("sub_sys", "System Design & Architecture", "ENG-410", 6.5f, 15f, 7, 10, 29)
            ),
            flashcards = listOf(
                Flashcard("fc_1", "sub_dsa", "Time complexity of Dijkstra with a binary heap?", "O((V + E) log V)", epochToday, 2, "GOOD"),
                Flashcard("fc_2", "sub_math", "When is an n×n matrix diagonalizable?", "When it has n linearly independent eigenvectors.", epochToday, 1, "HARD"),
                Flashcard("fc_3", "sub_sys", "Core trade-off in the CAP theorem?", "During a network partition (P), choose between Consistency (C) and Availability (A).", epochToday, 3, "EASY"),
                Flashcard("fc_4", "sub_dsa", "Difference between BFS and DFS space complexity?", "BFS holds the widest frontier O(w); DFS holds the deepest path O(h).", epochToday, 0, "")
            ),
            habits = listOf(
                Habit("h_water", "Hydrate 500ml on Wake", LifeCategory.SLEEP, RoutinePeriod.MORNING, streak = 6, completedToday = true, missedCount = 0, xpReward = 20),
                Habit("h_walk", "20m Sunlight Walk / Workout", LifeCategory.HEALTH, RoutinePeriod.MORNING, streak = 2, completedToday = false, missedCount = 2, xpReward = 35),
                Habit("h_plan", "Top-3 Priority Lock-In", LifeCategory.CHORES, RoutinePeriod.AFTERNOON, streak = 4, completedToday = false, missedCount = 1, xpReward = 25),
                Habit("h_skill", "30m Side Project / Coding", LifeCategory.SKILL, RoutinePeriod.AFTERNOON, streak = 1, completedToday = false, missedCount = 3, xpReward = 40),
                Habit("h_journal", "Evening Reflection & Gratitude", LifeCategory.MINDFUL, RoutinePeriod.NIGHT, streak = 3, completedToday = false, missedCount = 1, xpReward = 25),
                Habit("h_budget", "Log Daily Expenses", LifeCategory.FINANCE, RoutinePeriod.NIGHT, streak = 2, completedToday = false, missedCount = 2, xpReward = 20)
            ),
            dailyLogs = logs,
            skillNodes = listOf(
                SkillNode("sn_core", "AWAKENED CORE", "Unlocks the System Conduit grid.", AttributeType.DIS, 0, 0.50f, 0.14f, emptyList(), true, "+4% XP"),
                SkillNode("sn_focus", "TUNNEL VISION", "Increases Focus session XP yield.", AttributeType.FOC, 180, 0.24f, 0.36f, listOf("sn_core"), true, "+4% XP"),
                SkillNode("sn_vital", "IRON VESSEL", "Boosts Vitality habit streak bonus.", AttributeType.VIT, 180, 0.76f, 0.36f, listOf("sn_core"), false, "+4% XP"),
                SkillNode("sn_recall", "PALACE OF MIND", "Enhances active recall mastery.", AttributeType.INT, 240, 0.20f, 0.62f, listOf("sn_focus"), false, "+4% XP"),
                SkillNode("sn_create", "MONARCH CRAFT", "Amplifies coding & project quests.", AttributeType.CRE, 240, 0.50f, 0.58f, listOf("sn_focus", "sn_vital"), false, "+4% XP"),
                SkillNode("sn_calm", "STILL WATERS", "Improves low-energy block recovery.", AttributeType.SOC, 220, 0.80f, 0.62f, listOf("sn_vital"), false, "+4% XP"),
                SkillNode("sn_apex", "SHADOW SOVEREIGN", "Harmonizes Study & Life multipliers.", AttributeType.DIS, 420, 0.50f, 0.84f, listOf("sn_recall", "sn_create", "sn_calm"), false, "+8% XP")
            )
        )

        return base.copy(achievements = evaluateAchievements(base))
    }
}
