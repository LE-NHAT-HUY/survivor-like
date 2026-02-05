package com.example.survivor

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Lobby : Screen("lobby")
    object Gameplay : Screen("gameplay/{stageId}") {
        fun createRoute(stageId: Int) = "gameplay/$stageId"
    }
    object Result : Screen("result/{isWin}/{kills}/{gold}/{level}") {
        fun createRoute(isWin: Boolean, kills: Int, gold: Int, level: Int) = 
            "result/$isWin/$kills/$gold/$level"
    }
}

object Wolf : MonsterType(
    hp = 25f,
    speed = PLAYER_BASE_SPEED * 1.05f,
    exp = 5,
    damage = 10f
) // Sói rừng nâu, 5% faster than player

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val metaViewModel: GameMetaViewModel = viewModel()

    // Danh sách màn chơi mẫu (Đồng bộ với LobbyScreen)
    val stages = listOf(
        LevelConfig(1, "Rừng Hắc Ám", 1.0f, 1000L, 60, Color(0xFF1B3022)),
        LevelConfig(2, "Hầm Mộ Cổ", 1.2f, 1200L, 90, Color(0xFF2C2C2C)),
        LevelConfig(3, "Đầm Lầy Độc", 1.5f, 1500L, 120, Color(0xFF1A3010)),
        LevelConfig(4, "Pháo Đài Dung Nham", 2.0f, 2000L, 180, Color(0xFF4B0000))
    )

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(onTimeout = {
                navController.navigate(Screen.Lobby.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Lobby.route) {
            LobbyScreen(
                viewModel = metaViewModel,
                onStartClick = { stageId -> 
                    navController.navigate(Screen.Gameplay.createRoute(stageId))
                }
            )
        }

        composable(
            route = Screen.Gameplay.route,
            arguments = listOf(navArgument("stageId") { type = NavType.IntType })
        ) { backStackEntry ->
            val stageId = backStackEntry.arguments?.getInt("stageId") ?: 1
            val config = stages.find { it.id == stageId } ?: stages[0]
            
            GameScreen(
                levelConfig = config,
                onGameOver = { isWin, kills, level ->
                    val earnedGold = kills * 5
                    metaViewModel.addGold(earnedGold)
                    navController.navigate(Screen.Result.createRoute(isWin, kills, earnedGold, level)) {
                        popUpTo(Screen.Lobby.route) { inclusive = false }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Result.route,
            arguments = listOf(
                navArgument("isWin") { type = NavType.BoolType },
                navArgument("kills") { type = NavType.IntType },
                navArgument("gold") { type = NavType.IntType },
                navArgument("level") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val isWin = backStackEntry.arguments?.getBoolean("isWin") ?: false
            val kills = backStackEntry.arguments?.getInt("kills") ?: 0
            val gold = backStackEntry.arguments?.getInt("gold") ?: 0
            val level = backStackEntry.arguments?.getInt("level") ?: 1
            
            ResultScreen(
                isWin = isWin,
                kills = kills,
                gold = gold,
                level = level,
                onConfirm = {
                    navController.navigate(Screen.Lobby.route) {
                        popUpTo(Screen.Lobby.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
