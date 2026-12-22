package com.system.arise.data

import android.content.Context
import com.system.arise.theme.SystemVisualConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

class SystemRepository(context: Context) {
    private val prefs = context.getSharedPreferences("system_arise_store", Context.MODE_PRIVATE)
    private val key = "state_json_v1"

    private val _state = MutableStateFlow(loadInitial())
    val state: StateFlow<SystemState> = _state.asStateFlow()

    private fun loadInitial(): SystemState {
        val raw = prefs.getString(key, null)
        return if (raw.isNullOrBlank()) {
            SeedData.initialState().also { persist(it) }
        } else {
            runCatching { decodeState(raw) }
                .getOrElse { SeedData.initialState() }
                .let { checkDayRollover(it) }
        }
    }

    private fun persist(value: SystemState) {
        prefs.edit().putString(key, encodeState(value)).apply()
    }

    private fun update(transform: (SystemState) -> SystemState) {
        val updated = refreshAchievements(transform(_state.value))
        _state.value = updated
        persist(updated)
    }

    private fun checkDayRollover(current: SystemState): SystemState {
        val today = LocalDate.now().toString()
        if (current.lastActiveDate == today) return current
        val prevDate = runCatching { LocalDate.parse(current.lastActiveDate) }.getOrNull()
        val missedDays = if (prevDate != null) {
            java.time.temporal.ChronoUnit.DAYS.between(prevDate, LocalDate.now())
        } else 1L

        val dailyCompletedYesterday = current.quests.filter { it.isDailyCore }.all { it.completed }
        val newStreak = when {
            missedDays == 1L && dailyCompletedYesterday -> current.streakDays + 1
            missedDays > 1L && current.streakFreezeAvailable -> current.streakDays
            else -> if (missedDays <= 1L) current.streakDays else 0
        }
        val freezeLeft = if (missedDays > 1L && current.streakFreezeAvailable) false else current.streakFreezeAvailable

        val resetHabits = current.habits.map { habit ->
            if (!habit.completedToday) {
                habit.copy(streak = 0, skippedCount = habit.skippedCount + 1, completedToday = false)
            } else {
                habit.copy(completedToday = false)
            }
        }
        val resetDailyQuests = current.quests.map { q ->
            if (q.isDailyCore) q.copy(currentProgress = 0f, completed = false) else q
        }
        return current.copy(
            lastActiveDate = today,
            streakDays = newStreak,
            streakFreezeAvailable = freezeLeft,
            habits = resetHabits,
            quests = resetDailyQuests,
            todayEnergyMood = 0
        )
    }

    fun calculateMultipliers(s: SystemState = _state.value): MultiplierBreakdown {
        val streakMult = (1.0f + (s.streakDays.coerceAtMost(30) * 0.02f))
        val statXps = s.stats.values.map { it.xp }
        val maxStat = (statXps.maxOrNull() ?: 0).toFloat()
        val minStat = (statXps.minOrNull() ?: 0).toFloat()
        val balanceMult = if (maxStat <= 0f) 1.0f else 1.0f + ((minStat / maxStat) * 0.15f)
        val focusMult = 1.0f + (s.focusSessionsCompleted.coerceAtMost(20) * 0.01f)
        val skillBonus = s.skillNodes.count { it.unlocked } * 0.05f
        val global = (streakMult * balanceMult * focusMult + skillBonus).coerceAtMost(2.5f)
        return MultiplierBreakdown(streakMult, balanceMult, focusMult, skillBonus, global)
    }

