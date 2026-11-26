package com.example.homeinvetry.core.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.homeinvetry.ui.theme.PrimaryGreen

@Composable
fun HomeStockBottomBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""

    val activeSection = when {
        currentRoute == Screen.Home.route -> Screen.Home.route
        currentRoute.startsWith(Screen.Inventory.route) ||
                currentRoute.startsWith(Screen.AddItem.route) ||
                currentRoute.startsWith("item_detail") -> Screen.Inventory.route
        currentRoute.startsWith(Screen.Shopping.route) -> Screen.Shopping.route
        currentRoute.startsWith(Screen.Reminders.route) ||
                currentRoute.startsWith(Screen.AddReminder.route) -> Screen.Reminders.route
        currentRoute.startsWith(Screen.Settings.route) ||
                currentRoute.startsWith(Screen.Analytics.route) -> Screen.Settings.route
        currentRoute.startsWith(Screen.Search.route) -> Screen.Inventory.route
        else -> Screen.Home.route
    }

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = PrimaryGreen
    ) {
        bottomNavScreens.forEach { screen ->
            val isSelected = screen.route == activeSection

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (screen.route == Screen.Home.route) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = (if (isSelected) screen.selectedIcon else screen.unselectedIcon) ?: return@NavigationBarItem,
                        contentDescription = screen.title
                    )
                },
                label = { Text(text = screen.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryGreen,
                    selectedTextColor = PrimaryGreen,
                    indicatorColor = PrimaryGreen.copy(alpha = 0.15f)
                )
            )
        }
    }
}
