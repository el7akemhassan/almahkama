package com.thecourt.game.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.thecourt.game.ui.screens.BoardScreen
import com.thecourt.game.ui.screens.CaseDetailScreen
import com.thecourt.game.ui.screens.CasesScreen
import com.thecourt.game.ui.screens.CrimeSceneScreen
import com.thecourt.game.ui.screens.EvidenceScreen
import com.thecourt.game.ui.screens.HomeScreen
import com.thecourt.game.ui.screens.InterrogationScreen
import com.thecourt.game.ui.screens.LabScreen
import com.thecourt.game.ui.screens.MiniGamesScreen
import com.thecourt.game.ui.screens.NewspaperScreen
import com.thecourt.game.ui.screens.ProgressScreen
import com.thecourt.game.ui.screens.SavesScreen
import com.thecourt.game.ui.screens.SettingsScreen
import com.thecourt.game.ui.screens.VerdictScreen
import com.thecourt.game.ui.viewmodel.MainViewModel

object Routes {
    const val Home = "home"
    const val Cases = "cases"
    const val Progress = "progress"
    const val Settings = "settings"
    const val Saves = "saves"
    const val MiniGames = "mini_games"
    const val Case = "case/{caseId}"
    const val Scene = "scene/{caseId}"
    const val Evidence = "evidence/{caseId}"
    const val Lab = "lab/{caseId}"
    const val Interrogation = "interrogation/{caseId}"
    const val Board = "board/{caseId}"
    const val Verdict = "verdict/{caseId}"
    const val Newspaper = "newspaper/{caseId}"
    fun case(caseId: Int) = "case/$caseId"
    fun scene(caseId: Int) = "scene/$caseId"
    fun evidence(caseId: Int) = "evidence/$caseId"
    fun lab(caseId: Int) = "lab/$caseId"
    fun interrogation(caseId: Int) = "interrogation/$caseId"
    fun board(caseId: Int) = "board/$caseId"
    fun verdict(caseId: Int) = "verdict/$caseId"
    fun newspaper(caseId: Int) = "newspaper/$caseId"
}

@Composable
fun CourtApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        NavHost(
            navController = navController,
            startDestination = Routes.Home,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(280)) },
            exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(280)) },
            popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(280)) },
            popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(280)) }
        ) {
            composable(Routes.Home) { HomeScreen(navController, viewModel) }
            composable(Routes.Cases) { CasesScreen(navController, viewModel) }
            composable(Routes.Progress) { ProgressScreen(navController, viewModel) }
            composable(Routes.Settings) { SettingsScreen(navController, viewModel) }
            composable(Routes.Saves) { SavesScreen(navController, viewModel) }
            composable(Routes.MiniGames) { MiniGamesScreen(navController, viewModel) }
            composable(Routes.Case, arguments = listOf(navArgument("caseId") { type = NavType.IntType })) { backStack ->
                CaseDetailScreen(navController, viewModel, backStack.arguments?.getInt("caseId") ?: 1)
            }
            composable(Routes.Scene, arguments = listOf(navArgument("caseId") { type = NavType.IntType })) { backStack ->
                CrimeSceneScreen(navController, viewModel, backStack.arguments?.getInt("caseId") ?: 1)
            }
            composable(Routes.Evidence, arguments = listOf(navArgument("caseId") { type = NavType.IntType })) { backStack ->
                EvidenceScreen(navController, viewModel, backStack.arguments?.getInt("caseId") ?: 1)
            }
            composable(Routes.Lab, arguments = listOf(navArgument("caseId") { type = NavType.IntType })) { backStack ->
                LabScreen(navController, viewModel, backStack.arguments?.getInt("caseId") ?: 1)
            }
            composable(Routes.Interrogation, arguments = listOf(navArgument("caseId") { type = NavType.IntType })) { backStack ->
                InterrogationScreen(navController, viewModel, backStack.arguments?.getInt("caseId") ?: 1)
            }
            composable(Routes.Board, arguments = listOf(navArgument("caseId") { type = NavType.IntType })) { backStack ->
                BoardScreen(navController, viewModel, backStack.arguments?.getInt("caseId") ?: 1)
            }
            composable(Routes.Verdict, arguments = listOf(navArgument("caseId") { type = NavType.IntType })) { backStack ->
                VerdictScreen(navController, viewModel, backStack.arguments?.getInt("caseId") ?: 1)
            }
            composable(Routes.Newspaper, arguments = listOf(navArgument("caseId") { type = NavType.IntType })) { backStack ->
                NewspaperScreen(navController, viewModel, backStack.arguments?.getInt("caseId") ?: 1)
            }
        }
    }
}
