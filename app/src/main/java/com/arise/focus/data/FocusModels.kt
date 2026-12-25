package com.arise.focus.data

enum class SystemMode {
    STANDBY,
    ARISE_ACTIVE,
    PENALTY
}

data class BlockedApp(
    val packageName: String,
    val label: String,
    val category: String,
    val isBlocked: Boolean = true
)

data class FocusUiState(
    val mode: SystemMode = SystemMode.STANDBY,
    val playerLevel: Int = 12,
    val rankLabel: String = "C-RANK",
    val xpProgress: Float = 0.64f,
    val selectedMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val blockedApps: List<BlockedApp> = defaultBlockedApps(),
    val interceptedAppName: String? = null
)

fun defaultBlockedApps(): List<BlockedApp> = listOf(
    BlockedApp("com.instagram.android", "Instagram", "Social"),
    BlockedApp("com.google.android.youtube", "YouTube", "Video"),
    BlockedApp("com.zhiliaoapp.musically", "TikTok", "Short-Form"),
    BlockedApp("com.twitter.android", "X / Twitter", "Social"),
    BlockedApp("com.reddit.frontpage", "Reddit", "Forum")
)
