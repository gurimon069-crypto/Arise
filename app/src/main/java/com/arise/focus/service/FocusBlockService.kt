package com.arise.focus.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.arise.focus.MainActivity

object FocusBlockPrefs {
    private const val PREF_NAME = "arise_focus_prefs"
    private const val KEY_ACTIVE = "is_active"
    private const val KEY_PACKAGES = "blocked_packages"

    fun setActive(context: Context, active: Boolean, packages: Set<String>) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ACTIVE, active)
            .putStringSet(KEY_PACKAGES, packages)
            .apply()
    }

    fun isActive(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ACTIVE, false)

    fun blockedPackages(context: Context): Set<String> =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_PACKAGES, emptySet()) ?: emptySet()
}

class FocusBlockService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (!FocusBlockPrefs.isActive(this)) return

        val foregroundPkg = event.packageName?.toString() ?: return
        if (foregroundPkg == packageName) return

        val blocked = FocusBlockPrefs.blockedPackages(this)
        if (blocked.contains(foregroundPkg)) {
            val appName = try {
                val info = packageManager.getApplicationInfo(foregroundPkg, 0)
                packageManager.getApplicationLabel(info).toString()
            } catch (_: Exception) {
                foregroundPkg
            }

            try {
                val intent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra(MainActivity.EXTRA_PENALTY_APP, appName)
                }
                startActivity(intent)
            } catch (_: Exception) {
                // Safe guard against background launch restrictions
            }
        }
    }

    override fun onInterrupt() {
        // No active streams to clean up
    }
}