    fun computeDiagnostics(s: SystemState = _state.value): List<DiagnosticIssue> {
        val issues = mutableListOf<DiagnosticIssue>()
        val weakestTwo = s.stats.values.sortedBy { it.xp }.take(2)
        weakestTwo.forEach { stat ->
            issues.add(
                DiagnosticIssue(
                    id = "diag_stat_${stat.type.code}",
                    area = "LOWEST ATTRIBUTE: [${stat.type.code}]",
                    detail = "${stat.type.label} sits at Lv.${stat.level} (${stat.xp} XP).",
                    recommendedQuestTitle = "Recovery: Boost ${stat.type.label}",
                    targetStat = stat.type,
                    category = if (stat.type == StatType.INT || stat.type == StatType.FOC) QuestCategory.STUDY else QuestCategory.LIFE
                )
            )
        }
        val skippedHabit = s.habits.maxByOrNull { it.skippedCount }
        if (skippedHabit != null && skippedHabit.skippedCount > 0) {
            issues.add(
                DiagnosticIssue(
                    id = "diag_habit_${skippedHabit.id}",
                    area = "FREQUENTLY SKIPPED HABIT",
                    detail = "${skippedHabit.title} skipped ${skippedHabit.skippedCount} times.",
                    recommendedQuestTitle = "Habit Reset: ${skippedHabit.title}",
                    targetStat = skippedHabit.targetStat,
                    category = QuestCategory.LIFE
                )
            )
        }
        val underStudied = s.subjects.minByOrNull { it.hoursLogged }
        if (underStudied != null) {
            issues.add(
                DiagnosticIssue(
                    id = "diag_sub_${underStudied.id}",
                    area = "UNDER-STUDIED SUBJECT",
                    detail = "${underStudied.name} (${String.format("%.1f", underStudied.hoursLogged)}h logged).",
                    recommendedQuestTitle = "Sprint: ${underStudied.name}",
                    targetStat = StatType.INT,
                    category = QuestCategory.STUDY
                )
            )
        }
        return issues
    }

    private fun grantXp(
        state: SystemState,
        baseXp: Int,
        primary: StatType,
        secondary: StatType? = null,
        studyMinutesAdd: Int = 0,
        lifeTaskAdd: Int = 0,
        focusQuality: Int = 0
    ): SystemState {
        val mult = calculateMultipliers(state).globalMultiplier
        val finalXp = (baseXp * mult).toInt().coerceAtLeast(1)
        val oldLevel = state.level
        val newTotal = state.totalXp + finalXp
        val newLevel = (newTotal / 250) + 1
        val earnedSkillPoints = (newLevel - oldLevel).coerceAtLeast(0)

        val updatedStats = state.stats.toMutableMap()
        updatedStats[primary]?.let {
            updatedStats[primary] = it.copy(xp = it.xp + finalXp, weeklyDelta = it.weeklyDelta + finalXp)
        }
        if (secondary != null) {
            val secXp = (finalXp * 0.45f).toInt().coerceAtLeast(1)
            updatedStats[secondary]?.let {
                updatedStats[secondary] = it.copy(xp = it.xp + secXp, weeklyDelta = it.weeklyDelta + secXp)
            }
        }

        val today = LocalDate.now().toString()
        val updatedLogs = state.logs.toMutableList()
        val idx = updatedLogs.indexOfFirst { it.dateIso == today }
        if (idx >= 0) {
            val old = updatedLogs[idx]
            updatedLogs[idx] = old.copy(
                xpEarned = old.xpEarned + finalXp,
                studyMinutes = old.studyMinutes + studyMinutesAdd,
                lifeTasksDone = old.lifeTasksDone + lifeTaskAdd,
                focusQuality = if (focusQuality > 0) ((old.focusQuality + focusQuality) / 2) else old.focusQuality
            )
        } else {
            updatedLogs.add(
                DayActivityLog(
                    dateIso = today,
                    xpEarned = finalXp,
                    studyMinutes = studyMinutesAdd,
                    lifeTasksDone = lifeTaskAdd,
                    focusQuality = focusQuality,
                    energyLevel = state.todayEnergyMood
                )
            )
        }

        return state.copy(
            totalXp = newTotal,
            skillPoints = state.skillPoints + earnedSkillPoints,
            totalStudyMinutes = state.totalStudyMinutes + studyMinutesAdd,
            stats = updatedStats,
            logs = updatedLogs.takeLast(120)
        )
    }

