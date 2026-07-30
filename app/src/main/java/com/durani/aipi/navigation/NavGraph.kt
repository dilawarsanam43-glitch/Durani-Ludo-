package com.durani.aipi.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.durani.aipi.ui.screens.analytics.AnalyticsScreen
import com.durani.aipi.ui.screens.auth.LoginScreen
import com.durani.aipi.ui.screens.chat.ChatScreen
import com.durani.aipi.ui.screens.dashboard.DashboardScreen
import com.durani.aipi.ui.screens.media.MediaScreen
import com.durani.aipi.ui.screens.schedule.ScheduleScreen
import com.durani.aipi.ui.screens.settings.SettingsScreen
import com.facebook.CallbackManager

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Dashboard : Screen("dashboard")
    data object Chat : Screen("chat")
    data object Media : Screen("media")
    data object Schedule : Screen("schedule")
    data object Analytics : Screen("analytics")
    data object Settings : Screen("settings")
}

@Composable
fun DuraniNavGraph(
    callbackManager: CallbackManager,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Screen.Login.route) {

        composable(Screen.Login.route) {
            LoginScreen(
                callbackManager = callbackManager,
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Chat.route) { ChatScreen() }
        composable(Screen.Media.route) { MediaScreen() }
        composable(Screen.Schedule.route) { ScheduleScreen() }
        composable(Screen.Analytics.route) { AnalyticsScreen() }
        composable(Screen.Settings.route) {
            SettingsScreen(isDarkTheme = isDarkTheme, onToggleTheme = onToggleTheme)
        }
    }
}
