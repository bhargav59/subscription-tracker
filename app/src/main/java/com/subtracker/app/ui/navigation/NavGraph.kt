package com.subtracker.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.subtracker.app.ui.components.UpgradeDialog
import com.subtracker.app.ui.screens.*
import com.subtracker.app.ui.theme.*
import com.subtracker.app.viewmodel.SubscriptionViewModel

/**
 * Navigation routes for the app.
 */
object Routes {
    const val DASHBOARD = "dashboard"
    const val SUBSCRIPTIONS = "subscriptions"
    const val CALENDAR = "calendar"
    const val ADD_EDIT = "add_edit?id={id}"
    const val SETTINGS = "settings"

    fun addEdit(id: Long? = null): String =
        if (id != null) "add_edit?id=$id" else "add_edit"
}

/**
 * Main navigation graph with bottom navigation bar.
 * Uses Scaffold with bottom bar for Dashboard, Subscriptions, Calendar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph(viewModel: SubscriptionViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val subscriptions by viewModel.subscriptions.collectAsState()
    var showUpgradeDialog by remember { mutableStateOf(false) }

    // Bottom nav items (only for main screens)
    val bottomNavItems = listOf(
        Triple(Routes.DASHBOARD, "Dashboard", Icons.Default.Dashboard),
        Triple(Routes.SUBSCRIPTIONS, "Subs", Icons.Default.CreditCard),
        Triple(Routes.CALENDAR, "Calendar", Icons.Default.CalendarMonth),
    )

    val isMainScreen = currentRoute in bottomNavItems.map { it.first }

    if (showUpgradeDialog) {
        UpgradeDialog(
            trialDaysLeft = viewModel.getTrialDaysLeft(),
            onStartTrial = { viewModel.startTrial(); showUpgradeDialog = false },
            onUpgrade = { viewModel.upgradeToPro(); showUpgradeDialog = false },
            onDismiss = { showUpgradeDialog = false }
        )
    }

    // Toast display
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            viewModel.clearToast()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (isMainScreen) {
                NavigationBar(containerColor = DarkSurface) {
                    bottomNavItems.forEach { (route, label, icon) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        popUpTo(Routes.DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(icon, label) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Purple40,
                                selectedTextColor = Purple40,
                                indicatorColor = Purple40.copy(alpha = 0.15f),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (isMainScreen) {
                FloatingActionButton(
                    onClick = {
                        if (viewModel.canAddSubscription(subscriptions.size)) {
                            navController.navigate(Routes.addEdit())
                        } else {
                            showUpgradeDialog = true
                        }
                    },
                    containerColor = Purple40,
                    contentColor = TextPrimary
                ) {
                    Icon(Icons.Default.Add, "Add Subscription")
                }
            }
        },
        topBar = {
            if (isMainScreen) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            when (currentRoute) {
                                Routes.DASHBOARD -> "Dashboard"
                                Routes.SUBSCRIPTIONS -> "Subscriptions"
                                Routes.CALENDAR -> "Calendar"
                                else -> "SubTracker"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                            Icon(Icons.Default.Settings, "Settings", tint = TextSecondary)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = DarkSurface,
                        titleContentColor = TextPrimary
                    )
                )
            }
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(viewModel)
            }

            composable(Routes.SUBSCRIPTIONS) {
                SubscriptionListScreen(
                    viewModel = viewModel,
                    onAddClick = { navController.navigate(Routes.addEdit()) },
                    onEditClick = { id -> navController.navigate(Routes.addEdit(id)) }
                )
            }

            composable(Routes.CALENDAR) {
                CalendarScreen(viewModel)
            }

            composable(
                Routes.ADD_EDIT,
                arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = 0L })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("id") ?: 0L
                AddEditScreen(
                    viewModel = viewModel,
                    subscriptionId = if (id > 0) id else null,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
