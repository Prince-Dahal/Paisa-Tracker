package com.example.paisatracker

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.core.content.edit
import androidx.room.Room
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

internal fun Context.withAppLanguage(languageTag: String): Context {
    val locale = Locale.forLanguageTag(languageTag)
    val configuration = Configuration(resources.configuration).apply {
        setLocale(locale)
        setLayoutDirection(locale)
    }
    return createConfigurationContext(configuration)
}

class PaisaTrackerApplication : Application() {
    val database: ExpenseDatabase by lazy {
        Room.databaseBuilder(this, ExpenseDatabase::class.java, "paisa-tracker.db").build()
    }
    val repository: ExpenseRepository by lazy { ExpenseRepository(database.expenseDao()) }
    val expenseNotifier: ExpenseNotifier by lazy { ExpenseNotifier(this) }
    val monthlyBudgetStore: MonthlyBudgetStore by lazy { MonthlyBudgetStore(this) }
    val settingsPreferencesStore: SettingsPreferencesStore by lazy { SettingsPreferencesStore(this) }

    override fun onCreate() {
        super.onCreate()
        expenseNotifier.createNotificationChannel()
    }
}

class MonthlyBudgetStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private val _monthlyBudgetPaisa = MutableStateFlow(
        preferences.getLong(BUDGET_KEY, DEFAULT_MONTHLY_BUDGET_PAISA)
            .takeIf { it > 0L }
            ?: DEFAULT_MONTHLY_BUDGET_PAISA
    )

    val monthlyBudgetPaisa: StateFlow<Long> = _monthlyBudgetPaisa.asStateFlow()

    fun setMonthlyBudgetPaisa(amountPaisa: Long) {
        require(amountPaisa > 0L) { "Monthly budget must be greater than zero." }
        preferences.edit { putLong(BUDGET_KEY, amountPaisa) }
        _monthlyBudgetPaisa.value = amountPaisa
    }

    private companion object {
        const val PREFERENCES_NAME = "monthly_budget"
        const val BUDGET_KEY = "budget_paisa"
    }
}

class SettingsPreferencesStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    val budgetAlertsEnabled: Boolean
        get() = preferences.getBoolean(BUDGET_ALERTS_ENABLED_KEY, true)

    val languageTag: String
        get() = preferences.getString(LANGUAGE_TAG_KEY, DEFAULT_LANGUAGE_TAG)
            ?.takeIf { it == ENGLISH_LANGUAGE_TAG || it == NEPALI_LANGUAGE_TAG }
            ?: DEFAULT_LANGUAGE_TAG

    fun setBudgetAlertsEnabled(enabled: Boolean) {
        preferences.edit { putBoolean(BUDGET_ALERTS_ENABLED_KEY, enabled) }
    }

    fun setLanguageTag(languageTag: String) {
        require(languageTag == ENGLISH_LANGUAGE_TAG || languageTag == NEPALI_LANGUAGE_TAG) {
            "Unsupported language tag: $languageTag"
        }
        preferences.edit { putString(LANGUAGE_TAG_KEY, languageTag) }
    }

    private companion object {
        const val PREFERENCES_NAME = "app_settings"
        const val BUDGET_ALERTS_ENABLED_KEY = "budget_alerts_enabled"
        const val LANGUAGE_TAG_KEY = "language_tag"
        const val DEFAULT_LANGUAGE_TAG = "en"
        const val ENGLISH_LANGUAGE_TAG = "en"
        const val NEPALI_LANGUAGE_TAG = "ne"
    }
}
