package com.example.paisatracker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class ExpenseNotifier(context: Context) {
    private val appContext = context.applicationContext
    private val settingsPreferencesStore = SettingsPreferencesStore(appContext)

    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val localizedContext = appContext.withAppLanguage(settingsPreferencesStore.languageTag)
            val channel = NotificationChannel(
                CHANNEL_ID,
                localizedContext.getString(R.string.budget_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = localizedContext.getString(R.string.budget_channel_description)
                setSound(
                    Settings.System.DEFAULT_NOTIFICATION_URI,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
            }
            appContext.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    fun notifyMonthlyBudgetRemaining(monthlyTotalPaisa: Long, monthlyBudgetPaisa: Long) {
        if (!settingsPreferencesStore.budgetAlertsEnabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) return
        }
        if (!NotificationManagerCompat.from(appContext).areNotificationsEnabled()) return

        val remainingPaisa = monthlyBudgetPaisa - monthlyTotalPaisa
        val localizedContext = appContext.withAppLanguage(settingsPreferencesStore.languageTag)
        val message = when {
            remainingPaisa > 0 -> localizedContext.getString(
                R.string.budget_remaining_message,
                remainingPaisa.formatPaisa()
            )
            remainingPaisa == 0L -> localizedContext.getString(
                R.string.budget_used_message,
                monthlyBudgetPaisa.formatPaisa()
            )
            else -> localizedContext.getString(
                R.string.budget_over_message,
                (-remainingPaisa).formatPaisa()
            )
        }
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(localizedContext.getString(R.string.budget_notification_title))
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setDefaults(NotificationCompat.DEFAULT_SOUND)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
    }

    private companion object {
        const val CHANNEL_ID = "monthly_budget_updates"
        const val NOTIFICATION_ID = 1001
    }
}
