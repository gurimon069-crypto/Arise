package com.system.arise.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class SystemStorage(context: Context) {

    private val prefs = context.getSharedPreferences("system_arise_prefs", Context.MODE_PRIVATE)
    private val keyState = "app_state_json_v1"

    fun loadState(): AppState {
        val raw = prefs.getString(keyState, null)
        if (raw.isNullOrBlank()) {
            val fresh = RpgEngine.createStarterState()
            saveState(fresh)
            return fresh
        }
        return runCatching { fromJson(raw) }.getOrElse {
            RpgEngine.createStarterState()
        }
    }

    fun saveState(state: AppState) {
        prefs.edit().putString(keyState, toJson(state)).apply()
    }

    fun exportJson(state: AppState): String = toJson(state)

    fun importJson(json: String): Result<AppState> {
        return runCatching {
            val parsed = fromJson(json)
            saveState(parsed)
            parsed
        }
    }

    private fun toJson(state: AppState): String {
        val root = JSONObject()
        root.put("playerName", state.playerName)
        root.put("totalXp", state.totalXp)
        root.put("spendableXp", state.spendableXp)
        root.put("streakDays", state.streakDays)
        root.put("streakFreezes", state.streakFreezes)
        root.put("lastActiveDate", state.lastActiveDate)
        root.put("todayEnergy", state.todayEnergy)
        root.put("morningEnergy", state.morningEnergy)
        root.put("afternoonEnergy", state.afternoonEnergy)
        root.put("nightEnergy", state.nightEnergy)
        root.put("totalFocusMinutes", state.totalFocusMinutes)
        root.put("zeroPauseStreak", state.zeroPauseStreak)

        val attrsArr = JSONArray()
        state.attributes.forEach { a ->
            attrsArr.put(
                JSONObject()
                    .put("type", a.type.name)
                    .put("xp", a.xp)
                    .put("prevWeekXp", a.prevWeekXp)
            )
        }
        root.put("attributes", attrsArr)

        val questsArr = JSONArray()
        state.quests.forEach { q ->
            questsArr.put(
                JSONObject()
                    .put("id", q.id)
                    .put("title", q.title)
                    .put("description", q.description)
                    .put("category", q.category.name)
                    .put("difficulty", q.difficulty.name)
                    .put("attribute", q.attribute.name)
                    .put("xpReward", q.xpReward)
                    .put("targetCount", q.targetCount)
                    .put("currentCount", q.currentCount)
                    .put("isCompleted", q.isCompleted)
                    .put("isUrgentDaily", q.isUrgentDaily)
                    .put("createdDate", q.createdDate)
                    .put("completedDate", q.completedDate)
            )
        }
        root.put("quests", questsArr)

        val subjArr = JSONArray()
        state.subjects.forEach { s ->
            subjArr.put(
                JSONObject()
                    .put("id", s.id)
                    .put("name", s.name)
                    .put("code", s.code)
                    .put("hoursLogged", s.hoursLogged.toDouble())
                    .put("targetHours", s.targetHours.toDouble())
                    .put("completedTopics", s.completedTopics)
                    .put("totalTopics", s.totalTopics)
                    .put("daysToExam", s.daysToExam)
            )
        }
        root.put("subjects", subjArr)

        val fcArr = JSONArray()
        state.flashcards.forEach { f ->
            fcArr.put(
                JSONObject()
                    .put("id", f.id)
                    .put("subjectId", f.subjectId)
                    .put("front", f.front)
                    .put("back", f.back)
                    .put("dueEpochDay", f.dueEpochDay)
                    .put("reviewCount", f.reviewCount)
                    .put("lastRating", f.lastRating)
            )
        }
        root.put("flashcards", fcArr)

        val habitArr = JSONArray()
        state.habits.forEach { h ->
            habitArr.put(
                JSONObject()
                    .put("id", h.id)
                    .put("title", h.title)
                    .put("category", h.category.name)
                    .put("period", h.period.name)
                    .put("streak", h.streak)
                    .put("completedToday", h.completedToday)
                    .put("missedCount", h.missedCount)
                    .put("xpReward", h.xpReward)
            )
        }
        root.put("habits", habitArr)

        val logsArr = JSONArray()
        state.dailyLogs.forEach { l ->
            logsArr.put(
                JSONObject()
                    .put("date", l.date)
                    .put("xpEarned", l.xpEarned)
                    .put("studyMinutes", l.studyMinutes)
                    .put("lifeTasksCompleted", l.lifeTasksCompleted)
                    .put("focusQuality", l.focusQuality)
                    .put("energyLevel", l.energyLevel)
                    .put("questsCompleted", l.questsCompleted)
            )
        }
        root.put("dailyLogs", logsArr)

        val nodesArr = JSONArray()
        state.skillNodes.forEach { n ->
            val pArr = JSONArray()
            n.parentIds.forEach { pArr.put(it) }
            nodesArr.put(
                JSONObject()
                    .put("id", n.id)
                    .put("title", n.title)
                    .put("description", n.description)
                    .put("attribute", n.attribute.name)
                    .put("costXp", n.costXp)
                    .put("x", n.x.toDouble())
                    .put("y", n.y.toDouble())
                    .put("parentIds", pArr)
                    .put("unlocked", n.unlocked)
                    .put("bonusLabel", n.bonusLabel)
            )
        }
        root.put("skillNodes", nodesArr)

        val s = state.settings
        root.put(
            "settings",
            JSONObject()
                .put("themePreset", s.themePreset.name)
                .put("textGlow", s.textGlow.toDouble())
                .put("cardGlow", s.cardGlow.toDouble())
                .put("cardOpacity", s.cardOpacity.toDouble())
                .put("glitchLevel", s.glitchLevel.name)
                .put("animSpeed", s.animSpeed.name)
                .put("particlesEnabled", s.particlesEnabled)
                .put("compactMode", s.compactMode)
                .put("hapticsEnabled", s.hapticsEnabled)
                .put("lockInfoVisible", s.lockInfoVisible)
        )

        return root.toString()
    }

    private fun fromJson(raw: String): AppState {
        val root = JSONObject(raw)
        val attrsArr = root.optJSONArray("attributes") ?: JSONArray()
        val attributes = buildList {
            for (i in 0 until attrsArr.length()) {
                val o = attrsArr.getJSONObject(i)
                add(
                    AttributeStat(
                        type = enumOrDefault(o.optString("type"), AttributeType.INT),
                        xp = o.optInt("xp", 0),
                        prevWeekXp = o.optInt("prevWeekXp", 0)
                    )
                )
            }
        }.ifEmpty { AttributeType.entries.map { AttributeStat(it) } }

        val qArr = root.optJSONArray("quests") ?: JSONArray()
        val quests = buildList {
            for (i in 0 until qArr.length()) {
                val o = qArr.getJSONObject(i)
                add(
                    Quest(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        description = o.optString("description"),
                        category = enumOrDefault(o.optString("category"), QuestCategory.STUDY),
                        difficulty = enumOrDefault(o.optString("difficulty"), QuestDifficulty.D),
                        attribute = enumOrDefault(o.optString("attribute"), AttributeType.INT),
                        xpReward = o.optInt("xpReward", 60),
                        targetCount = o.optInt("targetCount", 1),
                        currentCount = o.optInt("currentCount", 0),
                        isCompleted = o.optBoolean("isCompleted", false),
                        isUrgentDaily = o.optBoolean("isUrgentDaily", false),
                        createdDate = o.optString("createdDate"),
                        completedDate = o.optString("completedDate")
                    )
                )
            }
        }

        val sArr = root.optJSONArray("subjects") ?: JSONArray()
        val subjects = buildList {
            for (i in 0 until sArr.length()) {
                val o = sArr.getJSONObject(i)
                add(
                    StudySubject(
                        id = o.optString("id"),
                        name = o.optString("name"),
                        code = o.optString("code"),
                        hoursLogged = o.optDouble("hoursLogged", 0.0).toFloat(),
                        targetHours = o.optDouble("targetHours", 20.0).toFloat(),
                        completedTopics = o.optInt("completedTopics", 0),
                        totalTopics = o.optInt("totalTopics", 10),
                        daysToExam = o.optInt("daysToExam", 30)
                    )
                )
            }
        }

        val fcArr = root.optJSONArray("flashcards") ?: JSONArray()
        val flashcards = buildList {
            for (i in 0 until fcArr.length()) {
                val o = fcArr.getJSONObject(i)
                add(
                    Flashcard(
                        id = o.optString("id"),
                        subjectId = o.optString("subjectId"),
                        front = o.optString("front"),
                        back = o.optString("back"),
                        dueEpochDay = o.optLong("dueEpochDay", 0L),
                        reviewCount = o.optInt("reviewCount", 0),
                        lastRating = o.optString("lastRating")
                    )
                )
            }
        }

        val hArr = root.optJSONArray("habits") ?: JSONArray()
        val habits = buildList {
            for (i in 0 until hArr.length()) {
                val o = hArr.getJSONObject(i)
                add(
                    Habit(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        category = enumOrDefault(o.optString("category"), LifeCategory.HEALTH),
                        period = enumOrDefault(o.optString("period"), RoutinePeriod.MORNING),
                        streak = o.optInt("streak", 0),
                        completedToday = o.optBoolean("completedToday", false),
                        missedCount = o.optInt("missedCount", 0),
                        xpReward = o.optInt("xpReward", 25)
                    )
                )
            }
        }

        val lArr = root.optJSONArray("dailyLogs") ?: JSONArray()
        val dailyLogs = buildList {
            for (i in 0 until lArr.length()) {
                val o = lArr.getJSONObject(i)
                add(
                    DailyLogEntry(
                        date = o.optString("date"),
                        xpEarned = o.optInt("xpEarned", 0),
                        studyMinutes = o.optInt("studyMinutes", 0),
                        lifeTasksCompleted = o.optInt("lifeTasksCompleted", 0),
                        focusQuality = o.optInt("focusQuality", 0),
                        energyLevel = o.optInt("energyLevel", 0),
                        questsCompleted = o.optInt("questsCompleted", 0)
                    )
                )
            }
        }

        val nArr = root.optJSONArray("skillNodes") ?: JSONArray()
        val skillNodes = buildList {
            for (i in 0 until nArr.length()) {
                val o = nArr.getJSONObject(i)
                val pArr = o.optJSONArray("parentIds") ?: JSONArray()
                val parents = buildList {
                    for (j in 0 until pArr.length()) add(pArr.getString(j))
                }
                add(
                    SkillNode(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        description = o.optString("description"),
                        attribute = enumOrDefault(o.optString("attribute"), AttributeType.DIS),
                        costXp = o.optInt("costXp", 150),
                        x = o.optDouble("x", 0.5).toFloat(),
                        y = o.optDouble("y", 0.5).toFloat(),
                        parentIds = parents,
                        unlocked = o.optBoolean("unlocked", false),
                        bonusLabel = o.optString("bonusLabel", "+4% XP")
                    )
                )
            }
        }

        val so = root.optJSONObject("settings")
        val settings = if (so != null) {
            HudSettings(
                themePreset = enumOrDefault(so.optString("themePreset"), CardThemePreset.BLUE),
                textGlow = so.optDouble("textGlow", 0.85).toFloat().coerceIn(0f, 1.5f),
                cardGlow = so.optDouble("cardGlow", 0.9).toFloat().coerceIn(0f, 1.5f),
                cardOpacity = so.optDouble("cardOpacity", 0.92).toFloat().coerceIn(0.55f, 1.0f),
                glitchLevel = enumOrDefault(so.optString("glitchLevel"), GlitchLevel.NORM),
                animSpeed = enumOrDefault(so.optString("animSpeed"), AnimSpeed.NORM),
                particlesEnabled = so.optBoolean("particlesEnabled", true),
                compactMode = so.optBoolean("compactMode", false),
                hapticsEnabled = so.optBoolean("hapticsEnabled", true),
                lockInfoVisible = so.optBoolean("lockInfoVisible", true)
            )
        } else HudSettings()

        val state = AppState(
            playerName = root.optString("playerName", "PLAYER"),
            totalXp = root.optInt("totalXp", 0),
            spendableXp = root.optInt("spendableXp", 0),
            streakDays = root.optInt("streakDays", 0),
            streakFreezes = root.optInt("streakFreezes", 1),
            lastActiveDate = root.optString("lastActiveDate"),
            todayEnergy = root.optInt("todayEnergy", 0),
            morningEnergy = root.optInt("morningEnergy", 0),
            afternoonEnergy = root.optInt("afternoonEnergy", 0),
            nightEnergy = root.optInt("nightEnergy", 0),
            totalFocusMinutes = root.optInt("totalFocusMinutes", 0),
            zeroPauseStreak = root.optInt("zeroPauseStreak", 0),
            attributes = attributes,
            quests = quests,
            subjects = subjects,
            flashcards = flashcards,
            habits = habits,
            dailyLogs = dailyLogs,
            skillNodes = skillNodes,
            settings = settings
        )
        return state.copy(achievements = RpgEngine.evaluateAchievements(state))
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T {
        if (name.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(name) }.getOrDefault(fallback)
    }
}
