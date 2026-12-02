package com.bruce.alp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, "Beranda", Icons.Filled.Home),
    BottomNavItem(Routes.SCHEDULE, "Jadwal", Icons.Filled.CalendarMonth),
    BottomNavItem(Routes.EXERCISES, "Gerakan", Icons.Filled.FitnessCenter),
    BottomNavItem(Routes.FRIENDS, "Teman", Icons.Filled.Group),
    BottomNavItem(Routes.PROFILE, "Profil", Icons.Filled.Person),
)

private val tabRoutes = bottomNavItems.map { it.route }.toSet()

@Composable
fun AppBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    if (destination?.route !in tabRoutes) return

    NavigationBar {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                selected = destination?.hierarchy?.any { it.route == item.route } == true,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
            )
        }
    }
}
