package com.example.homeinvetry

import android.app.Application
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.homeinvetry.core.backup.AutoBackupWorker
import com.example.homeinvetry.core.navigation.HomeStockBottomBar
import com.example.homeinvetry.core.navigation.Screen
import com.example.homeinvetry.core.notifications.ReminderWorker
import com.example.homeinvetry.feature.about.AboutScreen
import com.example.homeinvetry.feature.about.OpenSourceLicensesScreen
import com.example.homeinvetry.feature.about.SupportHelpScreen
import com.example.homeinvetry.feature.analytics.AnalyticsScreen
import com.example.homeinvetry.feature.dashboard.HomeScreen
import com.example.homeinvetry.feature.inventory.AddItemScreen
import com.example.homeinvetry.feature.inventory.ExpiredItemsScreen
import com.example.homeinvetry.feature.inventory.InventoryScreen
import com.example.homeinvetry.feature.inventory.ItemDetailScreen
import com.example.homeinvetry.feature.notifications.NotificationScreen
import com.example.homeinvetry.feature.reminders.RemindersScreen
import com.example.homeinvetry.feature.search.SearchScreen
import com.example.homeinvetry.feature.security.PrivacyPolicyScreen
import com.example.homeinvetry.feature.security.SecurityPrivacyScreen
import com.example.homeinvetry.feature.settings.NotificationSettingsScreen
import com.example.homeinvetry.feature.settings.SettingsScreen
import com.example.homeinvetry.feature.shopping.ShoppingScreen
import com.example.homeinvetry.ui.theme.HomeStockTheme
import com.example.homeinvetry.ui.viewmodel.HomeStockViewModelFactory
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeStockTheme {
                HomeStockApp()
            }
        }
    }
}

