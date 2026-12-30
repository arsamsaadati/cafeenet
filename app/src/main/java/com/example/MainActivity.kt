package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.data.model.ThemeMode
import com.example.ui.navigation.KafinetNavHost
import com.example.ui.theme.KafinetArsamTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or ViewModel creation
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val session by mainViewModel.sessionState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (session.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            KafinetArsamTheme(
                darkTheme = isDarkTheme,
                easyMode = session.easyModeEnabled,
            ) {
                KafinetNavHost(
                    mainViewModel = mainViewModel,
                    isDarkTheme = isDarkTheme,
                )
            }
        }
    }
}
