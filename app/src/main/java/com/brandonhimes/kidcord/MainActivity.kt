package com.brandonhimes.kidcord

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.brandonhimes.kidcord.ui.chat.ChatScreen
import com.brandonhimes.kidcord.ui.navigation.Chat
import com.brandonhimes.kidcord.ui.navigation.Setup
import com.brandonhimes.kidcord.ui.navigation.Splash
import com.brandonhimes.kidcord.ui.setup.SetupScreen
import com.brandonhimes.kidcord.ui.splash.SplashScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KidCordTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    KidCordMain()
                }
            }
        }
    }
}

@Composable
fun KidCordMain() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Splash) {
        composable<Splash> {
            SplashScreen(
                onNavigateToSetup = {
                    navController.navigate(Setup) {
                        popUpTo<Splash> { inclusive = true }
                    }
                },
                onNavigateToChat = {
                    navController.navigate(Chat) {
                        popUpTo<Splash> { inclusive = true }
                    }
                },
            )
        }
        composable<Setup> {
            SetupScreen(
                onSetupComplete = {
                    navController.navigate(Chat) {
                        popUpTo<Setup> { inclusive = true }
                    }
                },
            )
        }
        composable<Chat> {
            ChatScreen()
        }
    }
}

@Composable
fun KidCordTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}
