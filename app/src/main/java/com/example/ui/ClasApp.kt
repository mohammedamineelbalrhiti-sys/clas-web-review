package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.FertilityScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LogScreen
import com.example.ui.screens.PregnancyScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.ClasAppTheme
import com.example.viewmodel.ClasMainViewModel

object ClasRoutes {
    const val TODAY = "today"
    const val CALENDAR = "calendar"
    const val LOG = "log"
    const val LEARN = "learn"
    const val PROFILE = "profile"

    const val FERTILITY = "fertility"
    const val INSIGHTS = "insights"
    const val STATISTICS = "statistics"
    const val PREGNANCY = "pregnancy"
    const val PRIVACY = "privacy"
    const val SUBSCRIPTION = "subscription"
    const val ARTICLE_DETAIL = "article/{articleId}"

    fun articleRoute(id: String) = "article/$id"
}

private data class NavTab(
    val route: String,
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val MAIN_TABS = listOf(
    NavTab(ClasRoutes.TODAY, "اليوم", Icons.Rounded.Spa, Icons.Outlined.Spa),
    NavTab(ClasRoutes.CALENDAR, "التقويم", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavTab(ClasRoutes.LOG, "تسجيل", Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline),
    NavTab(ClasRoutes.LEARN, "تعلّمي", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    NavTab(ClasRoutes.PROFILE, "حسابي", Icons.Rounded.Person, Icons.Outlined.PersonOutline),
)

@Composable
fun ClasRoot(
    mainViewModel: ClasMainViewModel = viewModel(),
) {
    val state by mainViewModel.uiState.collectAsStateWithLifecycle()
    val logDate by mainViewModel.logTargetDate.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val isTopLevelRoute = MAIN_TABS.any { it.route == currentDest?.route }

    LaunchedEffect(Unit) {
        mainViewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    ClasAppTheme(darkTheme = state.preferences.isDarkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (isTopLevelRoute && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                        ) {
                            MAIN_TABS.forEach { tab ->
                                val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.labelAr,
                                        )
                                    },
                                    label = { Text(tab.labelAr, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isTopLevelRoute && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                        ) {
                            MAIN_TABS.forEach { tab ->
                                val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.labelAr,
                                        )
                                    },
                                    label = { Text(tab.labelAr, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = ClasRoutes.TODAY,
                        ) {
                            composable(ClasRoutes.TODAY) {
                                TodayScreen(
                                    state = state,
                                    onSelectDate = mainViewModel::selectDate,
                                    onOpenLog = { date ->
                                        mainViewModel.openLogForDate(date)
                                        navigateTab(ClasRoutes.LOG)
                                    },
                                    onQuickTogglePeriod = mainViewModel::quickTogglePeriodToday,
                                    onOpenFertility = { navController.navigate(ClasRoutes.FERTILITY) },
                                    onOpenInsights = { navController.navigate(ClasRoutes.INSIGHTS) },
                                    onOpenPregnancy = { navController.navigate(ClasRoutes.PREGNANCY) },
                                    onTogglePregnancyMode = mainViewModel::togglePregnancyMode,
                                    onToggleDarkTheme = mainViewModel::toggleDarkTheme,
                                )
                            }
                            composable(ClasRoutes.CALENDAR) {
                                CalendarScreen(
                                    state = state,
                                    onSelectDate = mainViewModel::selectDate,
                                    onShiftMonth = mainViewModel::shiftVisibleMonth,
                                    onJumpToday = mainViewModel::jumpToToday,
                                    onToggleLayer = mainViewModel::toggleCalendarLayer,
                                    onOpenLog = { date ->
                                        mainViewModel.openLogForDate(date)
                                        navigateTab(ClasRoutes.LOG)
                                    },
                                )
                            }
                            composable(ClasRoutes.LOG) {
                                LogScreen(
                                    state = state,
                                    targetDate = logDate,
                                    onChangeDate = mainViewModel::openLogForDate,
                                    onSaveLog = mainViewModel::saveDailyLog,
                                    onDeleteLog = mainViewModel::deleteLogForDate,
                                )
                            }
                            composable(ClasRoutes.LEARN) {
                                LearnScreen(
                                    state = state,
                                    onSelectCategory = mainViewModel::selectArticleCategory,
                                    onToggleBookmark = mainViewModel::toggleBookmark,
                                    onOpenArticle = { id -> navController.navigate(ClasRoutes.articleRoute(id)) },
                                )
                            }
                            composable(ClasRoutes.PROFILE) {
                                ProfileScreen(
                                    state = state,
                                    onToggleDarkTheme = mainViewModel::toggleDarkTheme,
                                    onTogglePregnancyMode = mainViewModel::togglePregnancyMode,
                                    onOpenStats = { navController.navigate(ClasRoutes.STATISTICS) },
                                    onOpenInsights = { navController.navigate(ClasRoutes.INSIGHTS) },
                                    onOpenFertility = { navController.navigate(ClasRoutes.FERTILITY) },
                                    onOpenPregnancy = { navController.navigate(ClasRoutes.PREGNANCY) },
                                    onOpenPrivacy = { navController.navigate(ClasRoutes.PRIVACY) },
                                    onOpenSubscription = { navController.navigate(ClasRoutes.SUBSCRIPTION) },
                                )
                            }
                            composable(ClasRoutes.FERTILITY) {
                                FertilityScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onOpenCalendar = { navigateTab(ClasRoutes.CALENDAR) },
                                )
                            }
                            composable(ClasRoutes.INSIGHTS) {
                                InsightsScreen(
                                    state = state,
                                    onRefresh = { mainViewModel.refreshInsights() },
                                    onOpenLog = { navigateTab(ClasRoutes.LOG) },
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable(ClasRoutes.STATISTICS) {
                                StatisticsScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onOpenLog = { navigateTab(ClasRoutes.LOG) },
                                )
                            }
                            composable(ClasRoutes.PREGNANCY) {
                                PregnancyScreen(
                                    state = state,
                                    onAdjustWeek = mainViewModel::adjustPregnancyWeek,
                                    onToggleMilestone = mainViewModel::toggleMilestone,
                                    onSwitchBackToCycle = {
                                        mainViewModel.togglePregnancyMode(false)
                                        navController.popBackStack()
                                    },
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable(ClasRoutes.PRIVACY) {
                                PrivacyScreen(
                                    state = state,
                                    onToggleReminders = mainViewModel::toggleReminders,
                                    onClearAllDemoData = mainViewModel::clearAllDemoData,
                                    onResetSampleData = mainViewModel::resetSampleData,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable(ClasRoutes.SUBSCRIPTION) {
                                SubscriptionScreen(
                                    state = state,
                                    onSelectPlan = mainViewModel::selectSubscriptionPlan,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable(
                                route = ClasRoutes.ARTICLE_DETAIL,
                                arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
                            ) { entry ->
                                val id = entry.arguments?.getString("articleId")
                                val article = state.articles.firstOrNull { it.id == id } ?: state.articles.first()
                                ArticleDetailScreen(
                                    article = article,
                                    onBack = { navController.popBackStack() },
                                    onToggleBookmark = { mainViewModel.toggleBookmark(article.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
