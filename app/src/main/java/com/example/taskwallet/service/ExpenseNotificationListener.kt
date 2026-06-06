package com.example.taskwallet.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.taskwallet.data.AppDatabase
import com.example.taskwallet.data.Expense
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ExpenseNotificationListener : NotificationListenerService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val packageName = sbn?.packageName ?: return
        val extras = sbn.notification?.extras ?: return
        val title = extras.getString("android.title") ?: ""
        val text = extras.getString("android.text") ?: ""

        Log.d("ExpenseNotification", "Notification from $packageName: $title - $text")

        // Basic heuristic for bank/payment notifications
        if (packageName.contains("bank") || packageName.contains("pay") || text.contains("$") || text.contains("spent")) {
            parseAndSaveExpense(text, packageName)
        }
    }

    private fun parseAndSaveExpense(text: String, source: String) {
        // Very basic extraction logic for demo
        val amountRegex = """\$(\d+(\.\d{1,2})?)""".toRegex()
        val match = amountRegex.find(text)
        val amount = match?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0

        if (amount > 0) {
            serviceScope.launch {
                val db = AppDatabase.getDatabase(applicationContext)
                db.taskDao().insertExpense(
                    Expense(
                        amount = amount,
                        category = "Auto-Logged",
                        date = System.currentTimeMillis(),
                        note = "From $source: $text"
                    )
                )
            }
        }
    }
}
