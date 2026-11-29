package com.zi.carcassonecompanion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zi.carcassonecompanion.ui.addgamescreen.AddGameScreen
import com.zi.carcassonecompanion.ui.navigation.Screens
import com.zi.carcassonecompanion.ui.shell.tabs.TabsScreen
import com.zi.carcassonecompanion.ui.theme.CarcassoneCompanionTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CarcassoneCompanionTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(innerPadding)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(innerPadding: PaddingValues) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screens.MainTabs.route,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() },
    ) {
        composable(Screens.MainTabs.route) {
            TabsScreen(
                onAddGame = { navController.navigate(Screens.AddGame.route) }
            )
        }
        composable(Screens.AddGame.route) {
            AddGameScreen(
                onDone = { navController.popBackStack(Screens.MainTabs.route, false) }
            )
        }
    }
}