    private fun refreshAchievements(s: SystemState): SystemState {
        val totalReviews = s.flashcards.sumOf { it.reviews }
        val unlockedSkills = s.skillNodes.count { it.unlocked }
        val anyDone = s.quests.any { it.completed } || s.habits.any { it.completedToday }
        val updated = s.achievements.map { ac ->
            val p = when (ac.id) {
                "ac_first" -> if (anyDone) 1 else 0
                "ac_focus5" -> s.focusSessionsCompleted
                "ac_streak7" -> s.streakDays
                "ac_xp1k" -> s.totalXp
                "ac_recall20" -> totalReviews
                "ac_skills3" -> unlockedSkills
                else -> ac.progress
            }
            ac.copy(progress = p.coerceAtMost(ac.target), unlocked = ac.unlocked || p >= ac.target)
        }
        return s.copy(achievements = updated)
    }

    fun toggleQuestComplete(questId: String) = update { s ->
        val q = s.quests.find { it.id == questId } ?: return@update s
        if (q.completed) return@update s
        val quests = s.quests.map {
            if (it.id == questId) it.copy(completed = true, currentProgress = it.targetAmount) else it
        }
        val base = grantXp(
            s.copy(quests = quests),
            baseXp = q.difficulty.xpReward,
            primary = q.targetStat,
            secondary = q.secondaryStat,
            studyMinutesAdd = if (q.category == QuestCategory.STUDY) 25 else 0,
            lifeTaskAdd = if (q.category == QuestCategory.LIFE) 1 else 0
        )
        val newStreak = if (q.isDailyCore && base.streakDays == 0) 1 else base.streakDays
        base.copy(streakDays = newStreak)
    }

    fun addQuest(title: String, desc: String, category: QuestCategory, diff: QuestDifficulty, stat: StatType) = update { s ->
        val item = QuestItem(
            id = "q_${UUID.randomUUID().toString().take(8)}",
            title = title.trim(),
            description = desc.trim().ifEmpty { "Custom system objective." },
            category = category,
            difficulty = diff,
            targetStat = stat,
            currentProgress = 0f,
            targetAmount = 1f,
            unit = "done",
            completed = false,
            isDailyCore = category == QuestCategory.DAILY,
            createdDate = LocalDate.now().toString()
        )
        s.copy(quests = listOf(item) + s.quests)
    }

    fun completeFocusSession(minutes: Int, quality: Int = 90) = update { s ->
        val xp = (minutes * 2).coerceIn(15, 240)
        val updated = grantXp(
            s.copy(focusSessionsCompleted = s.focusSessionsCompleted + 1),
            baseXp = xp,
            primary = StatType.FOC,
            secondary = StatType.INT,
            studyMinutesAdd = minutes,
            focusQuality = quality
        )
        val quests = updated.quests.map {
            if (it.id == "dq_focus" && !it.completed) {
                val p = (it.currentProgress + minutes / 60f).coerceAtMost(it.targetAmount)
                it.copy(currentProgress = p, completed = p >= it.targetAmount)
            } else it
        }
        updated.copy(quests = quests)
    }

    fun toggleHabit(habitId: String) = update { s ->
        val h = s.habits.find { it.id == habitId } ?: return@update s
        if (h.completedToday) return@update s
        val habits = s.habits.map {
            if (it.id == habitId) it.copy(completedToday = true, streak = it.streak + 1) else it
        }
        grantXp(
            s.copy(habits = habits),
            baseXp = h.xpReward,
            primary = h.targetStat,
            secondary = StatType.DIS,
            lifeTaskAdd = 1
        )
    }

    fun addHabit(title: String, domain: String, block: RoutineBlock, stat: StatType) = update { s ->
        val newHabit = HabitItem(
            id = "hb_${UUID.randomUUID().toString().take(8)}",
            title = title.trim(),
            domain = domain.trim().ifEmpty { "Life" },
            routineBlock = block,
            targetStat = stat,
            xpReward = 25
        )
        s.copy(habits = s.habits + newHabit)
    }

