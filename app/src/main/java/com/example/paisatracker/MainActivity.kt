package com.example.paisatracker

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.paisatracker.ui.components.CategorySpendItem
import com.example.paisatracker.ui.components.GlassCard
import com.example.paisatracker.ui.components.PaisaButton
import com.example.paisatracker.ui.dialogs.AddExpenseDialog
import com.example.paisatracker.ui.dialogs.MonthlyBudgetDialog
import com.example.paisatracker.ui.navigation.PaisaNavigationBar
import com.example.paisatracker.ui.navigation.PaisaNavTab
import com.example.paisatracker.ui.screens.AnalyticsScreen
import com.example.paisatracker.ui.screens.BudgetScreen
import com.example.paisatracker.ui.screens.DashboardScreen
import com.example.paisatracker.ui.screens.SettingsScreen
import com.example.paisatracker.ui.screens.TransactionsScreen
import com.example.paisatracker.ui.theme.CanvasBackground
import com.example.paisatracker.ui.theme.ForestPrimary
import com.example.paisatracker.ui.theme.MintSoft
import com.example.paisatracker.ui.theme.PaisaTrackerTheme
import com.example.paisatracker.ui.theme.TextInk
import com.example.paisatracker.ui.theme.TextMuted

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withAppLanguage(SettingsPreferencesStore(newBase).languageTag))
    }

    private lateinit var viewModel: ExpenseViewModel
    private lateinit var settingsPreferencesStore: SettingsPreferencesStore
    private var notificationAccessEnabled by mutableStateOf(false)
    private var budgetNotificationsEnabled by mutableStateOf(false)
    private var budgetAlertsEnabled by mutableStateOf(true)
    private var listenerAccessCheckPending = false
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        budgetNotificationsEnabled = canPostBudgetNotifications()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as PaisaTrackerApplication
        viewModel = ViewModelProvider(
            this,
            ExpenseViewModelFactory(app.repository, app.expenseNotifier, app.monthlyBudgetStore)
        )[ExpenseViewModel::class]
        settingsPreferencesStore = app.settingsPreferencesStore
        notificationAccessEnabled = notificationAccessIsEnabled()
        budgetNotificationsEnabled = canPostBudgetNotifications()
        budgetAlertsEnabled = settingsPreferencesStore.budgetAlertsEnabled

        setContent {
            PaisaTrackerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = CanvasBackground
                ) { innerPadding ->
                    ExpenseHomeScreen(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = viewModel,
                        notificationAccessEnabled = notificationAccessEnabled,
                        budgetNotificationsEnabled = budgetNotificationsEnabled,
                        budgetAlertsEnabled = budgetAlertsEnabled,
                        onOpenNotificationSettings = { openNotificationSettings() },
                        onOpenPaymentReaderSettings = ::openNotificationSettings,
                        onOpenAppNotificationSettings = ::openAppNotificationSettings,
                        onRequestBudgetNotifications = ::requestBudgetNotifications,
                        onBudgetAlertsEnabledChange = { enabled ->
                            settingsPreferencesStore.setBudgetAlertsEnabled(enabled)
                            budgetAlertsEnabled = enabled
                            if (enabled && !budgetNotificationsEnabled) requestBudgetNotifications()
                        },
                        selectedLanguageTag = settingsPreferencesStore.languageTag,
                        onLanguageSelected = { languageTag ->
                            if (languageTag != settingsPreferencesStore.languageTag) {
                                settingsPreferencesStore.setLanguageTag(languageTag)
                                app.expenseNotifier.createNotificationChannel()
                                recreate()
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        notificationAccessEnabled = notificationAccessIsEnabled()
        budgetNotificationsEnabled = canPostBudgetNotifications()
        budgetAlertsEnabled = settingsPreferencesStore.budgetAlertsEnabled
        if (listenerAccessCheckPending) {
            val resultMessage = getString(
                if (notificationAccessEnabled) R.string.toast_reader_enabled else R.string.toast_reader_disabled
            )
            Toast.makeText(this, resultMessage, Toast.LENGTH_LONG).show()
            listenerAccessCheckPending = false
        }
    }

    private fun canPostBudgetNotifications(): Boolean {
        if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestBudgetNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        openAppNotificationSettings()
    }

    private fun notificationAccessIsEnabled(): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)

    private fun openNotificationSettings(): Boolean {
        return try {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            listenerAccessCheckPending = true
            true
        } catch (exception: ActivityNotFoundException) {
            openGeneralSettingsForListenerAccess()
        } catch (exception: SecurityException) {
            openGeneralSettingsForListenerAccess()
        }
    }

    private fun openGeneralSettingsForListenerAccess(): Boolean {
        Toast.makeText(
            this,
            getString(R.string.toast_reader_settings_unavailable),
            Toast.LENGTH_LONG
        ).show()
        return try {
            startActivity(Intent(Settings.ACTION_SETTINGS))
            false
        } catch (exception: ActivityNotFoundException) {
            showSettingsLaunchFailure()
            false
        } catch (exception: SecurityException) {
            showSettingsLaunchFailure()
            false
        }
    }

    private fun openAppNotificationSettings(): Boolean {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData("package:$packageName".toUri())
        }
        return try {
            startActivity(intent)
            true
        } catch (exception: ActivityNotFoundException) {
            openApplicationDetailsSettings()
        } catch (exception: SecurityException) {
            openApplicationDetailsSettings()
        }
    }

    private fun openApplicationDetailsSettings(): Boolean {
        Toast.makeText(
            this,
            getString(R.string.toast_app_settings_unavailable),
            Toast.LENGTH_LONG
        ).show()
        return try {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData("package:$packageName".toUri())
            )
            true
        } catch (exception: ActivityNotFoundException) {
            showSettingsLaunchFailure()
            false
        } catch (exception: SecurityException) {
            showSettingsLaunchFailure()
            false
        }
    }

    private fun showSettingsLaunchFailure() {
        Toast.makeText(this, getString(R.string.toast_settings_could_not_open), Toast.LENGTH_LONG).show()
    }
}

