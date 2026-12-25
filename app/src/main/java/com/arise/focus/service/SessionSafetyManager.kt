package com.arise.focus.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.ContextCompat

data class BatterySnapshot(
    val percent: Int,
    val isCharging: Boolean
) {
    val isCriticalLow: Boolean get() = !isCharging && percent in 1..10
    val isWarningLow: Boolean get() = !isCharging && percent in 11..15
}

enum class PenaltyCause(val label: String, val detail: String) {
    DEVICE_REBOOT(
        label = "DEVICE RESTARTED",
        detail = "Your device rebooted while a focus lock was active."
    ),
    FORCE_RESTART(
        label = "FORCE RESTART DETECTED",
        detail = "The app was force-closed or terminated during an active session."
    )
}

data class PenaltyEvent(
    val cause: PenaltyCause,
    val minutesDeducted: Int,
    val previousStreak: Int,
    val totalPenalties: Int
)

object SessionSafetyManager {
    private const val PREFS_NAME = "arise_focus_prefs"
    private const val KEY_SESSION_ACTIVE = "safety_session_active"
    private const val KEY_SESSION_MODE = "safety_session_mode"
    private const val KEY_SESSION_START_WALL_MS = "safety_session_start_wall_ms"
    private const val KEY_SESSION_ELAPSED_MS = "safety_session_elapsed_ms"
    private const val KEY_SESSION_BOOT_COUNT = "safety_session_boot_count"
    private const val KEY_PENALTY_COUNT = "safety_penalty_count"

    // Shared progress keys used by FocusBlockPrefs
    private const val KEY_TOTAL_FOCUS_MINUTES = "total_focus_minutes"
    private const val KEY_STREAK_DAYS = "streak_days"
    private const val KEY_PLAYER_LEVEL = "player_level"
    private const val KEY_FOCUS_ACTIVE = "is_active"

    const val PENALTY_MINUTES_DEDUCTION = 30
    const val LOW_BATTERY_EXIT_THRESHOLD = 10
    const val LOW_BATTERY_WARN_THRESHOLD = 15

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun readBootCount(context: Context): Int = try {
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
    } catch (_: Exception) {
        -1
    }

    fun markSessionStarted(context: Context, mode: String) {
        prefs(context).edit()
            .putBoolean(KEY_SESSION_ACTIVE, true)
            .putString(KEY_SESSION_MODE, mode)
            .putLong(KEY_SESSION_START_WALL_MS, System.currentTimeMillis())
            .putLong(KEY_SESSION_ELAPSED_MS, SystemClock.elapsedRealtime())
            .putInt(KEY_SESSION_BOOT_COUNT, readBootCount(context))
            .apply()
    }

    fun markSessionEndedCleanly(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_SESSION_ACTIVE, false)
            .remove(KEY_SESSION_MODE)
            .remove(KEY_SESSION_START_WALL_MS)
            .remove(KEY_SESSION_ELAPSED_MS)
            .remove(KEY_SESSION_BOOT_COUNT)
            .apply()
    }

    fun checkAndApplyInterruptedPenalty(context: Context): PenaltyEvent? {
        val sp = prefs(context)
        if (!sp.getBoolean(KEY_SESSION_ACTIVE, false)) return null

        val savedBoot = sp.getInt(KEY_SESSION_BOOT_COUNT, -1)
        val savedElapsed = sp.getLong(KEY_SESSION_ELAPSED_MS, 0L)
        val currentBoot = readBootCount(context)
        val currentElapsed = SystemClock.elapsedRealtime()

        val wasRebooted = (savedBoot != -1 && currentBoot != -1 && currentBoot != savedBoot) ||
            (savedElapsed > 0L && currentElapsed < savedElapsed)

        val cause = if (wasRebooted) PenaltyCause.DEVICE_REBOOT else PenaltyCause.FORCE_RESTART

        val prevMinutes = sp.getInt(KEY_TOTAL_FOCUS_MINUTES, 0)
        val newMinutes = (prevMinutes - PENALTY_MINUTES_DEDUCTION).coerceAtLeast(0)
        val actualDeducted = prevMinutes - newMinutes
        val prevStreak = sp.getInt(KEY_STREAK_DAYS, 0)
        val newPenaltyCount = sp.getInt(KEY_PENALTY_COUNT, 0) + 1

        sp.edit()
            .putBoolean(KEY_SESSION_ACTIVE, false)
            .remove(KEY_SESSION_MODE)
            .remove(KEY_SESSION_START_WALL_MS)
            .remove(KEY_SESSION_ELAPSED_MS)
            .remove(KEY_SESSION_BOOT_COUNT)
            .putInt(KEY_TOTAL_FOCUS_MINUTES, newMinutes)
            .putInt(KEY_STREAK_DAYS, 0)
            .putInt(KEY_PLAYER_LEVEL, 1 + (newMinutes / 60))
            .putBoolean(KEY_FOCUS_ACTIVE, false)
            .putInt(KEY_PENALTY_COUNT, newPenaltyCount)
            .apply()

        return PenaltyEvent(
            cause = cause,
            minutesDeducted = actualDeducted,
            previousStreak = prevStreak,
            totalPenalties = newPenaltyCount
        )
    }

    fun getPenaltyCount(context: Context): Int =
        prefs(context).getInt(KEY_PENALTY_COUNT, 0)

    fun readBatterySnapshot(context: Context): BatterySnapshot {
        val intent = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Exception) {
            null
        }
        return parseBatteryIntent(intent)
    }

    fun parseBatteryIntent(intent: Intent?): BatterySnapshot {
        if (intent == null) return BatterySnapshot(percent = 100, isCharging = false)
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return BatterySnapshot(percent = percent, isCharging = charging)
    }

    fun registerBatteryReceiver(
        context: Context,
        onUpdate: (BatterySnapshot) -> Unit
    ): BroadcastReceiver {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                onUpdate(parseBatteryIntent(intent))
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        return receiver
    }
}
