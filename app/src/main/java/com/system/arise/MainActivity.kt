package com.system.arise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import com.system.arise.ui.SystemApp
import com.system.arise.ui.theme.SystemThemeTokens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = SystemThemeTokens.VoidBlack,
                    surface = SystemThemeTokens.DeepVoid
                )
            ) {
                SystemApp()
            }
        }
    }
}
