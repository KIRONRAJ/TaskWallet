package com.example.taskwallet

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.taskwallet.data.AppDatabase
import com.example.taskwallet.util.NotificationHelper
import com.example.taskwallet.worker.ExpiryWorker
import com.example.taskwallet.worker.RecurringPaymentWorker
import java.util.concurrent.TimeUnit

class TaskwalletApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        scheduleExpiryCheck()
        scheduleRecurringPaymentCheck()
    }

    private fun scheduleExpiryCheck() {
        val expiryWorkRequest = PeriodicWorkRequestBuilder<ExpiryWorker>(1, TimeUnit.DAYS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "ExpiryCheckWork",
            ExistingPeriodicWorkPolicy.KEEP,
            expiryWorkRequest
        )
    }

    private fun scheduleRecurringPaymentCheck() {
        val recurringWorkRequest = PeriodicWorkRequestBuilder<RecurringPaymentWorker>(1, TimeUnit.DAYS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "RecurringPaymentWork",
            ExistingPeriodicWorkPolicy.KEEP,
            recurringWorkRequest
        )
    }
}
