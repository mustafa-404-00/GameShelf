package com.gameshelf.app.navigation
import android.net.Uri

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gameshelf.app.core.settings.AnimatedThemeBackground
import com.gameshelf.app.core.settings.RtlProvider
import com.gameshelf.app.core.settings.ThemeManager
import com.gameshelf.app.feature.common.rememberContainer
import com.gameshelf.app.feature.library.GameEditorScreen
import com.gameshelf.app.feature.library.LibraryScreen
import com.gameshelf.app.feature.library.WishlistScreen
import com.gameshelf.app.feature.screens.GameDetailsScreen
import com.gameshelf.app.feature.screens.StatsScreen
import com.gameshelf.app.feature.settings.SettingsScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("library", "مكتبتي", Icons.Filled.SportsEsports),
    Tab("wishlist", "عايز ألعبها", Icons.Filled.Favorite),
    Tab("stats", "إحصائياتي", Icons.Filled.BarChart)
)

/**
 * Root composable: RTL + selected theme world (animated background behind
 * everything) + Navigation Compose with three bottom tabs. The bottom bar
 * only shows on tab destinations. Routes: library, wishlist, stats,
 * game/{id}, edit/new, edit/{id}, settings.
 */
@Composable
fun AppNavHost() {
    val container = rememberContainer()
    val themeId by container.settingsStore.themeId.collectAsState(initial = "purple")
    val theme = ThemeManager.getTheme(themeId)
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    RtlProvider {
        MaterialTheme(colorScheme = theme.toColorScheme()) {
            Box(Modifier.fillMaxSize()) {
                AnimatedThemeBackground(theme, Modifier.fillMaxSize())
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                            ) {
                                tabs.forEach { tab ->
                                    NavigationBarItem(
                                        selected = currentRoute == tab.route,
                                        onClick = {
                                            navController.navigate(tab.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label) }
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = "library",
                        modifier = Modifier.padding(padding),
                        enterTransition = {
                            fadeIn() + slideInHorizontally { it / 6 }
                        },
                        exitTransition = { fadeOut() },
                        popEnterTransition = { fadeIn() },
                        popExitTransition = {
                            fadeOut() + slideOutHorizontally { it / 6 }
                        }
                    ) {
                        composable("library") {
                            LibraryScreen(
                                onGameClick = { navController.navigate("game/${Uri.encode(it)}") },
                                onAddClick = { navController.navigate("edit/new") },
                                onSettingsClick = { navController.navigate("settings") }
                            )
                        }
                        composable("wishlist") {
                            WishlistScreen(
                                onGameClick = { navController.navigate("game/${Uri.encode(it)}") },
                                onAddClick = { navController.navigate("edit/new") }
                            )
                        }
                        composable("stats") {
                            StatsScreen(
                                onGameClick = { navController.navigate("game/${Uri.encode(it)}") }
                            )
                        }
                        composable(
                            route = "game/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.StringType })
                        ) { entry ->
                            val id = entry.arguments?.getString("id").orEmpty()
                            GameDetailsScreen(
                                gameId = id,
                                onBack = { navController.popBackStack() },
                                onEdit = { navController.navigate("edit/${Uri.encode(it)}") },
                                onDeleted = { navController.popBackStack() }
                            )
                        }
                        // One pattern serves both edit/new ("new" sentinel) and edit/{id},
                        // so the literal route can never be swallowed by the argument.
                        composable(
                            route = "edit/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.StringType })
                        ) { entry ->
                            val rawId = entry.arguments?.getString("id")
                            GameEditorScreen(
                                gameId = rawId?.takeIf { it != "new" },
                                onBack = { navController.popBackStack() },
                                onSaved = { navController.popBackStack() }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
