package com.arise.focus.service

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class TrainingDungeon(
    val id: String,
    val name: String,
    val rankSymbol: String,
    val rankName: String,
    val durationMinutes: Int,
    val completedCount: Int = 0
)

data class JobChangeRequirement(
    val fromRank: String,
    val toRank: String,
    val toSymbol: String,
    val trialTitle: String,
    val requiredFocusMinutes: Int,
    val minJobChangeQuests: Int,
    val trialDurationMinutes: Int
)

object CustomDungeonManager {
    private const val PREF_NAME = "arise_focus_prefs"
    private const val KEY_TRAINING_JSON = "custom_training_dungeons_json"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getAll(context: Context): List<TrainingDungeon> {
        val raw = prefs(context).getString(KEY_TRAINING_JSON, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                TrainingDungeon(
                    id = obj.optString("id", "td_$i"),
                    name = obj.optString("name", "TRAINING"),
                    rankSymbol = obj.optString("symbol", "Ε"),
                    rankName = obj.optString("rank", "E-RANK"),
                    durationMinutes = obj.optInt("mins", 25).coerceIn(5, 180),
                    completedCount = obj.optInt("done", 0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveAll(context: Context, list: List<TrainingDungeon>) {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("name", d.name)
                    put("symbol", d.rankSymbol)
                    put("rank", d.rankName)
                    put("mins", d.durationMinutes)
                    put("done", d.completedCount)
                }
            )
        }
        prefs(context).edit().putString(KEY_TRAINING_JSON, arr.toString()).apply()
    }

    fun addDungeon(
        context: Context,
        name: String,
        rankSymbol: String,
        rankName: String,
        durationMinutes: Int
    ): List<TrainingDungeon> {
        val cleanName = name.trim().ifEmpty { "CUSTOM TRAINING" }.uppercase()
        val updated = getAll(context) + TrainingDungeon(
            id = "td_${System.currentTimeMillis()}",
            name = cleanName,
            rankSymbol = rankSymbol,
            rankName = rankName,
            durationMinutes = durationMinutes.coerceIn(5, 180),
            completedCount = 0
        )
        saveAll(context, updated)
        return updated
    }

    fun deleteDungeon(context: Context, id: String): List<TrainingDungeon> {
        val updated = getAll(context).filterNot { it.id == id }
        saveAll(context, updated)
        return updated
    }

    fun markCompleted(context: Context, id: String): List<TrainingDungeon> {
        val updated = getAll(context).map { d ->
            if (d.id == id) d.copy(completedCount = d.completedCount + 1) else d
        }
        saveAll(context, updated)
        return updated
    }
}

object JobChangeManager {
    private const val PREF_NAME = "arise_focus_prefs"
    private const val KEY_JOB_QUESTS_DONE = "job_change_quests_done"
    private const val KEY_ACTIVE_TRIAL_TARGET = "job_change_active_trial_mins"

    val requirements = listOf(
        JobChangeRequirement("E-RANK", "D-RANK", "Δ", "GATE RUNNER TRIAL", 120, 1, 25),
        JobChangeRequirement("D-RANK", "C-RANK", "Γ", "SHADOW STRIKER TRIAL", 300, 2, 35),
        JobChangeRequirement("C-RANK", "B-RANK", "Β", "DUNGEON BREAKER TRIAL", 720, 3, 45),
        JobChangeRequirement("B-RANK", "A-RANK", "Α", "ELITE HUNTER TRIAL", 1500, 4, 60),
        JobChangeRequirement("A-RANK", "S-RANK", "Σ", "NATIONAL LEVEL TRIAL", 3000, 5, 75),
        JobChangeRequirement("S-RANK", "MONARCH", "Ω", "SHADOW MONARCH TRIAL", 6000, 7, 90)
    )

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getCompletedCount(context: Context): Int =
        prefs(context).getInt(KEY_JOB_QUESTS_DONE, 0)

    fun incrementCompleted(context: Context): Int {
        val next = getCompletedCount(context) + 1
        prefs(context).edit()
            .putInt(KEY_JOB_QUESTS_DONE, next)
            .remove(KEY_ACTIVE_TRIAL_TARGET)
            .apply()
        return next
    }

    fun startTrial(context: Context, trialMinutes: Int) {
        prefs(context).edit().putInt(KEY_ACTIVE_TRIAL_TARGET, trialMinutes).apply()
    }

    fun clearTrial(context: Context) {
        prefs(context).edit().remove(KEY_ACTIVE_TRIAL_TARGET).apply()
    }

    fun isTrialActive(context: Context): Boolean =
        prefs(context).contains(KEY_ACTIVE_TRIAL_TARGET)

    fun getActiveTrialMinutes(context: Context): Int =
        prefs(context).getInt(KEY_ACTIVE_TRIAL_TARGET, 0)

    /** Returns the highest rank label unlocked satisfying BOTH focus minutes AND min job change quests. */
    fun getUnlockedRankLabel(context: Context, totalFocusMinutes: Int): Pair<String, String> {
        val doneJobs = getCompletedCount(context)
        var symbol = "Ε"
        var rank = "E-RANK"
        for (req in requirements) {
            if (totalFocusMinutes >= req.requiredFocusMinutes && doneJobs >= req.minJobChangeQuests) {
                symbol = req.toSymbol
                rank = req.toRank
            } else {
                break
            }
        }
        return symbol to rank
    }

    /** Returns the next mandatory Job Change promotion gate (null if MONARCH reached). */
    fun getNextGate(context: Context, totalFocusMinutes: Int): JobChangeRequirement? {
        val doneJobs = getCompletedCount(context)
        return requirements.firstOrNull { req ->
            totalFocusMinutes < req.requiredFocusMinutes || doneJobs < req.minJobChangeQuests
        }
    }
}
