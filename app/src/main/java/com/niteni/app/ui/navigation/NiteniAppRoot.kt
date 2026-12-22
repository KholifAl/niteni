package com.niteni.app.ui.navigation

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
import com.niteni.app.ui.screens.SettingsScreen
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniMaroonSoft
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.viewmodel.CategoryDetailUiState
import com.niteni.app.ui.viewmodel.DashboardPeriodMode
import com.niteni.app.ui.viewmodel.NiteniViewModel
import com.niteni.app.util.ExportFormat
import com.niteni.app.util.ExportReportRequest
import com.niteni.app.util.TransactionReportExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

private object NiteniRoutes {
    const val DASHBOARD = "dashboard"
    const val ANALYTICS = "analytics"
    const val SETTINGS = "settings"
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
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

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

    var pendingSaveRequest by remember { mutableStateOf<ExportReportRequest?>(null) }
    var isExporting by remember { mutableStateOf(false) }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun writeToSelectedUri(uri: android.net.Uri?, format: ExportFormat) {
        val request = pendingSaveRequest
        pendingSaveRequest = null
        if (uri == null || request == null) return

        coroutineScope.launch {
            isExporting = true
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        TransactionReportExporter.writeReport(request, format, out)
                    } ?: error("Tidak dapat membuka file tujuan")
                }
            }
            isExporting = false
            val message = if (result.isSuccess) {
                "Laporan ${format.label} berhasil disimpan"
            } else {
                "Gagal menyimpan ${format.label}"
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    val pdfSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.PDF.mimeType)
    ) { uri ->
        writeToSelectedUri(uri, ExportFormat.PDF)
    }

    val excelSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(ExportFormat.EXCEL.mimeType)
    ) { uri ->
        writeToSelectedUri(uri, ExportFormat.EXCEL)
    }

    fun launchSaveToDevice(request: ExportReportRequest, format: ExportFormat) {
        pendingSaveRequest = request
        val fileName = "${request.fileBaseName}.${format.extension}"
        when (format) {
            ExportFormat.PDF -> pdfSaveLauncher.launch(fileName)
            ExportFormat.EXCEL -> excelSaveLauncher.launch(fileName)
        }
    }

    fun launchShareFile(request: ExportReportRequest, format: ExportFormat) {
        coroutineScope.launch {
            isExporting = true
            val shareResult = runCatching {
                val uri = withContext(Dispatchers.IO) {
                    TransactionReportExporter.writeToCacheForSharing(context, request, format)
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = format.mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "${request.title} - ${request.periodLabel}")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan ${format.label}"))
            }
            isExporting = false
            if (shareResult.isFailure) {
                snackbarHostState.showSnackbar("Gagal membagikan laporan ${format.label}")
            }
        }
    }

    val bottomDestinations = remember {
        listOf(
            BottomNavDestination(NiteniRoutes.DASHBOARD, "Beranda", Icons.Rounded.Home),
            BottomNavDestination(NiteniRoutes.ANALYTICS, "Analisis", Icons.Rounded.DonutLarge),
            BottomNavDestination(NiteniRoutes.SETTINGS, "Pengaturan", Icons.Rounded.Settings)
        )
    }

    val isTopLevelTab = currentRoute == NiteniRoutes.DASHBOARD ||
        currentRoute == NiteniRoutes.ANALYTICS ||
        currentRoute == NiteniRoutes.SETTINGS

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NiteniCanvas,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (isTopLevelTab) {
                NiteniFloatingBottomBar(
                    destinations = bottomDestinations,
                    currentRoute = currentRoute,
                    onSelect = ::navigateTopLevel
                )
            }
        },
        floatingActionButton = {
            if (currentRoute != NiteniRoutes.SETTINGS) {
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
                    containerColor = NiteniMaroon,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 6.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Catat transaksi baru"
                    )
                }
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
                    onQuickAddClick = { txType ->
                        editingTransaction = null
                        prefillCategoryName = null
                        prefillType = txType
                        prefillDate = if (dashboardState.periodMode == DashboardPeriodMode.DAILY) {
                            dashboardState.selectedDate
                        } else {
                            LocalDate.now()
                        }
                        showAddSheet = true
                    },
                    onOpenAnalyticsClick = {
                        navigateTopLevel(NiteniRoutes.ANALYTICS)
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
                    onToggleCategorySlice = viewModel::toggleAnalyticsCategory,
                    onClearCategoryFilter = viewModel::clearAnalyticsCategoryFilter,
                    onTransactionClick = { tx ->
                        editingTransaction = tx
                        prefillCategoryName = tx.category?.name
                        prefillType = tx.transaction.type
                        showAddSheet = true
                    }
                )
            }

            composable(
                route = NiteniRoutes.SETTINGS,
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(180)) }
            ) {
                SettingsScreen(
                    dashboardState = dashboardState,
                    categoryCount = allCategories.size,
                    isExporting = isExporting,
                    onSelectDefaultPeriodMode = viewModel::setDashboardPeriodMode,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onPreviousDay = viewModel::previousDay,
                    onNextDay = viewModel::nextDay,
                    onSelectDate = viewModel::selectDate,
                    onSaveReport = ::launchSaveToDevice,
                    onShareReport = ::launchShareFile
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

@Composable
private fun NiteniFloatingBottomBar(
    destinations: List<BottomNavDestination>,
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            color = NiteniSurface,
            border = BorderStroke(1.dp, NiteniBorder),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (selected) NiteniMaroonSoft else Color.Transparent)
                            .clickable { onSelect(dest.route) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = dest.icon,
                            contentDescription = dest.label,
                            tint = if (selected) NiteniMaroon else NiteniInkMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) NiteniMaroon else NiteniInkMuted
                        )
                    }
                }
            }
        }
    }
}
