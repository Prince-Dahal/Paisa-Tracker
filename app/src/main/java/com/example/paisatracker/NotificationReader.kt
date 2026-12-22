package com.example.paisatracker

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NotificationReader : NotificationListenerService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName
        val allowed = packageName in setOf("com.f1soft.esewa", "com.khalti") ||
            (BuildConfig.DEBUG && packageName == "com.android.shell")
        if (!allowed) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val text = bigText ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val payment = PaymentNotificationParser.parse(packageName, title, text) ?: return
        val sourceName = when (packageName) {
            "com.f1soft.esewa" -> "eSewa"
            "com.khalti" -> "Khalti"
            else -> "Debug"
        }

        scope.launch {
            val app = application as PaisaTrackerApplication
            val added = app.repository.addDetected(
                ExpenseEntity(
                    amountPaisa = payment.amountPaisa,
                    sourceApp = sourceName,
                    category = "Payment",
                    timeMillis = sbn.postTime,
                    title = "Wallet payment",
                    notificationKey = buildNotificationKey(sbn),
                )
            )
            if (added) {
                val monthlyTotal = app.repository.monthlyTotalPaisa(
                    ExpenseViewModel.currentMonthStart(),
                    ExpenseViewModel.nextMonthStart()
                )
                app.expenseNotifier.notifyMonthlyBudgetRemaining(
                    monthlyTotal,
                    app.monthlyBudgetStore.monthlyBudgetPaisa.value
                )
            }
        }
    }

    private fun buildNotificationKey(sbn: StatusBarNotification): String =
        "${sbn.packageName}|${sbn.id}|${sbn.tag.orEmpty()}|${sbn.key}"
}