    fun setEnergyMood(level: Int) = update { s ->
        val clamped = level.coerceIn(1, 5)
        val today = LocalDate.now().toString()
        val logs = s.logs.toMutableList()
        val idx = logs.indexOfFirst { it.dateIso == today }
        if (idx >= 0) {
            logs[idx] = logs[idx].copy(energyLevel = clamped)
        } else {
            logs.add(DayActivityLog(dateIso = today, energyLevel = clamped))
        }
        s.copy(todayEnergyMood = clamped, logs = logs.takeLast(120))
    }

    fun addSubject(name: String, totalTopics: Int, examDate: String) = update { s ->
        val item = StudySubject(
            id = "sub_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            masteredTopics = 0,
            totalTopics = totalTopics.coerceIn(1, 200),
            examDateIso = examDate.trim()
        )
        s.copy(subjects = s.subjects + item)
    }

    fun advanceSubjectTopic(subjectId: String) = update { s ->
        val sub = s.subjects.find { it.id == subjectId } ?: return@update s
        if (sub.masteredTopics >= sub.totalTopics) return@update s
        val subs = s.subjects.map {
            if (it.id == subjectId) {
                it.copy(
                    masteredTopics = it.masteredTopics + 1,
                    hoursLogged = it.hoursLogged + 0.5f,
                    lastStudiedDate = LocalDate.now().toString()
                )
            } else it
        }
        grantXp(s.copy(subjects = subs), baseXp = 35, primary = StatType.INT, studyMinutesAdd = 30)
    }

    fun addFlashcard(subjectId: String, prompt: String, answer: String) = update { s ->
        val card = RecallCard(
            id = "fc_${UUID.randomUUID().toString().take(8)}",
            subjectId = subjectId,
            prompt = prompt.trim(),
            answer = answer.trim()
        )
        s.copy(flashcards = s.flashcards + card)
    }

    fun reviewFlashcard(cardId: String, rating: String) = update { s ->
        val deltaDays = when (rating) {
            "AGAIN" -> 0
            "HARD" -> 1
            "GOOD" -> 3
            else -> 7
        }
        val xp = when (rating) {
            "AGAIN" -> 5
            "HARD" -> 12
            "GOOD" -> 18
            else -> 24
        }
        val cards = s.flashcards.map {
            if (it.id == cardId) it.copy(intervalDays = deltaDays, reviews = it.reviews + 1, lastRating = rating)
            else it
        }
        grantXp(s.copy(flashcards = cards), baseXp = xp, primary = StatType.INT, studyMinutesAdd = 2)
    }

    fun unlockSkillNode(nodeId: String) = update { s ->
        val node = s.skillNodes.find { it.id == nodeId } ?: return@update s
        if (node.unlocked || s.skillPoints < node.costPoints) return@update s
        val prereqOk = node.requiredNodeId == null || s.skillNodes.any { it.id == node.requiredNodeId && it.unlocked }
        if (!prereqOk) return@update s
        val updated = s.skillNodes.map { if (it.id == nodeId) it.copy(unlocked = true) else it }
        s.copy(skillPoints = s.skillPoints - node.costPoints, skillNodes = updated)
    }

    fun updateSettings(transform: (SystemVisualConfig) -> SystemVisualConfig) = update { s ->
        s.copy(settings = transform(s.settings))
    }

    fun updatePlayerName(name: String) = update { s ->
        s.copy(playerName = name.trim().ifEmpty { "PLAYER" }.uppercase())
    }

    fun resetAllData() {
        val fresh = SeedData.initialState()
        _state.value = fresh
        persist(fresh)
    }

    fun exportJson(): String = encodeState(_state.value)