@Composable
fun HomeStockApp() {
    val context = LocalContext.current.applicationContext as Application
    val viewModelFactory = remember(context) { HomeStockViewModelFactory(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        // Background WorkManager scheduling for reminders
        val reminderWorkRequest = PeriodicWorkRequestBuilder<ReminderWorker>(8, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "HomeStockReminderWorker",
            ExistingPeriodicWorkPolicy.KEEP,
            reminderWorkRequest
        )

        // Automatic End-of-Day Daily Backup scheduling (runs every 24 hours in background)
        val autoBackupWorkRequest = PeriodicWorkRequestBuilder<AutoBackupWorker>(24, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "HomeStockAutoBackupWorker",
            ExistingPeriodicWorkPolicy.KEEP,
            autoBackupWorkRequest
        )
    }

    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            HomeStockBottomBar(navController = navController)
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. Home Dashboard
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToInventory = { filter ->
                        navController.navigate("${Screen.Inventory.route}?filter=${filter ?: ""}")
                    },
                    onNavigateToShopping = { navController.navigate(Screen.Shopping.route) },
                    onNavigateToReminders = { navController.navigate(Screen.Notifications.route) },
                    onNavigateToAddItem = { navController.navigate(Screen.AddItem.route) },
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                    onNavigateToItemDetail = { itemId ->
                        navController.navigate(Screen.ItemDetail.createRoute(itemId))
                    },
                    onNavigateToExpiredItems = { navController.navigate(Screen.ExpiredItems.route) },
                    dashboardViewModel = viewModel(factory = viewModelFactory)
                )
            }

            // 2. Inventory Management
            composable(
                route = "${Screen.Inventory.route}?filter={filter}",
                arguments = listOf(navArgument("filter") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val filter = backStackEntry.arguments?.getString("filter")
                InventoryScreen(
                    initialFilter = filter,
                    onNavigateToAddItem = { selectedLoc ->
                        navController.navigate("${Screen.AddItem.route}?location=${selectedLoc}")
                    },
                    onNavigateToItemDetail = { itemId ->
                        navController.navigate(Screen.ItemDetail.createRoute(itemId))
                    },
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                    inventoryViewModel = viewModel(factory = viewModelFactory)
                )
            }

            // 3. Shopping Management
            composable(Screen.Shopping.route) {
                ShoppingScreen(
                    onNavigateBack = { navController.popBackStack() },
                    shoppingViewModel = viewModel(factory = viewModelFactory)
                )
            }

            // 4. Reminders & Household Tasks
            composable(Screen.Reminders.route) {
                RemindersScreen(
                    onNavigateBack = { navController.popBackStack() },
                    remindersViewModel = viewModel(factory = viewModelFactory)
                )
            }

            // 5. Settings & Config
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                    onNavigateToNotificationSettings = { navController.navigate(Screen.NotificationSettings.route) },
                    onNavigateToSecurityPrivacy = { navController.navigate(Screen.SecurityPrivacy.route) },
                    onNavigateToAbout = { navController.navigate(Screen.About.route) }
                )
            }

            // Sub-screen: Add or Edit Item stock and quantity section
            composable(
                route = "${Screen.AddItem.route}?location={location}&editItemId={editItemId}",
                arguments = listOf(
                    navArgument("location") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("editItemId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val initialLocation = backStackEntry.arguments?.getString("location")
                val editItemId = backStackEntry.arguments?.getString("editItemId")
                AddItemScreen(
                    initialLocationName = initialLocation,
                    editItemId = editItemId,
                    onNavigateBack = { navController.popBackStack() },
                    onItemSaved = { _ ->
                        navController.popBackStack()
                    },
                    addItemViewModel = viewModel(factory = viewModelFactory)
                )
            }

            // Sub-screen: Item Details
            composable(
                route = Screen.ItemDetail.route,
                arguments = listOf(navArgument("itemId") { type = NavType.StringType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
                ItemDetailScreen(
                    itemId = itemId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEditItem = { editId ->
                        navController.navigate("${Screen.AddItem.route}?editItemId=$editId")
                    },
                    itemDetailViewModel = viewModel(factory = viewModelFactory)
                )
            }

            // Sub-screen: Global Search
            composable(Screen.Search.route) {
                SearchScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToItemDetail = { itemId ->
                        navController.navigate(Screen.ItemDetail.createRoute(itemId))
                    }
                )
            }

            // Sub-screen: Household Analytics
            composable(Screen.Analytics.route) {
                AnalyticsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Sub-screen: Expired Items
            composable(Screen.ExpiredItems.route) {
                ExpiredItemsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToItemDetail = { itemId ->
                        navController.navigate(Screen.ItemDetail.createRoute(itemId))
                    },
                    dashboardViewModel = viewModel(factory = viewModelFactory)
                )
            }

            // Sub-screen: Notification Center
            composable(Screen.Notifications.route) {
                NotificationScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToItemDetail = { itemId ->
                        navController.navigate(Screen.ItemDetail.createRoute(itemId))
                    },
                    onNavigateToShopping = { navController.navigate(Screen.Shopping.route) },
                    onNavigateToReminders = { navController.navigate(Screen.Reminders.route) }
                )
            }

            // Sub-screen: Notification Settings
            composable(Screen.NotificationSettings.route) {
                NotificationSettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Sub-screen: Security & Privacy
            composable(Screen.SecurityPrivacy.route) {
                SecurityPrivacyScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToPrivacyPolicy = { navController.navigate(Screen.PrivacyPolicy.route) }
                )
            }

            // Sub-screen: Privacy Policy
            composable(Screen.PrivacyPolicy.route) {
                PrivacyPolicyScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Sub-screen: About HomeStock
            composable(Screen.About.route) {
                AboutScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToSupportHelp = { navController.navigate(Screen.SupportHelp.route) },
                    onNavigateToLicenses = { navController.navigate(Screen.OpenSourceLicenses.route) }
                )
            }

            // Sub-screen: Support & Help
            composable(Screen.SupportHelp.route) {
                SupportHelpScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Sub-screen: Open Source Licenses
            composable(Screen.OpenSourceLicenses.route) {
                OpenSourceLicensesScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
