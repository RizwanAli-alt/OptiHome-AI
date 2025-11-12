package com.example.optihome.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.example.optihome.ai.presentation.navigation.NavGraph
import com.example.optihome.ai.presentation.ui.themes.*
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        Timber.d("MainActivity created")

        setContent {
            OptiHomeAITheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // Start with login or dashboard based on session
                    val startDestination = if (isUserLoggedIn()) {
                        "dashboard"
                    } else {
                        "login"
                    }

                    NavGraph(
                        navController = navController,
                        startDestination = startDestination
                    )
                }
            }
        }
    }

    /**
     * Check if user is already logged in
     * TODO: Implement proper session management
     */
    private fun isUserLoggedIn(): Boolean {
        val prefs = getSharedPreferences("opti_home_prefs", MODE_PRIVATE)
        return prefs.getBoolean("is_logged_in", false)
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("MainActivity destroyed")
    }
}