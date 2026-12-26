package com.arise.focus.service

import android.content.Context
import kotlin.random.Random

data class DungeonQuest(
    val id: String,
    val title: String,
    val rankSymbol: String,
    val rankName: String,
    val targetMinutes: Int,
    val progressMinutes: Int,
    val deadlineMillis: Long,
    val penaltyMinutes: Int,
    val rewardBonusMinutes: Int
) {
    val isComplete: Boolean get() = progressMinutes >= targetMinutes
    val remainingMillis: Long get() = (deadlineMillis - System.currentTimeMillis()).coerceAtLeast(0L)
    val isExpired: Boolean get() = System.currentTimeMillis() > deadlineMillis && !isComplete
    val progressFraction: Float get() = if (targetMinutes > 0) (progressMinutes.toFloat() / targetMinutes).coerceIn(0f, 1f) else 0f
}

sealed interface DungeonOutcome {
    data class Cleared(val quest: DungeonQuest) : DungeonOutcome
    data class Expired(val quest: DungeonQuest, val actualDeducted: Int, val previousStreak: Int) : DungeonOutcome
}

private data class QuestTemplate(
    val title: String,
    val rankSymbol: String,
    val rankName: String,
    val targetMinutes: Int,
    val windowHours: Int,
    val penaltyMinutes: Int,
    val rewardBonusMinutes: Int
)

object DungeonQuestManager {
    private const val PREF_NAME = "arise_focus_prefs"
    private const val KEY_ACTIVE = "dq_active"
    private const val KEY_ID = "dq_id"
    private const val KEY_TITLE = "dq_title"
    private const val KEY_SYMBOL = "dq_symbol"
    private const val KEY_RANK = "dq_rank"
    private const val KEY_TARGET = "dq_target"
    private const val KEY_PROGRESS = "dq_progress"
    private const val KEY_DEADLINE = "dq_deadline"
    private const val KEY_PENALTY = "dq_penalty"
    private const val KEY_REWARD = "dq_reward"
    private const val KEY_NEXT_SPAWN = "dq_next_spawn"

    // Shared progress keys used by FocusBlockPrefs
    private const val KEY_TOTAL_MINS = "total_focus_minutes"
    private const val KEY_LEVEL = "player_level"
    private const val KEY_STREAK = "streak_days"
    private const val KEY_PENALTY_COUNT = "safety_penalty_count"

    private val templates = listOf(
        QuestTemplate("GOBLIN GATE", "Ε", "E-RANK", 15, 2, 15, 10),
        QuestTemplate("SHADOW CRYPT", "Δ", "D-RANK", 25, 3, 20, 15),
        QuestTemplate("FROZEN LAIR", "Γ", "C-RANK", 35, 4, 25, 20),
        QuestTemplate("IRON CITADEL", "Β", "B-RANK", 45, 5, 35, 30),
        QuestTemplate("ABYSSAL RIFT", "Α", "A-RANK", 60, 6, 45, 40),
        QuestTemplate("MONARCH'S TRIAL", "Σ", "S-RANK", 90, 8, 60, 60)
    )

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getActiveQuest(context: Context): DungeonQuest? {
        val sp = prefs(context)
        if (!sp.getBoolean(KEY_ACTIVE, false)) return null
        return DungeonQuest(
            id = sp.getString(KEY_ID, "") ?: "",
            title = sp.getString(KEY_TITLE, "DUNGEON GATE") ?: "DUNGEON GATE",
            rankSymbol = sp.getString(KEY_SYMBOL, "Ε") ?: "Ε",
            rankName = sp.getString(KEY_RANK, "E-RANK") ?: "E-RANK",
            targetMinutes = sp.getInt(KEY_TARGET, 15),
            progressMinutes = sp.getInt(KEY_PROGRESS, 0),
            deadlineMillis = sp.getLong(KEY_DEADLINE, 0L),
            penaltyMinutes = sp.getInt(KEY_PENALTY, 15),
            rewardBonusMinutes = sp.getInt(KEY_REWARD, 10)
        )
    }

    private fun saveQuest(context: Context, quest: DungeonQuest) {
        prefs(context).edit()
            .putBoolean(KEY_ACTIVE, true)
            .putString(KEY_ID, quest.id)
            .putString(KEY_TITLE, quest.title)
            .putString(KEY_SYMBOL, quest.rankSymbol)
            .putString(KEY_RANK, quest.rankName)
            .putInt(KEY_TARGET, quest.targetMinutes)
            .putInt(KEY_PROGRESS, quest.progressMinutes)
            .putLong(KEY_DEADLINE, quest.deadlineMillis)
            .putInt(KEY_PENALTY, quest.penaltyMinutes)
            .putInt(KEY_REWARD, quest.rewardBonusMinutes)
            .apply()
    }

