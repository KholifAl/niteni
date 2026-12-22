package com.niteni.app.ui.viewmodel

import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.util.DailyDivisorInfo
import java.time.LocalDate
import java.time.YearMonth

enum class DashboardPeriodMode(val label: String) {
    DAILY("Harian"),
    MONTHLY("Bulanan")
}

enum class MutationFilter(val label: String) {
    ALL("Semua"),
    EXPENSE("Pengeluaran"),
    INCOME("Pemasukan")
}

data class CategorySummaryItem(
    val category: CategoryEntity?,
    val displayName: String,
    val colorHex: String,
    val iconName: String,
    val transactionCount: Int,
    val totalAmount: Long,
    val percentage: Float
)

data class AutocompleteSuggestion(
    val title: String,
    val amount: Long,
    val type: TransactionType,
    val categoryName: String,
    val categoryColorHex: String
)

data class DateGroupedTransactions(
    val dateKey: LocalDate,
    val headerLabel: String,
    val dayTotalExpense: Long,
    val dayTotalIncome: Long,
    val items: List<TransactionWithCategory>
)

data class DayActivityIndicator(
    val hasExpense: Boolean = false,
    val hasIncome: Boolean = false
) {
    val hasAny: Boolean get() = hasExpense || hasIncome
}

data class DashboardUiState(
    val periodMode: DashboardPeriodMode = DashboardPeriodMode.DAILY,
    val selectedMonth: YearMonth = YearMonth.now(),
    val monthLabel: String = "",
    val totalExpense: Long = 0L,
    val totalIncome: Long = 0L,
    val netBalance: Long = 0L,
    val dailyExpenseAverage: Long = 0L,
    val dailyIncomeAverage: Long = 0L,
    val dailyDivisorInfo: DailyDivisorInfo = DailyDivisorInfo(1, ""),
    val selectedCategoryType: TransactionType = TransactionType.EXPENSE,
    val categorySummaries: List<CategorySummaryItem> = emptyList(),
    val monthTransactions: List<TransactionWithCategory> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val dateLabel: String = "",
    val isTodaySelected: Boolean = true,
    val dailyTotalExpense: Long = 0L,
    val dailyTotalIncome: Long = 0L,
    val dailyNetBalance: Long = 0L,
    val dailyTransactions: List<TransactionWithCategory> = emptyList(),
    val weekActivityIndicators: Map<LocalDate, DayActivityIndicator> = emptyMap(),
    val userName: String = "",
    val profilePhotoPath: String? = null,
    val profilePhotoVersion: Long = 0L,
    val isPrivacyMode: Boolean = false,
    val showQuickActions: Boolean = false,
    val isLoading: Boolean = true
)

data class AnalyticsUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val monthLabel: String = "",
    val chartType: TransactionType = TransactionType.EXPENSE,
    val chartTotal: Long = 0L,
    val chartSlices: List<CategorySummaryItem> = emptyList(),
    val selectedCategoryKey: Long? = null,
    val selectedSliceIndex: Int? = null,
    val selectedCategorySlice: CategorySummaryItem? = null,
    val totalExpense: Long = 0L,
    val totalIncome: Long = 0L,
    val dailyExpenseAverage: Long = 0L,
    val dailyIncomeAverage: Long = 0L,
    val dailyDivisorInfo: DailyDivisorInfo = DailyDivisorInfo(1, ""),
    val mutationFilter: MutationFilter = MutationFilter.ALL,
    val searchQuery: String = "",
    val isPrivacyMode: Boolean = false,
    val allMonthTransactions: List<TransactionWithCategory> = emptyList(),
    val filteredTransactions: List<TransactionWithCategory> = emptyList(),
    val groupedMutations: List<DateGroupedTransactions> = emptyList(),
    val isLoading: Boolean = true
)

data class CategoryDetailUiState(
    val category: CategoryEntity? = null,
    val selectedMonth: YearMonth = YearMonth.now(),
    val monthLabel: String = "",
    val totalAmount: Long = 0L,
    val transactionCount: Int = 0,
    val percentageOfMonthType: Float = 0f,
    val groupedTransactions: List<DateGroupedTransactions> = emptyList(),
    val isPrivacyMode: Boolean = false,
    val isLoading: Boolean = true
)