    fun importJson(raw: String): Result<Unit> = runCatching {
        val parsed = decodeState(raw)
        _state.value = parsed
        persist(parsed)
    }

    private fun encodeState(s: SystemState): String {
        val root = JSONObject()
        root.put("playerName", s.playerName)
        root.put("totalXp", s.totalXp)
        root.put("skillPoints", s.skillPoints)
        root.put("streakDays", s.streakDays)
        root.put("streakFreezeAvailable", s.streakFreezeAvailable)
        root.put("lastActiveDate", s.lastActiveDate)
        root.put("todayEnergyMood", s.todayEnergyMood)
        root.put("focusSessionsCompleted", s.focusSessionsCompleted)
        root.put("totalStudyMinutes", s.totalStudyMinutes)

        val statsArr = JSONArray()
        s.stats.values.forEach { st ->
            statsArr.put(JSONObject().apply {
                put("type", st.type.name)
                put("xp", st.xp)
                put("weeklyDelta", st.weeklyDelta)
                put("previousWeekXp", st.previousWeekXp)
            })
        }
        root.put("stats", statsArr)

        val questsArr = JSONArray()
        s.quests.forEach { q ->
            questsArr.put(JSONObject().apply {
                put("id", q.id)
                put("title", q.title)
                put("description", q.description)
                put("category", q.category.name)
                put("difficulty", q.difficulty.name)
                put("targetStat", q.targetStat.name)
                put("secondaryStat", q.secondaryStat?.name ?: "")
                put("currentProgress", q.currentProgress.toDouble())
                put("targetAmount", q.targetAmount.toDouble())
                put("unit", q.unit)
                put("completed", q.completed)
                put("isDailyCore", q.isDailyCore)
                put("createdDate", q.createdDate)
            })
        }
        root.put("quests", questsArr)

        val subArr = JSONArray()
        s.subjects.forEach { sub ->
            subArr.put(JSONObject().apply {
                put("id", sub.id)
                put("name", sub.name)
                put("masteredTopics", sub.masteredTopics)
                put("totalTopics", sub.totalTopics)
                put("hoursLogged", sub.hoursLogged.toDouble())
                put("examDateIso", sub.examDateIso)
                put("lastStudiedDate", sub.lastStudiedDate)
            })
        }
        root.put("subjects", subArr)

        val fcArr = JSONArray()
        s.flashcards.forEach { fc ->
            fcArr.put(JSONObject().apply {
                put("id", fc.id)
                put("subjectId", fc.subjectId)
                put("prompt", fc.prompt)
                put("answer", fc.answer)
                put("intervalDays", fc.intervalDays)
                put("reviews", fc.reviews)
                put("lastRating", fc.lastRating)
            })
        }
        root.put("flashcards", fcArr)

        val hbArr = JSONArray()
        s.habits.forEach { h ->
            hbArr.put(JSONObject().apply {
                put("id", h.id)
                put("title", h.title)
                put("domain", h.domain)
                put("routineBlock", h.routineBlock.name)
                put("targetStat", h.targetStat.name)
                put("xpReward", h.xpReward)
                put("streak", h.streak)
                put("skippedCount", h.skippedCount)
                put("completedToday", h.completedToday)
            })
        }
        root.put("habits", hbArr)

        val skArr = JSONArray()
        s.skillNodes.forEach { sk ->
            skArr.put(JSONObject().apply {
                put("id", sk.id)
                put("title", sk.title)
                put("description", sk.description)
                put("branch", sk.branch.name)
                put("row", sk.row)
                put("col", sk.col)
                put("costPoints", sk.costPoints)
                put("requiredNodeId", sk.requiredNodeId ?: "")
                put("unlocked", sk.unlocked)
            })
        }
        root.put("skillNodes", skArr)

        val logArr = JSONArray()
        s.logs.forEach { l ->
            logArr.put(JSONObject().apply {
                put("dateIso", l.dateIso)
                put("xpEarned", l.xpEarned)
                put("studyMinutes", l.studyMinutes)
                put("lifeTasksDone", l.lifeTasksDone)
                put("focusQuality", l.focusQuality)
                put("energyLevel", l.energyLevel)
            })
        }
        root.put("logs", logArr)

        root.put("settings", JSONObject().apply {
            put("themeId", s.settings.themeId)
            put("textGlow", s.settings.textGlow.toDouble())
            put("cardGlow", s.settings.cardGlow.toDouble())
            put("cardOpacity", s.settings.cardOpacity.toDouble())
            put("glitchLevel", s.settings.glitchLevel.toDouble())
            put("animSpeed", s.settings.animSpeed.toDouble())
            put("particlesEnabled", s.settings.particlesEnabled)
            put("compactMode", s.settings.compactMode)
            put("hapticsEnabled", s.settings.hapticsEnabled)
            put("showLockedDetails", s.settings.showLockedDetails)
        })
        return root.toString(2)
    }

