package com.example.evdespor.presentation.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.evdespor.presentation.dashboard.DashboardScreen
import com.example.evdespor.presentation.diet.DietScreen
import com.example.evdespor.presentation.onboarding.OnboardingScreen
import com.example.evdespor.presentation.profile.ProfileScreen
import com.example.evdespor.presentation.stats.StatsScreen
import com.example.evdespor.presentation.workout.WorkoutScreen

object Routes {
    const val ONBOARDING = "onboarding?edit={edit}"
    const val DASHBOARD = "dashboard"
    const val WORKOUT = "workout"
    const val DIET = "diet"
    const val STATS = "stats"
    const val PROFILE = "profile"

    fun onboarding(edit: Boolean) = "onboarding?edit=$edit"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Routes.DASHBOARD, "Ana Sayfa", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Routes.WORKOUT, "Antrenman", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
    BottomNavItem(Routes.DIET, "Diyet", Icons.Filled.Restaurant, Icons.Outlined.Restaurant),
    BottomNavItem(Routes.STATS, "İstatistik", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    BottomNavItem(Routes.PROFILE, "Profil", Icons.Filled.Person, Icons.Outlined.Person)
)

/** Alt menü sekmeleri arasında durumu koruyarak geçiş yapar. */
fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.DASHBOARD) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavHost(startDestination: String) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomNavItems.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(currentRoute = currentRoute, onSelect = navController::navigateToTab)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(
                route = Routes.ONBOARDING,
                arguments = listOf(navArgument("edit") {
                    type = NavType.BoolType
                    defaultValue = false
                })
            ) { entry ->
                val isEdit = entry.arguments?.getBoolean("edit") ?: false
                OnboardingScreen(
                    isEditMode = isEdit,
                    onCompleted = {
                        if (isEdit) {
                            navController.popBackStack()
                        } else {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable(Routes.DASHBOARD) {
                DashboardScreen(onNavigate = navController::navigateToTab)
            }
            composable(Routes.WORKOUT) {
                WorkoutScreen()
            }
            composable(Routes.DIET) {
                DietScreen()
            }
            composable(Routes.STATS) {
                StatsScreen()
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onEditProfile = { navController.navigate(Routes.onboarding(edit = true)) },
                    onProfileReset = {
                        navController.navigate(Routes.onboarding(edit = false)) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AppBottomBar(currentRoute: String?, onSelect: (String) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onSelect(item.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label, maxLines = 1, softWrap = false) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
