package com.niteni.app.ui.navigation

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.niteni.app.ui.screens.BackupRestoreScreen
import com.niteni.app.ui.screens.CategoryDetailScreen
import com.niteni.app.ui.screens.CategoryManagementScreen
import com.niteni.app.ui.screens.DashboardScreen
import com.niteni.app.ui.screens.ExportReportScreen
import com.niteni.app.ui.screens.OnboardingScreen
import com.niteni.app.ui.screens.SettingsScreen
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniMaroonSoft
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.viewmodel.CategoryDetailUiState
import com.niteni.app.ui.viewmodel.DashboardPeriodMode
import com.niteni.app.ui.viewmodel.NiteniViewModel
import com.google.android.gms.auth.api.identity.Identity
import com.niteni.app.util.DateMetricsCalculator
import com.niteni.app.util.DriveBackupFile
import com.niteni.app.util.DriveUnauthorizedException
import com.niteni.app.util.ExportFormat
import com.niteni.app.util.ExportReportRequest
import com.niteni.app.util.GoogleDriveAuthHelper
import com.niteni.app.util.GoogleDriveBackupClient
import com.niteni.app.util.NiteniBackupManager
import com.niteni.app.util.NiteniBackupPayload
import com.niteni.app.util.ProfilePhotoStorage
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
    const val EXPORT_REPORT = "export_report"
    const val MANAGE_CATEGORIES = "manage_categories"
    const val BACKUP_RESTORE = "backup_restore"

    fun categoryDetail(categoryId: Long): String = "category_detail/$categoryId"
}

private sealed interface PendingDriveAction {
    data object ConnectAndRefresh : PendingDriveAction
    data object Backup : PendingDriveAction
    data class Restore(val file: DriveBackupFile) : PendingDriveAction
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
    val userPreferences by viewModel.userPreferencesState.collectAsStateWithLifecycle()
    val categoryTransactionCounts by viewModel.categoryTransactionCounts.collectAsStateWithLifecycle()
    val totalTransactionCount by viewModel.totalTransactionCount.collectAsStateWithLifecycle()