    private fun decodeState(raw: String): SystemState {
        val root = JSONObject(raw)
        val default = SeedData.initialState()

        val statsMap = default.stats.toMutableMap()
        root.optJSONArray("stats")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val t = runCatching { StatType.valueOf(o.getString("type")) }.getOrNull() ?: continue
                statsMap[t] = StatState(
                    type = t,
                    xp = o.optInt("xp", 0),
                    weeklyDelta = o.optInt("weeklyDelta", 0),
                    previousWeekXp = o.optInt("previousWeekXp", 0)
                )
            }
        }

        val quests = mutableListOf<QuestItem>()
        root.optJSONArray("quests")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val sec = o.optString("secondaryStat", "")
                quests.add(
                    QuestItem(
                        id = o.getString("id"),
                        title = o.getString("title"),
                        description = o.optString("description", ""),
                        category = runCatching { QuestCategory.valueOf(o.getString("category")) }.getOrDefault(QuestCategory.LIFE),
                        difficulty = runCatching { QuestDifficulty.valueOf(o.getString("difficulty")) }.getOrDefault(QuestDifficulty.D),
                        targetStat = runCatching { StatType.valueOf(o.getString("targetStat")) }.getOrDefault(StatType.DIS),
                        secondaryStat = if (sec.isBlank()) null else runCatching { StatType.valueOf(sec) }.getOrNull(),
                        currentProgress = o.optDouble("currentProgress", 0.0).toFloat(),
                        targetAmount = o.optDouble("targetAmount", 1.0).toFloat().coerceAtLeast(0.1f),
                        unit = o.optString("unit", "done"),
                        completed = o.optBoolean("completed", false),
                        isDailyCore = o.optBoolean("isDailyCore", false),
                        createdDate = o.optString("createdDate", "")
                    )
                )
            }
        }

        val subjects = mutableListOf<StudySubject>()
        root.optJSONArray("subjects")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                subjects.add(
                    StudySubject(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        masteredTopics = o.optInt("masteredTopics", 0),
                        totalTopics = o.optInt("totalTopics", 10).coerceAtLeast(1),
                        hoursLogged = o.optDouble("hoursLogged", 0.0).toFloat(),
                        examDateIso = o.optString("examDateIso", ""),
                        lastStudiedDate = o.optString("lastStudiedDate", "")
                    )
                )
            }
        }

        val flashcards = mutableListOf<RecallCard>()
        root.optJSONArray("flashcards")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                flashcards.add(
                    RecallCard(
                        id = o.getString("id"),
                        subjectId = o.optString("subjectId", ""),
                        prompt = o.getString("prompt"),
                        answer = o.getString("answer"),
                        intervalDays = o.optInt("intervalDays", 0),
                        reviews = o.optInt("reviews", 0),
                        lastRating = o.optString("lastRating", "")
                    )
                )
            }
        }

        val habits = mutableListOf<HabitItem>()
        root.optJSONArray("habits")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                habits.add(
                    HabitItem(
                        id = o.getString("id"),
                        title = o.getString("title"),
                        domain = o.optString("domain", "Life"),
                        routineBlock = runCatching { RoutineBlock.valueOf(o.getString("routineBlock")) }.getOrDefault(RoutineBlock.MORNING),
                        targetStat = runCatching { StatType.valueOf(o.getString("targetStat")) }.getOrDefault(StatType.DIS),
                        xpReward = o.optInt("xpReward", 25),
                        streak = o.optInt("streak", 0),
                        skippedCount = o.optInt("skippedCount", 0),
                        completedToday = o.optBoolean("completedToday", false)
                    )
                )
            }
        }

        val skillNodes = mutableListOf<SkillNode>()
        root.optJSONArray("skillNodes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val req = o.optString("requiredNodeId", "")
                skillNodes.add(
                    SkillNode(
                        id = o.getString("id"),
                        title = o.getString("title"),
                        description = o.optString("description", ""),
                        branch = runCatching { StatType.valueOf(o.getString("branch")) }.getOrDefault(StatType.DIS),
                        row = o.optInt("row", 0),
                        col = o.optInt("col", 0),
                        costPoints = o.optInt("costPoints", 1),
                        requiredNodeId = req.ifBlank { null },
                        unlocked = o.optBoolean("unlocked", false)
                    )
                )
            }
        }

        val logs = mutableListOf<DayActivityLog>()
        root.optJSONArray("logs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                logs.add(
                    DayActivityLog(
                        dateIso = o.getString("dateIso"),
                        xpEarned = o.optInt("xpEarned", 0),
                        studyMinutes = o.optInt("studyMinutes", 0),
                        lifeTasksDone = o.optInt("lifeTasksDone", 0),
                        focusQuality = o.optInt("focusQuality", 0),
                        energyLevel = o.optInt("energyLevel", 0)
                    )
                )
            }
        }

        val setObj = root.optJSONObject("settings")
        val settings = if (setObj != null) {
            SystemVisualConfig(
                themeId = setObj.optString("themeId", default.settings.themeId),
                textGlow = setObj.optDouble("textGlow", 0.72).toFloat(),
                cardGlow = setObj.optDouble("cardGlow", 0.80).toFloat(),
                cardOpacity = setObj.optDouble("cardOpacity", 0.88).toFloat(),
                glitchLevel = setObj.optDouble("glitchLevel", 0.25).toFloat(),
                animSpeed = setObj.optDouble("animSpeed", 1.0).toFloat(),
                particlesEnabled = setObj.optBoolean("particlesEnabled", true),
                compactMode = setObj.optBoolean("compactMode", false),
                hapticsEnabled = setObj.optBoolean("hapticsEnabled", true),
                showLockedDetails = setObj.optBoolean("showLockedDetails", false)
            )
        } else default.settings

        return refreshAchievements(
            default.copy(
                playerName = root.optString("playerName", "PLAYER"),
                totalXp = root.optInt("totalXp", 0),
                skillPoints = root.optInt("skillPoints", 1),
                streakDays = root.optInt("streakDays", 0),
                streakFreezeAvailable = root.optBoolean("streakFreezeAvailable", true),
                lastActiveDate = root.optString("lastActiveDate", LocalDate.now().toString()),
                todayEnergyMood = root.optInt("todayEnergyMood", 0),
                focusSessionsCompleted = root.optInt("focusSessionsCompleted", 0),
                totalStudyMinutes = root.optInt("totalStudyMinutes", 0),
                stats = statsMap,
                quests = if (quests.isEmpty()) default.quests else quests,
                subjects = if (subjects.isEmpty()) default.subjects else subjects,
                flashcards = if (flashcards.isEmpty()) default.flashcards else flashcards,
                habits = if (habits.isEmpty()) default.habits else habits,
                skillNodes = if (skillNodes.isEmpty()) default.skillNodes else skillNodes,
                logs = logs,
                settings = settings
            )
        )
    }
}
