package com.bruce.alp.navigation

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
import com.bruce.alp.ui.profile.EditProfileRoute
import com.bruce.alp.ui.profile.OtherUserProfileRoute
import com.bruce.alp.ui.profile.ProfileRoute
import com.bruce.alp.ui.schedule.ScheduleFormRoute
import com.bruce.alp.ui.schedule.ScheduleListRoute
import com.bruce.alp.ui.settings.ReminderSettingsRoute
import com.bruce.alp.ui.settings.RequestNotificationPermission

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN,
        modifier = modifier,
    ) {
        composable(Routes.LOGIN) {
            LoginRoute(
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onLoginSuccess = {
                    navController.navigate(Routes.PROFILE) {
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
                    navController.navigate(Routes.PROFILE) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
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

        composable(Routes.SCHEDULE) {
            RequestNotificationPermission()
            ScheduleListRoute(
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(Routes.SCHEDULE_ADD) },
                onEdit = { id -> navController.navigate(Routes.scheduleEdit(id)) },
                onOpenSettings = { navController.navigate(Routes.REMINDER_SETTINGS) },
            )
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