    var showAddSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionWithCategory?>(null) }
    var prefillCategoryName by remember { mutableStateOf<String?>(null) }
    var prefillType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var prefillDate by remember { mutableStateOf(LocalDate.now()) }

    var pendingSaveRequest by remember { mutableStateOf<ExportReportRequest?>(null) }
    var isExporting by remember { mutableStateOf(false) }
    var isBackupBusy by remember { mutableStateOf(false) }
    var pendingRestorePayload by remember { mutableStateOf<NiteniBackupPayload?>(null) }

    var driveAccessToken by remember { mutableStateOf<String?>(null) }
    var driveBackups by remember { mutableStateOf<List<DriveBackupFile>>(emptyList()) }
    var isLoadingDriveBackups by remember { mutableStateOf(false) }
    var driveErrorMessage by remember { mutableStateOf<String?>(null) }
    var pendingDriveAction by remember { mutableStateOf<PendingDriveAction>(PendingDriveAction.ConnectAndRefresh) }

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

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                ProfilePhotoStorage.saveProfilePhoto(context, uri)
            }
            if (savedPath != null) {
                viewModel.updateProfilePhoto(savedPath)
                snackbarHostState.showSnackbar("Foto profil berhasil diperbarui")
            } else {
                snackbarHostState.showSnackbar("Gagal memproses foto profil")
            }
        }
    }

    val backupSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            isBackupBusy = true
            val result = runCatching {
                val json = withContext(Dispatchers.IO) { viewModel.generateBackupJson() }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Tidak dapat membuka file tujuan")
                }
            }
            isBackupBusy = false
            if (result.isSuccess) {
                viewModel.recordBackupCompleted()
                snackbarHostState.showSnackbar("Backup JSON berhasil disimpan")
            } else {
                snackbarHostState.showSnackbar("Gagal menyimpan backup JSON")
            }
        }
    }

    val backupRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            isBackupBusy = true
            val parseResult = runCatching {
                val content = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("Tidak dapat membaca file")
                }
                NiteniBackupManager.decodeFromJson(content).getOrThrow()
            }
            isBackupBusy = false
            parseResult.onSuccess { payload ->
                pendingRestorePayload = payload
            }.onFailure { err ->
                snackbarHostState.showSnackbar(err.message ?: "File backup JSON tidak valid")
            }
        }
    }

    fun handleDriveTokenReady(token: String, action: PendingDriveAction) {
        driveAccessToken = token
        driveErrorMessage = null
        coroutineScope.launch {
            if (userPreferences.connectedDriveEmail.isNullOrBlank()) {
                val infoResult = withContext(Dispatchers.IO) {
                    GoogleDriveBackupClient.fetchAccountInfo(token)
                }
                infoResult.onSuccess { info ->
                    viewModel.updateConnectedDriveAccount(info.email, info.displayName)
                }
            }

            when (action) {
                PendingDriveAction.ConnectAndRefresh -> {
                    isLoadingDriveBackups = true
                    val listResult = withContext(Dispatchers.IO) {
                        GoogleDriveBackupClient.listBackupFiles(token)
                    }
                    isLoadingDriveBackups = false
                    listResult.onSuccess { files ->
                        driveBackups = files
                        driveErrorMessage = null
                        if (files.isNotEmpty() && userPreferences.lastBackupMillis == null) {
                            viewModel.recordBackupCompleted(files.first().modifiedTimeMillis)
                        }
                    }.onFailure { err ->
                        if (err is DriveUnauthorizedException) {
                            driveAccessToken = null
                        }
                        driveErrorMessage = err.message ?: "Gagal memuat daftar backup Google Drive."
                    }
                }

                PendingDriveAction.Backup -> {
                    isBackupBusy = true
                    val uploadResult = runCatching {
                        val json = withContext(Dispatchers.IO) { viewModel.generateBackupJson() }
                        val fileName = NiteniBackupManager.buildBackupFileName()
                        withContext(Dispatchers.IO) {
                            GoogleDriveBackupClient.uploadBackupFile(token, fileName, json).getOrThrow()
                        }
                    }
                    if (uploadResult.isSuccess) {
                        val uploaded = uploadResult.getOrNull()
                        viewModel.recordBackupCompleted(uploaded?.modifiedTimeMillis ?: System.currentTimeMillis())
                        val refreshed = withContext(Dispatchers.IO) {
                            GoogleDriveBackupClient.listBackupFiles(token)
                        }
                        refreshed.onSuccess { files ->
                            driveBackups = files
                        }
                        isBackupBusy = false
                        snackbarHostState.showSnackbar("Backup berhasil disimpan ke Google Drive")
                    } else {
                        val err = uploadResult.exceptionOrNull()
                        if (err is DriveUnauthorizedException) {
                            driveAccessToken = null
                        }
                        isBackupBusy = false
                        val msg = err?.message ?: "Gagal mengunggah backup ke Google Drive"
                        driveErrorMessage = msg
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                is PendingDriveAction.Restore -> {
                    isBackupBusy = true
                    val downloadResult = runCatching {
                        val content = withContext(Dispatchers.IO) {
                            GoogleDriveBackupClient.downloadBackupFile(token, action.file.id).getOrThrow()
                        }
                        NiteniBackupManager.decodeFromJson(content).getOrThrow()
                    }
                    isBackupBusy = false
                    downloadResult.onSuccess { payload ->
                        pendingRestorePayload = payload
                    }.onFailure { err ->
                        if (err is DriveUnauthorizedException) {
                            driveAccessToken = null
                        }
                        val msg = err.message ?: "Gagal mengunduh file backup dari Google Drive"
                        driveErrorMessage = msg
                        snackbarHostState.showSnackbar(msg)
                    }
                }
            }
        }
    }

    val driveAuthLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            runCatching {
                Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(result.data)
            }.onSuccess { authResult ->
                val token = authResult.accessToken
                if (!token.isNullOrBlank()) {
                    handleDriveTokenReady(token, pendingDriveAction)
                } else {
                    driveErrorMessage = "Token Google Drive tidak tersedia."
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Token Google Drive tidak tersedia")
                    }
                }
            }.onFailure { err ->
                val msg = GoogleDriveAuthHelper.mapAuthErrorMessage(err)
                driveErrorMessage = msg
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(msg)
                }
            }
        } else {
            isLoadingDriveBackups = false
            isBackupBusy = false
        }
    }

    fun requestDriveAuthorization(
        interactive: Boolean,
        action: PendingDriveAction,
        useSavedAccount: Boolean = true
    ) {
        pendingDriveAction = action
        val cachedToken = driveAccessToken
        if (!cachedToken.isNullOrBlank() && action !is PendingDriveAction.ConnectAndRefresh) {
            handleDriveTokenReady(cachedToken, action)
            return
        }
        val targetEmail = if (useSavedAccount) userPreferences.connectedDriveEmail else null
        val authRequest = GoogleDriveAuthHelper.buildAuthorizationRequest(targetEmail)
        if (action is PendingDriveAction.ConnectAndRefresh) {
            isLoadingDriveBackups = true
        }
        Identity.getAuthorizationClient(context)
            .authorize(authRequest)
            .addOnSuccessListener { authResult ->
                if (authResult.hasResolution()) {
                    if (interactive) {
                        val pendingIntent = authResult.pendingIntent
                        if (pendingIntent != null) {
                            val req = IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                            driveAuthLauncher.launch(req)
                        } else {
                            isLoadingDriveBackups = false
                            driveErrorMessage = "Gagal membuka halaman izin Google Drive."
                        }
                    } else {
                        isLoadingDriveBackups = false
                    }
                } else {
                    val token = authResult.accessToken
                    if (!token.isNullOrBlank()) {
                        handleDriveTokenReady(token, action)
                    } else {
                        isLoadingDriveBackups = false
                        if (interactive) {
                            driveErrorMessage = "Token akses Google Drive kosong."
                        }
                    }
                }
            }
            .addOnFailureListener { err ->
                isLoadingDriveBackups = false
                isBackupBusy = false
                val msg = GoogleDriveAuthHelper.mapAuthErrorMessage(err)
                driveErrorMessage = msg
                if (interactive) {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(msg)
                    }
                }
            }
    }

    fun disconnectGoogleDrive() {
        val email = userPreferences.connectedDriveEmail
        if (!email.isNullOrBlank()) {
            val revokeRequest = GoogleDriveAuthHelper.buildRevokeAccessRequest(email)
            Identity.getAuthorizationClient(context).revokeAccess(revokeRequest)
        }
        viewModel.updateConnectedDriveAccount(null, null)
        driveAccessToken = null
        driveBackups = emptyList()
        driveErrorMessage = null
        isLoadingDriveBackups = false
        coroutineScope.launch {
            snackbarHostState.showSnackbar("Akun Google Drive diputuskan")
        }
    }

    LaunchedEffect(currentRoute, userPreferences.connectedDriveEmail) {
        if (currentRoute == NiteniRoutes.BACKUP_RESTORE && !userPreferences.connectedDriveEmail.isNullOrBlank()) {
            requestDriveAuthorization(
                interactive = false,
                action = PendingDriveAction.ConnectAndRefresh,
                useSavedAccount = true
            )
        }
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

    val showFab = currentRoute == NiteniRoutes.DASHBOARD ||
        currentRoute == NiteniRoutes.ANALYTICS ||
        currentRoute?.startsWith("category_detail") == true

    AnimatedContent(
        targetState = userPreferences.hasCompletedOnboarding,
        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
        label = "onboardingTransition"
    ) { hasCompletedOnboarding ->
        if (!hasCompletedOnboarding) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = NiteniCanvas,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { innerPadding ->
                OnboardingScreen(
                    profilePhotoPath = userPreferences.profilePhotoPath,
                    profilePhotoVersion = userPreferences.profilePhotoVersion,
                    onPickProfilePhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemoveProfilePhoto = {
                        coroutineScope.launch {
                            withContext(Dispatchers.IO) {
                                ProfilePhotoStorage.deleteProfilePhoto(context)
                            }
                            viewModel.updateProfilePhoto(null)
                            snackbarHostState.showSnackbar("Foto profil dihapus")
                        }
                    },
                    onComplete = { name ->
                        viewModel.completeOnboarding(name)
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        } else {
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
            if (showFab) {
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
                    },
                    onTogglePrivacyMode = viewModel::togglePrivacyMode,
                    onProfileClick = { navigateTopLevel(NiteniRoutes.SETTINGS) }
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
                    },
                    onSearchQueryChange = viewModel::setMutationSearchQuery,
                    onClearSearchQuery = viewModel::clearMutationSearchQuery
                )
            }

            composable(
                route = NiteniRoutes.SETTINGS,
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(180)) }
            ) {
                SettingsScreen(
                    dashboardState = dashboardState,
                    userPreferences = userPreferences,
                    categoryCount = allCategories.size,
                    totalTransactionCount = totalTransactionCount,
                    onSelectDefaultPeriodMode = viewModel::setDashboardPeriodMode,
                    onTogglePrivacyMode = viewModel::setPrivacyMode,
                    onToggleShowQuickActions = viewModel::setShowQuickActions,
                    onUpdateUserName = { newName ->
                        viewModel.updateUserName(newName)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Profil berhasil disimpan")
                        }
                    },
                    onPickProfilePhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemoveProfilePhoto = {
                        coroutineScope.launch {
                            withContext(Dispatchers.IO) {
                                ProfilePhotoStorage.deleteProfilePhoto(context)
                            }
                            viewModel.updateProfilePhoto(null)
                            snackbarHostState.showSnackbar("Foto profil dihapus")
                        }
                    },
                    onOpenManageCategories = {
                        navController.navigate(NiteniRoutes.MANAGE_CATEGORIES)
                    },
                    onOpenExportReport = {
                        navController.navigate(NiteniRoutes.EXPORT_REPORT)
                    },
                    onOpenBackupRestore = {
                        navController.navigate(NiteniRoutes.BACKUP_RESTORE)
                    },
                    onDeleteAllData = {
                        coroutineScope.launch {
                            withContext(Dispatchers.IO) {
                                viewModel.deleteAllData()
                            }
                            snackbarHostState.showSnackbar("Semua data transaksi berhasil dihapus")
                        }
                    }
                )
            }

            composable(
                route = NiteniRoutes.EXPORT_REPORT,
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(260)
                    ) + fadeIn(tween(200))
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(240)
                    ) + fadeOut(tween(180))
                },
                popEnterTransition = { fadeIn(tween(180)) },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(240)
                    ) + fadeOut(tween(180))
                }
            ) {
                ExportReportScreen(
                    dashboardState = dashboardState,
                    isExporting = isExporting,
                    onBack = { navController.popBackStack() },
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
                route = NiteniRoutes.MANAGE_CATEGORIES,
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(260)
                    ) + fadeIn(tween(200))
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(240)
                    ) + fadeOut(tween(180))
                },
                popEnterTransition = { fadeIn(tween(180)) },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(240)
                    ) + fadeOut(tween(180))
                }
            ) {
                CategoryManagementScreen(
                    categories = allCategories,
                    transactionCounts = categoryTransactionCounts,
                    onBack = { navController.popBackStack() },
                    onCreateCategory = { name, type, colorHex, iconName ->
                        viewModel.createCategory(name, type, colorHex, iconName) { created ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    if (created) "Kategori \"$name\" ditambahkan"
                                    else "Kategori \"$name\" sudah ada"
                                )
                            }
                        }
                    },
                    onUpdateCategory = { cat, newName, newColorHex, newIconName ->
                        viewModel.updateCategory(cat, newName, newColorHex, newIconName)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Kategori diperbarui")
                        }
                    },
                    onDeleteCategory = { cat ->
                        viewModel.deleteCategory(cat)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Kategori \"${cat.name}\" dihapus")
                        }
                    }
                )
            }

            composable(
                route = NiteniRoutes.BACKUP_RESTORE,
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(260)
                    ) + fadeIn(tween(200))
                },
                exitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(240)
                    ) + fadeOut(tween(180))
                },
                popEnterTransition = { fadeIn(tween(180)) },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(240)
                    ) + fadeOut(tween(180))
                }
            ) {
                BackupRestoreScreen(
                    categoryCount = allCategories.size,
                    totalTransactionCount = totalTransactionCount,
                    lastBackupMillis = userPreferences.lastBackupMillis,
                    connectedDriveEmail = userPreferences.connectedDriveEmail,
                    connectedDriveName = userPreferences.connectedDriveName,
                    driveBackups = driveBackups,
                    isLoadingDriveBackups = isLoadingDriveBackups,
                    driveErrorMessage = driveErrorMessage,
                    isBusy = isBackupBusy,
                    onBack = { navController.popBackStack() },
                    onConnectGoogleDrive = {
                        requestDriveAuthorization(
                            interactive = true,
                            action = PendingDriveAction.ConnectAndRefresh,
                            useSavedAccount = false
                        )
                    },
                    onDisconnectGoogleDrive = ::disconnectGoogleDrive,
                    onRefreshDriveBackups = {
                        requestDriveAuthorization(
                            interactive = true,
                            action = PendingDriveAction.ConnectAndRefresh,
                            useSavedAccount = true
                        )
                    },
                    onBackupToGoogleDrive = {
                        requestDriveAuthorization(
                            interactive = true,
                            action = PendingDriveAction.Backup,
                            useSavedAccount = true
                        )
                    },
                    onRestoreFromDriveFile = { file ->
                        requestDriveAuthorization(
                            interactive = true,
                            action = PendingDriveAction.Restore(file),
                            useSavedAccount = true
                        )
                    },
                    onSaveBackupJson = {
                        backupSaveLauncher.launch(NiteniBackupManager.buildBackupFileName())
                    },
                    onRestoreFromJson = {
                        backupRestoreLauncher.launch(
                            arrayOf("application/json", "text/plain", "*/*")
                        )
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

    pendingRestorePayload?.let { payload ->
        val backupTimeText = DateMetricsCalculator.formatBackupTimestampId(payload.exportedAtMillis)
        AlertDialog(
            onDismissRequest = { pendingRestorePayload = null },
            containerColor = NiteniSurface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Pulihkan Data Backup?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NiteniInk
                )
            },
            text = {
                Text(
                    text = "Ditemukan ${payload.categories.size} kategori dan ${payload.transactions.size} transaksi dari backup $backupTimeText.\n\nData saat ini akan digantikan dengan isi file backup ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NiteniInkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toRestore = payload
                        pendingRestorePayload = null
                        coroutineScope.launch {
                            isBackupBusy = true
                            val result = runCatching {
                                withContext(Dispatchers.IO) {
                                    viewModel.restoreBackup(toRestore)
                                }
                            }
                            isBackupBusy = false
                            snackbarHostState.showSnackbar(
                                if (result.isSuccess) {
                                    "Berhasil memulihkan ${toRestore.transactions.size} transaksi"
                                } else {
                                    "Gagal memulihkan data backup"
                                }
                            )
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NiteniIncome,
                        contentColor = Color.White
                    )
                ) {
                    Text("Pulihkan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestorePayload = null }) {
                    Text("Batal", color = NiteniInkSecondary)
                }
            }
        )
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