@Composable
fun ExpenseHomeScreen(
    modifier: Modifier = Modifier,
    viewModel: ExpenseViewModel,
    notificationAccessEnabled: Boolean,
    budgetNotificationsEnabled: Boolean,
    budgetAlertsEnabled: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onOpenPaymentReaderSettings: () -> Boolean,
    onOpenAppNotificationSettings: () -> Boolean,
    onRequestBudgetNotifications: () -> Unit,
    onBudgetAlertsEnabledChange: (Boolean) -> Unit,
    selectedLanguageTag: String,
    onLanguageSelected: (String) -> Unit
) {
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val filteredExpenses by viewModel.filteredExpenses.collectAsStateWithLifecycle()
    val monthlyTotal by viewModel.monthlyTotalPaisa.collectAsStateWithLifecycle()
    val monthlyBudget by viewModel.monthlyBudgetPaisa.collectAsStateWithLifecycle()
    val categoryBreakdown by viewModel.categoryBreakdown.collectAsStateWithLifecycle()
    val monthlyTrendPoints by viewModel.monthlyTrendPoints.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedSourceApp by viewModel.selectedSourceApp.collectAsStateWithLifecycle()

    ExpenseHomeScreenContent(
        modifier = modifier,
        expenses = expenses,
        filteredExpenses = filteredExpenses,
        monthlyTotal = monthlyTotal,
        monthlyBudget = monthlyBudget,
        categoryBreakdown = categoryBreakdown,
        monthlyTrendPoints = monthlyTrendPoints,
        searchQuery = searchQuery,
        selectedCategory = selectedCategory,
        selectedSourceApp = selectedSourceApp,
        notificationAccessEnabled = notificationAccessEnabled,
        budgetNotificationsEnabled = budgetNotificationsEnabled,
        budgetAlertsEnabled = budgetAlertsEnabled,
        onOpenNotificationSettings = onOpenNotificationSettings,
        onOpenPaymentReaderSettings = onOpenPaymentReaderSettings,
        onOpenAppNotificationSettings = onOpenAppNotificationSettings,
        onRequestBudgetNotifications = onRequestBudgetNotifications,
        onBudgetAlertsEnabledChange = onBudgetAlertsEnabledChange,
        selectedLanguageTag = selectedLanguageTag,
        onLanguageSelected = onLanguageSelected,
        onSearchQueryChange = viewModel::setSearchQuery,
        onCategorySelect = viewModel::setCategoryFilter,
        onSourceAppSelect = viewModel::setSourceAppFilter,
        onDeleteExpense = viewModel::deleteExpense,
        onAddManualExpense = viewModel::addManualExpense,
        onUpdateMonthlyBudget = viewModel::updateMonthlyBudget
    )
}

