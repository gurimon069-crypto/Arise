package com.arise.focus.service

import android.accessibilityservice.AccessibilityService
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import com.arise.focus.MainActivity
import com.arise.focus.data.InstalledAppInfo

object FocusBlockPrefs {
    private const val PREF_NAME = "arise_focus_prefs"
    private const val KEY_ACTIVE = "is_active"
    private const val KEY_STRICT_LOCK = "strict_lock"
    private const val KEY_SEALED_SET = "sealed_packages"
    private const val KEY_LEVEL = "player_level"
    private const val KEY_QUESTS = "completed_quests"
    private const val KEY_STREAK = "streak_days"
    private const val KEY_TOTAL_MINS = "total_focus_minutes"
    private const val KEY_ONBOARDING_DONE = "onboarding_done"
    private const val KEY_PLAYER_NAME = "player_name"
    private const val KEY_ANIM_SPEED = "animation_speed"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun setActive(context: Context, active: Boolean, packages: Set<String>, strictLock: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_ACTIVE, active)
            .putBoolean(KEY_STRICT_LOCK, strictLock)
            .putStringSet(KEY_SEALED_SET, packages.toSet())
            .apply()
    }

    fun isActive(context: Context): Boolean = prefs(context).getBoolean(KEY_ACTIVE, false)
    fun isStrictLock(context: Context): Boolean = prefs(context).getBoolean(KEY_STRICT_LOCK, true)

    fun saveSealedPackages(context: Context, packages: Set<String>) {
        prefs(context).edit().putStringSet(KEY_SEALED_SET, packages.toSet()).apply()
    }

    fun getSealedPackages(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_SEALED_SET, emptySet())?.toSet() ?: emptySet()

    fun saveProgress(context: Context, level: Int, quests: Int, streak: Int, totalMinutes: Int) {
        prefs(context).edit()
            .putInt(KEY_LEVEL, level)
            .putInt(KEY_QUESTS, quests)
            .putInt(KEY_STREAK, streak)
            .putInt(KEY_TOTAL_MINS, totalMinutes)
            .apply()
    }

    fun getLevel(context: Context): Int = prefs(context).getInt(KEY_LEVEL, 1)
    fun getQuests(context: Context): Int = prefs(context).getInt(KEY_QUESTS, 0)
    fun getStreak(context: Context): Int = prefs(context).getInt(KEY_STREAK, 0)
    fun getTotalMinutes(context: Context): Int = prefs(context).getInt(KEY_TOTAL_MINS, 0)

    fun getAnimSpeed(context: Context): Float = prefs(context).getFloat(KEY_ANIM_SPEED, 1.0f).coerceIn(0.4f, 2.5f)
    fun setAnimSpeed(context: Context, speed: Float) {
        prefs(context).edit().putFloat(KEY_ANIM_SPEED, speed.coerceIn(0.4f, 2.5f)).apply()
    }

    fun isOnboardingDone(context: Context): Boolean = prefs(context).getBoolean(KEY_ONBOARDING_DONE, false)
    fun setOnboardingDone(context: Context, done: Boolean) {
        prefs(context).edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
    }

    fun getPlayerName(context: Context): String = prefs(context).getString(KEY_PLAYER_NAME, "Player") ?: "Player"
    fun setPlayerName(context: Context, name: String) {
        prefs(context).edit().putString(KEY_PLAYER_NAME, name.trim().ifEmpty { "Player" }).apply()
    }

    fun resetProgress(context: Context) {
        prefs(context).edit()
            .putInt(KEY_LEVEL, 1)
            .putInt(KEY_QUESTS, 0)
            .putInt(KEY_STREAK, 0)
            .putInt(KEY_TOTAL_MINS, 0)
            .apply()
    }

    fun isAccessibilityEnabled(context: Context): Boolean {
        return try {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            enabled.contains(context.packageName, ignoreCase = true)
        } catch (_: Exception) {
            false
        }
    }

    fun isDndGranted(context: Context): Boolean {
        return try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.isNotificationPolicyAccessGranted
        } catch (_: Exception) {
            false
        }
    }

    fun loadInstalledApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        return resolved
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val appInfo = info.activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val label = info.loadLabel(pm).toString().ifBlank { pkg }
                InstalledAppInfo(
                    packageName = pkg,
                    label = label,
                    isSystemApp = isSystem
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}

class FocusBlockService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (!FocusBlockPrefs.isActive(this)) return

        val foregroundPkg = event.packageName?.toString() ?: return
        if (foregroundPkg == packageName || foregroundPkg == "com.android.systemui") return

        val strictLock = FocusBlockPrefs.isStrictLock(this)
        val blocked = FocusBlockPrefs.getSealedPackages(this)
        val shouldBlock = blocked.contains(foregroundPkg) || strictLock

        if (shouldBlock) {
            val appName = try {
                val info = packageManager.getApplicationInfo(foregroundPkg, 0)
                packageManager.getApplicationLabel(info).toString()
            } catch (_: Exception) {
                foregroundPkg
            }

            try {
                val intent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra(MainActivity.EXTRA_PENALTY_APP, appName)
                }
                startActivity(intent)
            } catch (_: Exception) {
                // Safe guard against OS background launch restrictions
            }
        }
    }

    override fun onInterrupt() {
        // No active streams to clean up
    }
}