    private fun clearQuestAndScheduleNext(context: Context, minHours: Int = 2, maxHours: Int = 6) {
        val delayMs = Random.nextInt(minHours, maxHours + 1) * 3_600_000L
        prefs(context).edit()
            .putBoolean(KEY_ACTIVE, false)
            .putLong(KEY_NEXT_SPAWN, System.currentTimeMillis() + delayMs)
            .apply()
    }

    fun spawnRandomQuest(context: Context, totalMinutes: Int): DungeonQuest {
        // Choose rank around player's progression (occasionally +1 tier for thrill)
        val baseIdx = when {
            totalMinutes < 120 -> 0
            totalMinutes < 300 -> 1
            totalMinutes < 720 -> 2
            totalMinutes < 1500 -> 3
            totalMinutes < 3000 -> 4
            else -> 5
        }
        val roll = Random.nextFloat()
        val chosenIdx = when {
            roll < 0.65f -> baseIdx
            roll < 0.90f -> (baseIdx + 1).coerceAtMost(templates.lastIndex)
            else -> (baseIdx - 1).coerceAtLeast(0)
        }
        val t = templates[chosenIdx]
        val quest = DungeonQuest(
            id = "dq_${System.currentTimeMillis()}",
            title = t.title,
            rankSymbol = t.rankSymbol,
            rankName = t.rankName,
            targetMinutes = t.targetMinutes,
            progressMinutes = 0,
            deadlineMillis = System.currentTimeMillis() + (t.windowHours * 3_600_000L),
            penaltyMinutes = t.penaltyMinutes,
            rewardBonusMinutes = t.rewardBonusMinutes
        )
        saveQuest(context, quest)
        return quest
    }

    /**
     * Checks expiration first (applying penalty if missed), otherwise randomly
     * spawns a new Dungeon Gate when cooldown has elapsed.
     */
    fun checkAndTick(context: Context, totalMinutes: Int): Pair<DungeonQuest?, DungeonOutcome?> {
        val current = getActiveQuest(context)
        if (current != null) {
            if (current.isExpired) {
                val sp = prefs(context)
                val prevMins = sp.getInt(KEY_TOTAL_MINS, 0)
                val newMins = (prevMins - current.penaltyMinutes).coerceAtLeast(0)
                val deducted = prevMins - newMins
                val prevStreak = sp.getInt(KEY_STREAK, 0)
                val newPenalties = sp.getInt(KEY_PENALTY_COUNT, 0) + 1
                sp.edit()
                    .putInt(KEY_TOTAL_MINS, newMins)
                    .putInt(KEY_LEVEL, 1 + (newMins / 60))
                    .putInt(KEY_STREAK, 0)
                    .putInt(KEY_PENALTY_COUNT, newPenalties)
                    .apply()
                clearQuestAndScheduleNext(context, minHours = 3, maxHours = 7)
                return null to DungeonOutcome.Expired(current, deducted, prevStreak)
            }
            return current to null
        }

        val sp = prefs(context)
        val nextSpawn = sp.getLong(KEY_NEXT_SPAWN, 0L)
        val now = System.currentTimeMillis()
        if (nextSpawn == 0L || now >= nextSpawn) {
            // 65% chance to materialize a random Dungeon Gate on launch / check
            if (Random.nextFloat() < 0.65f) {
                val spawned = spawnRandomQuest(context, totalMinutes)
                return spawned to null
            } else {
                // Retry in 45–90 minutes
                val retryMs = Random.nextInt(45, 91) * 60_000L
                sp.edit().putLong(KEY_NEXT_SPAWN, now + retryMs).apply()
            }
        }
        return null to null
    }

    /** Records completed focus minutes toward an active Dungeon Gate. */
    fun addProgress(context: Context, minutesEarned: Int): Pair<DungeonQuest?, DungeonOutcome?> {
        if (minutesEarned <= 0) return getActiveQuest(context) to null
        val current = getActiveQuest(context) ?: return null to null
        if (current.isExpired) {
            return checkAndTick(context, prefs(context).getInt(KEY_TOTAL_MINS, 0))
        }
        val updated = current.copy(progressMinutes = current.progressMinutes + minutesEarned)
        if (updated.isComplete) {
            val sp = prefs(context)
            val newMins = sp.getInt(KEY_TOTAL_MINS, 0) + updated.rewardBonusMinutes
            sp.edit()
                .putInt(KEY_TOTAL_MINS, newMins)
                .putInt(KEY_LEVEL, 1 + (newMins / 60))
                .apply()
            clearQuestAndScheduleNext(context, minHours = 2, maxHours = 5)
            return null to DungeonOutcome.Cleared(updated)
        }
        saveQuest(context, updated)
        return updated to null
    }

    fun formatRemaining(millis: Long): String {
        val totalSec = (millis / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }
}
