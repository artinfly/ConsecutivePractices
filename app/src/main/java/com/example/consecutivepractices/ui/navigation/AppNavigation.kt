package com.example.consecutivepractices.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.consecutivepractices.ui.films.FilmDetailScreen
import com.example.consecutivepractices.ui.films.FilmsListScreen
import com.example.consecutivepractices.ui.films.FilmsViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val filmsViewModel: FilmsViewModel = viewModel()

    val bottomNavItems = listOf(
        BottomNavItem.Films,
        BottomNavItem.Profile,
        BottomNavItem.Settings
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            // Скрываем нижнюю навигацию на экране деталей
            val showBottomBar = currentDestination?.route?.startsWith("film_detail") == false

            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any {
                                it.route == item.route
                            } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Films.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Вкладка Фильмы
            composable(BottomNavItem.Films.route) {
                FilmsListScreen(
                    onFilmClick = { imdbId ->
                        navController.navigate(Screen.FilmDetail.createRoute(imdbId))
                    },
                    viewModel = filmsViewModel
                )
            }

            // Экран деталей
            composable(
                route = Screen.FilmDetail.route,
                arguments = listOf(navArgument("imdbId") { type = NavType.StringType })
            ) { backStackEntry ->
                val imdbId = backStackEntry.arguments?.getString("imdbId") ?: return@composable
                FilmDetailScreen(
                    imdbId = imdbId,
                    onBack = { navController.popBackStack() },
                    viewModel = filmsViewModel
                )
            }

            // Заглушки для других вкладок
            composable(BottomNavItem.Profile.route) {
                PlaceholderScreen("Профиль")
            }
            composable(BottomNavItem.Settings.route) {
                PlaceholderScreen("Настройки")
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
    }
}