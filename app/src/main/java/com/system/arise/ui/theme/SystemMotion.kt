package com.system.arise.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import com.system.arise.data.AnimSpeed

object SystemMotion {
    /** Crisp anime-UI snap easing (zero bouncy springs). */
    val SnapEase = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

    fun scaledDuration(baseMs: Int, speed: AnimSpeed): Int {
        if (speed == AnimSpeed.OFF) return 0
        return (baseMs * speed.multiplier).toInt().coerceAtLeast(40)
    }

    fun isAnimated(speed: AnimSpeed): Boolean = speed != AnimSpeed.OFF
}