@Composable
fun ExpenseHomeScreenContent(
    modifier: Modifier = Modifier,
    expenses: List<ExpenseEntity>,
    filteredExpenses: List<ExpenseEntity>,
    monthlyTotal: Long,
    monthlyBudget: Long,
    categoryBreakdown: List<CategorySpendItem>,
    monthlyTrendPoints: List<Float>,
    searchQuery: String,
    selectedCategory: String?,
    selectedSourceApp: String?,
    notificationAccessEnabled: Boolean,
    budgetNotificationsEnabled: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onOpenPaymentReaderSettings: () -> Boolean = { false },
    onOpenAppNotificationSettings: () -> Boolean = { false },
    onRequestBudgetNotifications: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onSourceAppSelect: (String?) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onAddManualExpense: (title: String, amountPaisa: Long, category: String) -> Unit,
    onUpdateMonthlyBudget: (amountPaisa: Long) -> Unit,
    budgetAlertsEnabled: Boolean = true,
    onBudgetAlertsEnabledChange: (Boolean) -> Unit = {},
    selectedLanguageTag: String = "en",
    onLanguageSelected: (String) -> Unit = {}
) {
    var currentTab by rememberSaveable { mutableStateOf(PaisaNavTab.Dashboard) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showMonthlyBudgetDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "ScreenTransition"
        ) { tab ->
            when (tab) {
                PaisaNavTab.Dashboard -> DashboardScreen(
                    monthlyTotalPaisa = monthlyTotal,
                    monthlyLimitPaisa = monthlyBudget,
                    expenses = expenses,
                    notificationAccessEnabled = notificationAccessEnabled,
                    budgetNotificationsEnabled = budgetNotificationsEnabled,
                    onOpenNotificationSettings = onOpenNotificationSettings,
                    onRequestBudgetNotifications = onRequestBudgetNotifications,
                    onAddExpenseClick = { showAddExpenseDialog = true },
                    onEditBudgetClick = { showMonthlyBudgetDialog = true },
                    onViewAllTransactionsClick = { currentTab = PaisaNavTab.Transactions },
                    onViewAnalyticsClick = { currentTab = PaisaNavTab.Analytics }
                )

                PaisaNavTab.Analytics -> AnalyticsScreen(
                    categoryBreakdown = categoryBreakdown,
                    monthlyTotalPaisa = monthlyTotal,
                    monthlyTrendPoints = monthlyTrendPoints
                )

                PaisaNavTab.Transactions -> TransactionsScreen(
                    expenses = filteredExpenses,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    selectedSourceApp = selectedSourceApp,
                    onSearchQueryChange = onSearchQueryChange,
                    onCategorySelect = onCategorySelect,
                    onSourceAppSelect = onSourceAppSelect,
                    onDeleteExpense = onDeleteExpense,
                    onAddExpenseClick = { showAddExpenseDialog = true }
                )

                PaisaNavTab.Budget -> BudgetScreen(
                    monthlyTotalPaisa = monthlyTotal,
                    monthlyLimitPaisa = monthlyBudget,
                    onEditBudgetClick = { showMonthlyBudgetDialog = true }
                )

                PaisaNavTab.Settings -> SettingsScreen(
                    notificationAccessEnabled = notificationAccessEnabled,
                    budgetNotificationsEnabled = budgetNotificationsEnabled,
                    onOpenPaymentReaderSettings = onOpenPaymentReaderSettings,
                    onOpenAppNotificationSettings = onOpenAppNotificationSettings,
                    budgetAlertsEnabled = budgetAlertsEnabled,
                    onBudgetAlertsEnabledChange = onBudgetAlertsEnabledChange,
                    selectedLanguageTag = selectedLanguageTag,
                    onLanguageSelected = onLanguageSelected
                )
            }
        }

        // Floating Bottom Navigation Bar
        PaisaNavigationBar(
            currentTab = currentTab,
            onTabSelected = { currentTab = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // Add Expense Modal
        if (showAddExpenseDialog) {
            AddExpenseDialog(
                onDismiss = { showAddExpenseDialog = false },
                onSave = { title, amountPaisa, category ->
                    onAddManualExpense(title, amountPaisa, category)
                    showAddExpenseDialog = false
                }
            )
        }

        // Monthly Budget Goal Modal
        if (showMonthlyBudgetDialog) {
            MonthlyBudgetDialog(
                currentBudgetPaisa = monthlyBudget,
                onDismiss = { showMonthlyBudgetDialog = false },
                onSave = { amountPaisa ->
                    onUpdateMonthlyBudget(amountPaisa)
                    showMonthlyBudgetDialog = false
                }
            )
        }
    }
}

@Preview(showBackground = true, name = "Expense Home Screen Preview")
@Composable
fun ExpenseHomeScreenPreview() {
    val sampleExpenses = listOf(
        ExpenseEntity(
            id = 1L,
            amountPaisa = 45000L,
            sourceApp = "Google Pay",
            category = "Food",
            timeMillis = System.currentTimeMillis() - 3600000L,
            title = "Swiggy Order",
            notificationKey = "notif_1"
        ),
        ExpenseEntity(
            id = 2L,
            amountPaisa = 120000L,
            sourceApp = "PhonePe",
            category = "Shopping",
            timeMillis = System.currentTimeMillis() - 86400000L,
            title = "Supermarket Grocery",
            notificationKey = "notif_2"
        ),
        ExpenseEntity(
            id = 3L,
            amountPaisa = 25000L,
            sourceApp = "Paytm",
            category = "Transport",
            timeMillis = System.currentTimeMillis() - 172800000L,
            title = "Uber Ride",
            notificationKey = "notif_3"
        )
    )

    val sampleCategoryBreakdown = listOf(
        CategorySpendItem("Food", 45000L, Color(0xFF4CAF50)),
        CategorySpendItem("Shopping", 120000L, Color(0xFF2196F3)),
        CategorySpendItem("Transport", 25000L, Color(0xFFFF9800))
    )

    val sampleTrendPoints = listOf(150f, 300f, 450f, 200f, 600f, 400f, 750f)

    PaisaTrackerTheme {
        ExpenseHomeScreenContent(
            expenses = sampleExpenses,
            filteredExpenses = sampleExpenses,
            monthlyTotal = 190000L,
            monthlyBudget = 500000L,
            categoryBreakdown = sampleCategoryBreakdown,
            monthlyTrendPoints = sampleTrendPoints,
            searchQuery = "",
            selectedCategory = null,
            selectedSourceApp = null,
            notificationAccessEnabled = true,
            budgetNotificationsEnabled = true,
            onOpenNotificationSettings = {},
            onRequestBudgetNotifications = {},
            onSearchQueryChange = {},
            onCategorySelect = {},
            onSourceAppSelect = {},
            onDeleteExpense = {},
            onAddManualExpense = { _, _, _ -> },
            onUpdateMonthlyBudget = {}
        )
    }
}
