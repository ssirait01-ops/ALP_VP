package com.bruce.alp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bruce.alp.ui.auth.LoginRoute
import com.bruce.alp.ui.auth.RegisterRoute
import com.bruce.alp.ui.dashboard.DashboardScreen
import com.bruce.alp.ui.dashboard.PlaceholderScreen
import com.bruce.alp.ui.exercise.ExerciseDetailRoute
import com.bruce.alp.ui.exercise.ExerciseListRoute
import com.bruce.alp.ui.profile.EditProfileRoute
import com.bruce.alp.ui.profile.OtherUserProfileRoute
import com.bruce.alp.ui.profile.ProfileRoute
import com.bruce.alp.ui.schedule.ProgramRecommendationRoute
import com.bruce.alp.ui.schedule.ScheduleFormRoute
import com.bruce.alp.ui.schedule.ScheduleListRoute
import com.bruce.alp.ui.settings.ReminderSettingsRoute
import com.bruce.alp.ui.settings.RequestNotificationPermission
import com.bruce.alp.ui.workout.ScheduleDetailRoute
import com.bruce.alp.ui.workout.WorkoutSessionRoute

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    Scaffold(
        modifier = modifier,
        bottomBar = { AppBottomBar(navController) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.LOGIN) {
                LoginRoute(
                    onNavigateToRegister = {
                        navController.navigate(Routes.REGISTER)
                    },
                    onLoginSuccess = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                )
            }

            composable(Routes.REGISTER) {
                RegisterRoute(
                    onNavigateToLogin = {
                        navController.popBackStack()
                    },
                    onRegisterSuccess = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                )
            }

            // --- Tab navbar bawah ---
            composable(Routes.HOME) {
                DashboardScreen()
            }

            composable(Routes.SCHEDULE) {
                RequestNotificationPermission()
                ScheduleListRoute(
                    onBack = { navController.popBackStack() },
                    onAdd = { navController.navigate(Routes.SCHEDULE_ADD) },
                    onRecommend = { navController.navigate(Routes.SCHEDULE_RECOMMEND) },
                    // Ketuk jadwal membuka Detail Jadwal; tombol ubah ada di dalam detail.
                    onEdit = { id -> navController.navigate(Routes.scheduleDetail(id)) },
                    onOpenSettings = { navController.navigate(Routes.REMINDER_SETTINGS) },
                )
            }

            composable(Routes.EXERCISES) {
                ExerciseListRoute(
                    onOpenExercise = { exerciseId ->
                        navController.navigate(Routes.exerciseDetail(exerciseId))
                    },
                    onStartSession = {
                        navController.navigate(Routes.WORKOUT_SESSION)
                    },
                )
            }

            composable(Routes.FRIENDS) {
                PlaceholderScreen(title = "Teman")
            }

            composable(Routes.PROFILE) {
                ProfileRoute(
                    onEditProfile = {
                        navController.navigate(Routes.EDIT_PROFILE)
                    },
                    onLogout = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onOpenUser = { username ->
                        navController.navigate(Routes.userProfile(username))
                    },
                    onOpenSchedule = {
                        navController.navigate(Routes.SCHEDULE)
                    },
                )
            }

            // --- Schedule forms & settings ---
            composable(Routes.SCHEDULE_RECOMMEND) {
                ProgramRecommendationRoute(onBack = { navController.popBackStack() })
            }

            composable(Routes.SCHEDULE_ADD) {
                ScheduleFormRoute(onBack = { navController.popBackStack() })
            }

            composable(
                route = Routes.SCHEDULE_EDIT,
                arguments = listOf(
                    navArgument(Routes.ARG_SCHEDULE_ID) { type = NavType.StringType },
                ),
            ) {
                ScheduleFormRoute(onBack = { navController.popBackStack() })
            }

            composable(Routes.REMINDER_SETTINGS) {
                ReminderSettingsRoute(onBack = { navController.popBackStack() })
            }

            // --- Panduan gerakan dan sesi latihan ---
            composable(
                route = Routes.EXERCISE_DETAIL,
                arguments = listOf(
                    navArgument(Routes.ARG_EXERCISE_ID) { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                ExerciseDetailRoute(
                    exerciseId = backStackEntry.arguments?.getString(Routes.ARG_EXERCISE_ID).orEmpty(),
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = Routes.SCHEDULE_DETAIL,
                arguments = listOf(
                    navArgument(Routes.ARG_SCHEDULE_ID) { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                ScheduleDetailRoute(
                    scheduleId = backStackEntry.arguments?.getString(Routes.ARG_SCHEDULE_ID).orEmpty(),
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(Routes.scheduleEdit(id)) },
                    onStart = { id -> navController.navigate(Routes.workoutSession(id)) },
                )
            }

            composable(
                route = Routes.WORKOUT_SESSION_ROUTE,
                arguments = listOf(
                    navArgument(Routes.ARG_SCHEDULE_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                ),
            ) {
                WorkoutSessionRoute(
                    onClose = { navController.popBackStack() },
                )
            }

            // --- Profil Edit & Other User ---
            composable(Routes.EDIT_PROFILE) {
                EditProfileRoute(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }

            composable(
                route = Routes.USER_PROFILE,
                arguments = listOf(
                    navArgument(Routes.ARG_USERNAME) { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                OtherUserProfileRoute(
                    username = backStackEntry.arguments?.getString(Routes.ARG_USERNAME).orEmpty(),
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
