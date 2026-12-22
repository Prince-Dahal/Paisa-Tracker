package com.example.paisatracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paisatracker.ui.components.CategorySpendItem
import com.example.paisatracker.ui.components.getCategoryDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class ExpenseViewModel(
    private val repository: ExpenseRepository,
    private val expenseNotifier: ExpenseNotifier,
    private val monthlyBudgetStore: MonthlyBudgetStore,
) : ViewModel() {
    val expenses: StateFlow<List<ExpenseEntity>> = repository.expensesNewestFirst()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val monthlyTotalPaisa: StateFlow<Long> =
        repository.monthlyExpenses(currentMonthStart(), nextMonthStart())
            .map { items -> items.fold(0L) { total, expense -> total + expense.amountPaisa } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val monthlyBudgetPaisa: StateFlow<Long> = monthlyBudgetStore.monthlyBudgetPaisa

    // Search and Filters State
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<String?>(null)
    val selectedSourceApp = MutableStateFlow<String?>(null)

    // Filtered Expenses
    val filteredExpenses: StateFlow<List<ExpenseEntity>> = combine(
        expenses,
        searchQuery,
        selectedCategory,
        selectedSourceApp
    ) { list, query, category, sourceApp ->
        list.filter { expense ->
            val matchesQuery = query.isBlank() ||
                    expense.title.contains(query, ignoreCase = true) ||
                    expense.category.contains(query, ignoreCase = true) ||
                    expense.sourceApp.contains(query, ignoreCase = true)
            val matchesCategory = category == null || category.lowercase() == "all" ||
                    expense.category.equals(category, ignoreCase = true)
            val matchesSource = sourceApp == null || sourceApp.lowercase() == "all" ||
                    expense.sourceApp.equals(sourceApp, ignoreCase = true)
            matchesQuery && matchesCategory && matchesSource
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Category Breakdown Items for Donut Chart
    val categoryBreakdown: StateFlow<List<CategorySpendItem>> = expenses.map { list ->
        list.groupBy { it.category }
            .map { (catName, catList) ->
                val sum = catList.fold(0L) { acc, item -> acc + item.amountPaisa }
                val (_, catColor) = getCategoryDetails(catName)
                CategorySpendItem(
                    categoryName = catName,
                    amountPaisa = sum,
                    color = catColor
                )
            }
            .sortedByDescending { it.amountPaisa }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Monthly Trend Points for Curve Chart (Grouping expenses into 7 recent buckets/days)
    val monthlyTrendPoints: StateFlow<List<Float>> = expenses.map { list ->
        if (list.isEmpty()) {
            listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f)
        } else {
            // Group by day of month or slice into 7 buckets
            val sorted = list.sortedBy { it.timeMillis }
            val now = System.currentTimeMillis()
            val dayMs = 24 * 60 * 60 * 1000L
            (6 downTo 0).map { dayOffset ->
                val dayStart = now - (dayOffset * dayMs)
                val dayEnd = dayStart + dayMs
                val daySum = sorted
                    .filter { it.timeMillis in dayStart until dayEnd }
                    .fold(0L) { acc, item -> acc + item.amountPaisa }
                daySum.toFloat() / 100f // In Rupees
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f))

    fun updateMonthlyBudget(amountPaisa: Long) {
        monthlyBudgetStore.setMonthlyBudgetPaisa(amountPaisa)
    }

    fun addManualExpense(title: String, amountPaisa: Long, category: String = "Personal") {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (repository.addManual(title, amountPaisa, now, category)) {
                val monthlyTotal = repository.monthlyTotalPaisa(currentMonthStart(), nextMonthStart())
                expenseNotifier.notifyMonthlyBudgetRemaining(monthlyTotal, monthlyBudgetPaisa.value)
            }
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense.id)
        }
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setCategoryFilter(category: String?) {
        selectedCategory.value = category
    }

    fun setSourceAppFilter(sourceApp: String?) {
        selectedSourceApp.value = sourceApp
    }

    companion object {
        fun currentMonthStart(): Long = Calendar.getInstance().run {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            timeInMillis
        }

        fun nextMonthStart(): Long = Calendar.getInstance().run {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, 1)
            timeInMillis
        }
    }
}

class ExpenseViewModelFactory(
    private val repository: ExpenseRepository,
    private val expenseNotifier: ExpenseNotifier,
    private val monthlyBudgetStore: MonthlyBudgetStore,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return ExpenseViewModel(repository, expenseNotifier, monthlyBudgetStore) as T
    }
}
