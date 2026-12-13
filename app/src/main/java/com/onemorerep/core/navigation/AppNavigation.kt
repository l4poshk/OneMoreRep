package com.onemorerep.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.onemorerep.features.exercises.ExerciseDetailRoute
import com.onemorerep.features.exercises.ExerciseListRoute
import com.onemorerep.features.settings.SettingsRoute
import com.onemorerep.features.workouts.ExercisePickerRoute
import com.onemorerep.features.workouts.SetFormRoute
import com.onemorerep.features.workouts.WorkoutDetailRoute
import com.onemorerep.features.workouts.WorkoutListRoute

// The three bottom tabs. Each tab is a nested graph, so it keeps its own back stack.
enum class TopLevelTab(val graphRoute: String, val label: String, val icon: ImageVector) {
    WORKOUTS("workouts_tab", "Workouts", Icons.Filled.DateRange),
    EXERCISES("exercises_tab", "Exercises", Icons.AutoMirrored.Filled.List),
    SETTINGS("settings_tab", "Settings", Icons.Filled.Settings),
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                TopLevelTab.entries.forEach { tab ->
                    // A tab is selected when the current screen is anywhere inside its graph,
                    // e.g. workout details still highlights "Workouts".
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.graphRoute } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navController.navigateToTab(tab) },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelTab.WORKOUTS.graphRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            navigation(startDestination = "workouts", route = TopLevelTab.WORKOUTS.graphRoute) {
                composable("workouts") {
                    WorkoutListRoute(
                        onWorkoutClick = { id -> navController.navigate("workouts/$id") },
                    )
                }
                composable(
                    route = "workouts/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType }),
                ) { entry ->
                    val workoutId = entry.arguments?.getLong("id") ?: 0L
                    WorkoutDetailRoute(
                        onBack = { navController.popBackStack() },
                        onAddExercise = { navController.navigate("workouts/$workoutId/pick-exercise") },
                        onAddSet = { exerciseId ->
                            navController.navigate("workouts/$workoutId/set?exerciseId=$exerciseId")
                        },
                        onEditSet = { setId -> navController.navigate("workouts/$workoutId/set?setId=$setId") },
                    )
                }
                composable(
                    route = "workouts/{id}/pick-exercise",
                    arguments = listOf(navArgument("id") { type = NavType.LongType }),
                ) { entry ->
                    val workoutId = entry.arguments?.getLong("id") ?: 0L
                    ExercisePickerRoute(
                        onBack = { navController.popBackStack() },
                        onExercisePicked = { exerciseId ->
                            // Replace the picker with the set form, so Back returns to the workout.
                            navController.navigate("workouts/$workoutId/set?exerciseId=$exerciseId") {
                                popUpTo("workouts/{id}/pick-exercise") { inclusive = true }
                            }
                        },
                    )
                }
                // Set form: exerciseId for a new set, setId to edit an existing one (0 = not given).
                composable(
                    route = "workouts/{id}/set?exerciseId={exerciseId}&setId={setId}",
                    arguments = listOf(
                        navArgument("id") { type = NavType.LongType },
                        navArgument("exerciseId") { type = NavType.LongType; defaultValue = 0L },
                        navArgument("setId") { type = NavType.LongType; defaultValue = 0L },
                    ),
                ) {
                    SetFormRoute(onBack = { navController.popBackStack() })
                }
            }

            navigation(startDestination = "exercises", route = TopLevelTab.EXERCISES.graphRoute) {
                composable("exercises") {
                    ExerciseListRoute(
                        onExerciseClick = { id -> navController.navigate("exercises/$id") },
                    )
                }
                composable(
                    route = "exercises/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType }),
                ) {
                    ExerciseDetailRoute(onBack = { navController.popBackStack() })
                }
            }

            navigation(startDestination = "settings", route = TopLevelTab.SETTINGS.graphRoute) {
                composable("settings") {
                    SettingsRoute()
                }
            }
        }
    }
}

// Switching tabs saves the current tab's back stack and restores the selected tab's one.
private fun NavController.navigateToTab(tab: TopLevelTab) {
    navigate(tab.graphRoute) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
