package com.niteni.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.data.preferences.UserPreferences
import com.niteni.app.data.preferences.UserPreferencesRepository
import com.niteni.app.data.repository.NiteniRepository
import com.niteni.app.util.DateMetricsCalculator
import com.niteni.app.util.NiteniBackupManager
import com.niteni.app.util.NiteniBackupPayload
import com.niteni.app.util.TransactionSearchMatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

@OptIn(ExperimentalCoroutinesApi::class)
class NiteniViewModel(
    private val repository: NiteniRepository,
    private val userPreferences: UserPreferencesRepository
) : ViewModel() {

    val userPreferencesState: StateFlow<UserPreferences> = userPreferences.preferences

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth: StateFlow<YearMonth> = _selectedMonth.asStateFlow()

    private val _dashboardPeriodMode = MutableStateFlow(userPreferences.preferences.value.defaultPeriodMode)
    private val _selectedDate = MutableStateFlow(LocalDate.now())

    private val _dashboardCategoryType = MutableStateFlow(TransactionType.EXPENSE)
    private val _analyticsChartType = MutableStateFlow(TransactionType.EXPENSE)
    private val _mutationFilter = MutableStateFlow(MutationFilter.ALL)
    private val _mutationSearchQuery = MutableStateFlow("")
    private val _selectedAnalyticsCategoryKey = MutableStateFlow<Long?>(null)

    private val monthTransactions: Flow<List<TransactionWithCategory>> =
        _selectedMonth.flatMapLatest { month ->
            val (start, end) = DateMetricsCalculator.monthDateRangeMillis(month)
            repository.observeTransactionsInRange(start, end)
        }

    private val dayTransactions: Flow<List<TransactionWithCategory>> =
        _selectedDate.flatMapLatest { date ->
            val (start, end) = DateMetricsCalculator.dayDateRangeMillis(date)
            repository.observeTransactionsInRange(start, end)
        }

    private val weekActivityIndicatorsFlow: Flow<Map<LocalDate, DayActivityIndicator>> =
        _selectedDate
            .map { it.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }
            .distinctUntilChanged()
            .flatMapLatest { weekStart ->
                val (start, end) = DateMetricsCalculator.weekDateRangeMillis(weekStart)
                repository.observeTransactionsInRange(start, end)
            }
            .map { txList ->
                val map = HashMap<LocalDate, DayActivityIndicator>()
                for (item in txList) {
                    val date = DateMetricsCalculator.millisToLocalDate(item.transaction.dateMillis)
                    val prev = map[date] ?: DayActivityIndicator()
                    map[date] = if (item.transaction.type == TransactionType.EXPENSE) {
                        prev.copy(hasExpense = true)
                    } else {
                        prev.copy(hasIncome = true)
                    }
                }
                map
            }

    val allCategories: StateFlow<List<CategoryEntity>> =
        repository.observeAllCategories()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val allTransactionsFlow: Flow<List<TransactionWithCategory>> =
        repository.observeAllTransactions()

    val categoryTransactionCounts: StateFlow<Map<Long, Int>> =
        allTransactionsFlow
            .map { list ->
                list.mapNotNull { it.transaction.categoryId }
                    .groupingBy { it }
                    .eachCount()
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val totalTransactionCount: StateFlow<Int> =
        allTransactionsFlow
            .map { it.size }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val historySuggestions: StateFlow<List<AutocompleteSuggestion>> =
        allTransactionsFlow
            .map { list ->
                val seen = LinkedHashMap<String, AutocompleteSuggestion>()
                for (item in list) {
                    val key = item.transaction.title.trim().lowercase()
                    if (key.isNotEmpty() && !seen.containsKey(key)) {
                        seen[key] = AutocompleteSuggestion(
                            title = item.transaction.title.trim(),
                            amount = item.transaction.amount,
                            type = item.transaction.type,
                            categoryName = item.category?.name ?: "Lainnya",
                            categoryColorHex = item.category?.colorHex ?: "#EFE7DC"
                        )
                    }
                }
                seen.values.toList()
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val monthlyDashboardFlow = combine(
        _selectedMonth,
        _dashboardCategoryType,
        monthTransactions
    ) { month, categoryType, transactions ->
        Triple(month, categoryType, transactions)
    }

    private val dailyDashboardFlow = combine(
        _dashboardPeriodMode,
        _selectedDate,
        dayTransactions
    ) { mode, date, transactions ->
        Triple(mode, date, transactions)
    }

    val dashboardState: StateFlow<DashboardUiState> =
        combine(
            monthlyDashboardFlow,
            dailyDashboardFlow,
            weekActivityIndicatorsFlow,
            userPreferences.preferences
        ) { (month, categoryType, transactions), (periodMode, selectedDate, dayTx), weekIndicators, prefs ->
            val today = LocalDate.now()
            val divisorInfo = DateMetricsCalculator.calculateDailyDivisor(month, today)
            val totalExpense = transactions
                .filter { it.transaction.type == TransactionType.EXPENSE }
                .sumOf { it.transaction.amount }
            val totalIncome = transactions
                .filter { it.transaction.type == TransactionType.INCOME }
                .sumOf { it.transaction.amount }

            val dailyExpense = dayTx
                .filter { it.transaction.type == TransactionType.EXPENSE }
                .sumOf { it.transaction.amount }
            val dailyIncome = dayTx
                .filter { it.transaction.type == TransactionType.INCOME }
                .sumOf { it.transaction.amount }

            val summaries = buildCategorySummaries(transactions, categoryType)

            DashboardUiState(
                periodMode = periodMode,
                selectedMonth = month,
                monthLabel = DateMetricsCalculator.formatMonthYearId(month),
                totalExpense = totalExpense,
                totalIncome = totalIncome,
                netBalance = totalIncome - totalExpense,
                dailyExpenseAverage = DateMetricsCalculator.dailyAverage(totalExpense, divisorInfo.divisorDays),
                dailyIncomeAverage = DateMetricsCalculator.dailyAverage(totalIncome, divisorInfo.divisorDays),
                dailyDivisorInfo = divisorInfo,
                selectedCategoryType = categoryType,
                categorySummaries = summaries,
                monthTransactions = transactions,
                selectedDate = selectedDate,
                dateLabel = DateMetricsCalculator.formatFullDateId(selectedDate, today),
                isTodaySelected = selectedDate == today,
                dailyTotalExpense = dailyExpense,
                dailyTotalIncome = dailyIncome,
                dailyNetBalance = dailyIncome - dailyExpense,
                dailyTransactions = dayTx,
                weekActivityIndicators = weekIndicators,
                userName = prefs.userName,
                profilePhotoPath = prefs.profilePhotoPath,
                profilePhotoVersion = prefs.profilePhotoVersion,
                isPrivacyMode = prefs.isPrivacyMode,
                showQuickActions = prefs.showQuickActions,
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardUiState(
                periodMode = userPreferences.preferences.value.defaultPeriodMode,
                selectedMonth = YearMonth.now(),
                monthLabel = DateMetricsCalculator.formatMonthYearId(YearMonth.now()),
                selectedDate = LocalDate.now(),
                dateLabel = DateMetricsCalculator.formatFullDateId(LocalDate.now()),
                userName = userPreferences.preferences.value.userName,
                profilePhotoPath = userPreferences.preferences.value.profilePhotoPath,
                profilePhotoVersion = userPreferences.preferences.value.profilePhotoVersion,
                isPrivacyMode = userPreferences.preferences.value.isPrivacyMode,
                showQuickActions = userPreferences.preferences.value.showQuickActions
            )
        )

    private val analyticsFilterFlow = combine(
        _analyticsChartType,
        _mutationFilter,
        _selectedAnalyticsCategoryKey,
        _mutationSearchQuery
    ) { chartType, mutationFilter, selectedCategoryKey, searchQuery ->
        AnalyticsFilterInput(
            chartType = chartType,
            mutationFilter = mutationFilter,
            selectedCategoryKey = selectedCategoryKey,
            searchQuery = searchQuery
        )
    }

    val analyticsState: StateFlow<AnalyticsUiState> =
        combine(
            _selectedMonth,
            analyticsFilterFlow,
            monthTransactions,
            userPreferences.preferences
        ) { month, filterInput, transactions, prefs ->
            val chartType = filterInput.chartType
            val mutationFilter = filterInput.mutationFilter
            val selectedCategoryKey = filterInput.selectedCategoryKey
            val searchQuery = filterInput.searchQuery

            val today = LocalDate.now()
            val divisorInfo = DateMetricsCalculator.calculateDailyDivisor(month, today)
            val totalExpense = transactions
                .filter { it.transaction.type == TransactionType.EXPENSE }
                .sumOf { it.transaction.amount }
            val totalIncome = transactions
                .filter { it.transaction.type == TransactionType.INCOME }
                .sumOf { it.transaction.amount }

            val chartSlices = buildCategorySummaries(transactions, chartType)
            val chartTotal = if (chartType == TransactionType.EXPENSE) totalExpense else totalIncome

            val matchedIndex = selectedCategoryKey?.let { key ->
                chartSlices.indexOfFirst { (it.category?.id ?: -1L) == key }.takeIf { it >= 0 }
            }
            val selectedSlice = matchedIndex?.let { chartSlices.getOrNull(it) }
            val activeCategoryKey = if (selectedSlice != null) selectedCategoryKey else null

            val baseFilteredMutations = if (activeCategoryKey != null) {
                transactions.filter {
                    it.transaction.type == chartType && (it.category?.id ?: -1L) == activeCategoryKey
                }
            } else {
                when (mutationFilter) {
                    MutationFilter.ALL -> transactions
                    MutationFilter.EXPENSE -> transactions.filter { it.transaction.type == TransactionType.EXPENSE }
                    MutationFilter.INCOME -> transactions.filter { it.transaction.type == TransactionType.INCOME }
                }
            }

            val filteredMutations = if (searchQuery.isBlank()) {
                baseFilteredMutations
            } else {
                baseFilteredMutations.filter { TransactionSearchMatcher.matches(it, searchQuery) }
            }

            AnalyticsUiState(
                selectedMonth = month,
                monthLabel = DateMetricsCalculator.formatMonthYearId(month),
                chartType = chartType,
                chartTotal = chartTotal,
                chartSlices = chartSlices,
                selectedCategoryKey = activeCategoryKey,
                selectedSliceIndex = matchedIndex,
                selectedCategorySlice = selectedSlice,
                totalExpense = totalExpense,
                totalIncome = totalIncome,
                dailyExpenseAverage = DateMetricsCalculator.dailyAverage(totalExpense, divisorInfo.divisorDays),
                dailyIncomeAverage = DateMetricsCalculator.dailyAverage(totalIncome, divisorInfo.divisorDays),
                dailyDivisorInfo = divisorInfo,
                mutationFilter = mutationFilter,
                searchQuery = searchQuery,
                isPrivacyMode = prefs.isPrivacyMode,
                allMonthTransactions = transactions,
                filteredTransactions = filteredMutations,
                groupedMutations = groupTransactionsByDate(filteredMutations, today),
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AnalyticsUiState(
                selectedMonth = YearMonth.now(),
                monthLabel = DateMetricsCalculator.formatMonthYearId(YearMonth.now()),
                isPrivacyMode = userPreferences.preferences.value.isPrivacyMode,
                showQuickActions = userPreferences.preferences.value.showQuickActions
            )
        )

    fun observeCategoryDetail(categoryId: Long): Flow<CategoryDetailUiState> {
        return combine(
            repository.observeCategoryById(categoryId),
            _selectedMonth,
            monthTransactions,
            userPreferences.preferences
        ) { category, month, allMonthTx, prefs ->
            val today = LocalDate.now()
            val categoryTx = allMonthTx.filter { it.transaction.categoryId == categoryId }
            val totalCategoryAmount = categoryTx.sumOf { it.transaction.amount }
            val typeTotal = if (category != null) {
                allMonthTx
                    .filter { it.transaction.type == category.type }
                    .sumOf { it.transaction.amount }
            } else {
                0L
            }
            val pct = if (typeTotal > 0L) (totalCategoryAmount.toFloat() / typeTotal.toFloat()) * 100f else 0f

            CategoryDetailUiState(
                category = category,
                selectedMonth = month,
                monthLabel = DateMetricsCalculator.formatMonthYearId(month),
                totalAmount = totalCategoryAmount,
                transactionCount = categoryTx.size,
                percentageOfMonthType = pct,
                groupedTransactions = groupTransactionsByDate(categoryTx, today),
                isPrivacyMode = prefs.isPrivacyMode,
                showQuickActions = prefs.showQuickActions,
                isLoading = false
            )
        }
    }

    fun previousMonth() {
        _selectedMonth.value = _selectedMonth.value.minusMonths(1)
        _selectedAnalyticsCategoryKey.value = null
    }

    fun nextMonth() {
        _selectedMonth.value = _selectedMonth.value.plusMonths(1)
        _selectedAnalyticsCategoryKey.value = null
    }

    fun setDashboardPeriodMode(mode: DashboardPeriodMode) {
        _dashboardPeriodMode.value = mode
        userPreferences.setDefaultPeriodMode(mode)
    }

    fun previousDay() {
        val newDate = _selectedDate.value.minusDays(1)
        _selectedDate.value = newDate
        _selectedMonth.value = YearMonth.from(newDate)
    }

    fun nextDay() {
        val newDate = _selectedDate.value.plusDays(1)
        _selectedDate.value = newDate
        _selectedMonth.value = YearMonth.from(newDate)
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        _selectedMonth.value = YearMonth.from(date)
    }

    fun jumpToToday() {
        val today = LocalDate.now()
        _selectedDate.value = today
        _selectedMonth.value = YearMonth.from(today)
    }

    fun setDashboardCategoryType(type: TransactionType) {
        _dashboardCategoryType.value = type
    }

    fun setAnalyticsChartType(type: TransactionType) {
        _analyticsChartType.value = type
        _selectedAnalyticsCategoryKey.value = null
    }

    fun setMutationFilter(filter: MutationFilter) {
        _mutationFilter.value = filter
        _selectedAnalyticsCategoryKey.value = null
    }

    fun setMutationSearchQuery(query: String) {
        _mutationSearchQuery.value = query
    }

    fun clearMutationSearchQuery() {
        _mutationSearchQuery.value = ""
    }

    fun togglePrivacyMode() {
        userPreferences.togglePrivacyMode()
    }

    fun setPrivacyMode(enabled: Boolean) {
        userPreferences.setPrivacyMode(enabled)
    }

    fun setShowQuickActions(enabled: Boolean) {
        userPreferences.setShowQuickActions(enabled)
    }

    fun updateConnectedDriveAccount(email: String?, displayName: String? = null) {
        userPreferences.setConnectedDriveAccount(email, displayName)
    }

    fun updateUserName(name: String) {
        userPreferences.setUserName(name)
    }

    fun updateProfilePhoto(path: String?) {
        userPreferences.setProfilePhoto(path)
    }

    fun recordBackupCompleted(millis: Long = System.currentTimeMillis()) {
        userPreferences.setLastBackupMillis(millis)
    }

    fun toggleAnalyticsCategory(categoryKey: Long?) {
        _selectedAnalyticsCategoryKey.value = if (
            categoryKey == null || _selectedAnalyticsCategoryKey.value == categoryKey
        ) {
            null
        } else {
            categoryKey
        }
    }

    fun clearAnalyticsCategoryFilter() {
        _selectedAnalyticsCategoryKey.value = null
    }

    fun saveTransaction(
        editingTransactionId: Long?,
        title: String,
        amount: Long,
        type: TransactionType,
        categoryName: String,
        dateMillis: Long,
        note: String
    ) {
        if (amount <= 0L) return
        viewModelScope.launch {
            repository.saveTransactionWithSmartCategory(
                editingTransactionId = editingTransactionId,
                title = title,
                amount = amount,
                type = type,
                categoryNameInput = categoryName,
                dateMillis = dateMillis,
                note = note
            )
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun createCategory(
        name: String,
        type: TransactionType,
        colorHex: String,
        iconName: String,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            val created = repository.createCategory(
                name = name,
                type = type,
                colorHex = colorHex,
                iconName = iconName
            )
            onResult(created)
        }
    }

    fun updateCategory(
        category: CategoryEntity,
        newName: String,
        newColorHex: String,
        newIconName: String
    ) {
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            repository.updateCategory(
                category.copy(
                    name = cleanName,
                    colorHex = newColorHex,
                    iconName = newIconName
                )
            )
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    suspend fun generateBackupJson(): String {
        val payload = repository.buildBackupPayload(userPreferences.preferences.value.userName)
        return NiteniBackupManager.encodeToJson(payload)
    }

    suspend fun restoreBackup(payload: NiteniBackupPayload) {
        repository.restoreFromBackup(payload)
        if (payload.userName.isNotBlank()) {
            userPreferences.setUserName(payload.userName)
        }
    }

    suspend fun deleteAllData() {
        repository.deleteAllData(restoreDefaultCategories = true)
        userPreferences.setLastBackupMillis(null)
    }

    private fun buildCategorySummaries(
        transactions: List<TransactionWithCategory>,
        type: TransactionType
    ): List<CategorySummaryItem> {
        val filtered = transactions.filter { it.transaction.type == type }
        val totalOfType = filtered.sumOf { it.transaction.amount }
        if (filtered.isEmpty()) return emptyList()

        return filtered
            .groupBy { it.category?.id ?: -1L }
            .map { (_, items) ->
                val cat = items.firstOrNull()?.category
                val sum = items.sumOf { it.transaction.amount }
                val pct = if (totalOfType > 0L) (sum.toFloat() / totalOfType.toFloat()) * 100f else 0f
                CategorySummaryItem(
                    category = cat,
                    displayName = cat?.name ?: "Tanpa Kategori",
                    colorHex = cat?.colorHex ?: "#EFE7DC",
                    iconName = cat?.iconName ?: "tag",
                    transactionCount = items.size,
                    totalAmount = sum,
                    percentage = pct
                )
            }
            .sortedByDescending { it.totalAmount }
    }

    private fun groupTransactionsByDate(
        transactions: List<TransactionWithCategory>,
        today: LocalDate
    ): List<DateGroupedTransactions> {
        if (transactions.isEmpty()) return emptyList()

        return transactions
            .groupBy { DateMetricsCalculator.millisToLocalDate(it.transaction.dateMillis) }
            .entries
            .sortedByDescending { it.key }
            .map { (date, items) ->
                val expenseSum = items
                    .filter { it.transaction.type == TransactionType.EXPENSE }
                    .sumOf { it.transaction.amount }
                val incomeSum = items
                    .filter { it.transaction.type == TransactionType.INCOME }
                    .sumOf { it.transaction.amount }

                DateGroupedTransactions(
                    dateKey = date,
                    headerLabel = DateMetricsCalculator.formatDateHeaderId(date, today),
                    dayTotalExpense = expenseSum,
                    dayTotalIncome = incomeSum,
                    items = items
                )
            }
    }
}

private data class AnalyticsFilterInput(
    val chartType: TransactionType,
    val mutationFilter: MutationFilter,
    val selectedCategoryKey: Long?,
    val searchQuery: String
)

class NiteniViewModelFactory(
    private val repository: NiteniRepository,
    private val userPreferences: UserPreferencesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NiteniViewModel::class.java)) {
            return NiteniViewModel(repository, userPreferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
