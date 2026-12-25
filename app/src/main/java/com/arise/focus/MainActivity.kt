package com.arise.focus

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.arise.focus.ui.screens.AriseFocusScreen
import com.arise.focus.ui.theme.AriseSystemTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val penaltyApp = intent?.getStringExtra(EXTRA_PENALTY_APP)
        setContent {
            AriseSystemTheme {
                AriseFocusScreen(initialPenaltyApp = penaltyApp)
            }
        }
    }

    companion object {
        const val EXTRA_PENALTY_APP = "extra_penalty_app"
    }
}
