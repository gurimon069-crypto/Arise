package com.system.arise.data

import java.time.LocalDate

object SeedData {
    fun initialState(todayIso: String = LocalDate.now().toString()): SystemState {
        return SystemState(
            playerName = "PLAYER",
            totalXp = 0,
            skillPoints = 1,
            streakDays = 0,
            streakFreezeAvailable = true,
            lastActiveDate = todayIso,
            stats = StatType.entries.associateWith { StatState(type = it) },
            quests = defaultQuests(todayIso),
            subjects = defaultSubjects(),
            flashcards = defaultFlashcards(),
            habits = defaultHabits(),
            skillNodes = defaultSkillNodes(),
            achievements = defaultAchievements(),
            logs = emptyList()
        )
    }

    fun defaultQuests(todayIso: String): List<QuestItem> = listOf(
        QuestItem(
            id = "dq_focus",
            title = "Deep Focus Session",
            description = "Complete one uninterrupted 25-minute focus sprint.",
            category = QuestCategory.DAILY,
            difficulty = QuestDifficulty.D,
            targetStat = StatType.FOC,
            secondaryStat = StatType.INT,
            currentProgress = 0f,
            targetAmount = 0.5f,
            unit = "h",
            isDailyCore = true,
            createdDate = todayIso
        ),
        QuestItem(
            id = "dq_study",
            title = "Active Recall Review",
            description = "Review flashcards or solve practice problems.",
            category = QuestCategory.STUDY,
            difficulty = QuestDifficulty.E,
            targetStat = StatType.INT,
            currentProgress = 0f,
            targetAmount = 10f,
            unit = "cards",
            isDailyCore = true,
            createdDate = todayIso
        ),
        QuestItem(
            id = "dq_move",
            title = "Physical Conditioning",
            description = "Train, walk briskly, or stretch for 30 minutes.",
            category = QuestCategory.LIFE,
            difficulty = QuestDifficulty.D,
            targetStat = StatType.VIT,
            secondaryStat = StatType.DIS,
            currentProgress = 0f,
            targetAmount = 30f,
            unit = "min",
            isDailyCore = true,
            createdDate = todayIso
        ),
        QuestItem(
            id = "dq_mind",
            title = "Evening Reset & Log",
            description = "Record energy, clear workspace, and plan tomorrow.",
            category = QuestCategory.LIFE,
            difficulty = QuestDifficulty.E,
            targetStat = StatType.SOC,
            currentProgress = 0f,
            targetAmount = 1f,
            unit = "done",
            isDailyCore = true,
            createdDate = todayIso
        ),
        QuestItem(
            id = "bq_week",
            title = "Boss Trial: Unbroken Week",
            description = "Hold a 7-day daily quest streak across Study and Life.",
            category = QuestCategory.BOSS,
            difficulty = QuestDifficulty.S,
            targetStat = StatType.DIS,
            secondaryStat = StatType.FOC,
            currentProgress = 0f,
            targetAmount = 7f,
            unit = "days",
            isDailyCore = false,
            createdDate = todayIso
        )
    )

    fun defaultSubjects(): List<StudySubject> = listOf(
        StudySubject(id = "sub_core", name = "Core Mathematics", masteredTopics = 0, totalTopics = 12, hoursLogged = 0f),
        StudySubject(id = "sub_cs", name = "Algorithms & Code", masteredTopics = 0, totalTopics = 10, hoursLogged = 0f),
        StudySubject(id = "sub_read", name = "Literature & Reading", masteredTopics = 0, totalTopics = 8, hoursLogged = 0f)
    )

    fun defaultFlashcards(): List<RecallCard> = listOf(
        RecallCard(
            id = "fc_1",
            subjectId = "sub_cs",
            prompt = "What is the time complexity of binary search on a sorted array?",
            answer = "O(log n) — each comparison halves the remaining search space."
        ),
        RecallCard(
            id = "fc_2",
            subjectId = "sub_core",
            prompt = "Why does spaced repetition improve long-term recall?",
            answer = "Reviewing right before forgetting strengthens synaptic consolidation and slows decay."
        ),
        RecallCard(
            id = "fc_3",
            subjectId = "sub_read",
            prompt = "State the core principle of Feynman Technique.",
            answer = "Explain a concept in plain language; gaps in explanation expose what to re-study."
        )
    )

    fun defaultHabits(): List<HabitItem> = listOf(
        HabitItem("hb_wake", "Consistent Wake-Up", "Discipline", RoutineBlock.MORNING, StatType.DIS, 25),
        HabitItem("hb_water", "Hydrate (500ml Water)", "Health", RoutineBlock.MORNING, StatType.VIT, 15),
        HabitItem("hb_deep", "Zero-Distraction Sprint", "Study", RoutineBlock.AFTERNOON, StatType.FOC, 35),
        HabitItem("hb_skill", "Build / Craft Practice", "Skill", RoutineBlock.AFTERNOON, StatType.CRE, 30),
        HabitItem("hb_chore", "Clear Desk & Room", "Chores", RoutineBlock.NIGHT, StatType.SOC, 20),
        HabitItem("hb_sleep", "Screens Off Before Sleep", "Sleep", RoutineBlock.NIGHT, StatType.VIT, 25)
    )

    fun defaultSkillNodes(): List<SkillNode> = listOf(
        SkillNode("sk_origin", "AWAKENED CORE", "Unlocks +5% Global XP multiplier.", StatType.DIS, 0, 1, 1, null, false),
        SkillNode("sk_int1", "SHARP RECALL", "+10% XP from flashcards & study subjects.", StatType.INT, 1, 0, 1, "sk_origin", false),
        SkillNode("sk_foc1", "TUNNEL VISION", "+10% XP from completed Focus Timer sprints.", StatType.FOC, 1, 1, 1, "sk_origin", false),
        SkillNode("sk_vit1", "IRON STAMINA", "+10% XP from Health & Vitality habits.", StatType.VIT, 1, 2, 1, "sk_origin", false),
        SkillNode("sk_cre1", "ARCHITECT MIND", "Boosts Creativity quests and skill logs.", StatType.CRE, 2, 0, 2, "sk_int1", false),
        SkillNode("sk_mon1", "MONARCH TEMPO", "Unlocks +10% synergy bonus when Study + Life stay balanced.", StatType.SOC, 2, 1, 2, "sk_foc1", false),
        SkillNode("sk_dis1", "UNYIELDING WILL", "Extra Streak resilience & Boss Trial mastery.", StatType.DIS, 2, 2, 2, "sk_vit1", false)
    )

    fun defaultAchievements(): List<AchievementItem> = listOf(
        AchievementItem("ac_first", "FIRST STEP", "Complete your first quest or habit.", "PROGRESSION", 1, 0, false, 50),
        AchievementItem("ac_focus5", "DEEP DIVER", "Finish 5 Focus Timer sessions.", "STUDY", 5, 0, false, 120),
        AchievementItem("ac_streak7", "IRON ROUTINE", "Reach a 7-day active streak.", "DISCIPLINE", 7, 0, false, 200),
        AchievementItem("ac_xp1k", "RISING HUNTER", "Accumulate 1,000 total XP.", "PROGRESSION", 1000, 0, false, 150),
        AchievementItem("ac_recall20", "MEMORY VAULT", "Review 20 Active Recall flashcards.", "STUDY", 20, 0, false, 140),
        AchievementItem("ac_skills3", "CONDUIT WEAVER", "Unlock 3 nodes in the Skill & Growth Tree.", "PRESTIGE", 3, 0, false, 220)
    )
}
