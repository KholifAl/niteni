package com.niteni.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.ui.components.AddTransactionBottomSheet
import com.niteni.app.ui.screens.AnalyticsScreen
import com.niteni.app.ui.screens.CategoryDetailScreen
import com.niteni.app.ui.screens.DashboardScreen
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniDivider
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.ui.viewmodel.CategoryDetailUiState
import com.niteni.app.ui.viewmodel.DashboardPeriodMode
import com.niteni.app.ui.viewmodel.NiteniViewModel
import java.time.LocalDate

private object NiteniRoutes {
    const val DASHBOARD = "dashboard"
    const val ANALYTICS = "analytics"
    const val CATEGORY_DETAIL = "category_detail/{categoryId}"

    fun categoryDetail(categoryId: Long): String = "category_detail/$categoryId"
}

private data class BottomNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun NiteniAppRoot(
    viewModel: NiteniViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val analyticsState by viewModel.analyticsState.collectAsStateWithLifecycle()
    val allCategories by viewModel.allCategories.collectAsStateWithLifecycle()
    val historySuggestions by viewModel.historySuggestions.collectAsStateWithLifecycle()

    var showAddSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionWithCategory?>(null) }
    var prefillCategoryName by remember { mutableStateOf<String?>(null) }
    var prefillType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var prefillDate by remember { mutableStateOf(LocalDate.now()) }

    val bottomDestinations = remember {
        listOf(
            BottomNavDestination(NiteniRoutes.DASHBOARD, "Beranda", Icons.Rounded.GridView),
            BottomNavDestination(NiteniRoutes.ANALYTICS, "Analisis", Icons.Rounded.DonutLarge)
        )
    }

    val isTopLevelTab = currentRoute == NiteniRoutes.DASHBOARD || currentRoute == NiteniRoutes.ANALYTICS

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NiteniCanvas,
        bottomBar = {
            if (isTopLevelTab) {
                Column {
                    HorizontalDivider(color = NiteniDivider, thickness = 1.dp)
                    NavigationBar(
                        containerColor = NiteniSurface,
                        tonalElevation = 0.dp
                    ) {
                        bottomDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NiteniInk,
                                    selectedTextColor = NiteniInk,
                                    indicatorColor = NiteniSurfaceSubtle,
                                    unselectedIconColor = NiteniInkMuted,
                                    unselectedTextColor = NiteniInkMuted
                                )
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTransaction = null
                    if (currentRoute?.startsWith("category_detail") == true) {
                        val catId = backStackEntry?.arguments?.getLong("categoryId")
                        val activeCat = allCategories.firstOrNull { it.id == catId }
                        prefillCategoryName = activeCat?.name
                        prefillType = activeCat?.type ?: TransactionType.EXPENSE
                        prefillDate = LocalDate.now()
                    } else {
                        prefillCategoryName = null
                        prefillType = TransactionType.EXPENSE
                        prefillDate = if (
                            currentRoute == NiteniRoutes.DASHBOARD &&
                            dashboardState.periodMode == DashboardPeriodMode.DAILY
                        ) {
                            dashboardState.selectedDate
                        } else {
                            LocalDate.now()
                        }
                    }
                    showAddSheet = true
                },
                shape = CircleShape,
                containerColor = NiteniInk,
                contentColor = NiteniCanvas,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 4.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Catat transaksi baru"
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NiteniRoutes.DASHBOARD,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(
                route = NiteniRoutes.DASHBOARD,
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(180)) }
            ) {
                DashboardScreen(
                    state = dashboardState,
                    onSelectPeriodMode = viewModel::setDashboardPeriodMode,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onPreviousDay = viewModel::previousDay,
                    onNextDay = viewModel::nextDay,
                    onSelectDate = viewModel::selectDate,
                    onJumpToToday = viewModel::jumpToToday,
                    onSelectCategoryType = viewModel::setDashboardCategoryType,
                    onCategoryClick = { categoryId ->
                        navController.navigate(NiteniRoutes.categoryDetail(categoryId))
                    },
                    onTransactionClick = { tx ->
                        editingTransaction = tx
                        prefillCategoryName = tx.category?.name
                        prefillType = tx.transaction.type
                        showAddSheet = true
                    }
                )
            }

            composable(
                route = NiteniRoutes.ANALYTICS,
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(180)) }
            ) {
                AnalyticsScreen(
                    state = analyticsState,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onSelectChartType = viewModel::setAnalyticsChartType,
                    onSelectMutationFilter = viewModel::setMutationFilter,
                    onTransactionClick = { tx ->
                        editingTransaction = tx
                        prefillCategoryName = tx.category?.name
                        prefillType = tx.transaction.type
                        showAddSheet = true
                    }
                )
            }

            composable(
                route = NiteniRoutes.CATEGORY_DETAIL,
                arguments = listOf(
                    navArgument("categoryId") { type = NavType.LongType }
                ),
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(280)
                    ) + fadeIn(tween(220))
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(260)
                    ) + fadeOut(tween(200))
                },
                popEnterTransition = { fadeIn(tween(200)) },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(260)
                    ) + fadeOut(tween(200))
                }
            ) { entry ->
                val categoryId = entry.arguments?.getLong("categoryId") ?: -1L
                val detailFlow = remember(categoryId) {
                    viewModel.observeCategoryDetail(categoryId)
                }
                val detailState by detailFlow.collectAsStateWithLifecycle(
                    initialValue = CategoryDetailUiState()
                )

                CategoryDetailScreen(
                    state = detailState,
                    onBack = { navController.popBackStack() },
                    onUpdateCategory = viewModel::updateCategory,
                    onDeleteCategory = viewModel::deleteCategory,
                    onTransactionClick = { tx ->
                        editingTransaction = tx
                        prefillCategoryName = tx.category?.name
                        prefillType = tx.transaction.type
                        showAddSheet = true
                    }
                )
            }
        }
    }

    if (showAddSheet) {
        AddTransactionBottomSheet(
            existingCategories = allCategories,
            historySuggestions = historySuggestions,
            editingTransaction = editingTransaction,
            prefillCategoryName = prefillCategoryName,
            prefillType = prefillType,
            prefillDate = prefillDate,
            onDismiss = {
                showAddSheet = false
                editingTransaction = null
            },
            onSave = { editingId, title, amount, type, categoryName, dateMillis, note ->
                viewModel.saveTransaction(
                    editingTransactionId = editingId,
                    title = title,
                    amount = amount,
                    type = type,
                    categoryName = categoryName,
                    dateMillis = dateMillis,
                    note = note
                )
            },
            onDelete = { txId ->
                viewModel.deleteTransaction(txId)
            }
        )
    }
}
