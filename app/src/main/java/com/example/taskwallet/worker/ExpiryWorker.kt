package com.example.taskwallet.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.taskwallet.data.AppDatabase
import com.example.taskwallet.data.ShoppingItem
import com.example.taskwallet.util.NotificationHelper
import kotlinx.coroutines.flow.first
import java.util.*

class ExpiryWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val dao = database.taskDao()
        val currentTime = System.currentTimeMillis()

        // Get all pantry items
        val pantryItems = dao.getAllPantryItems().first()

        for (item in pantryItems) {
            val expiry = item.expiryDate ?: continue
            val alertTime = item.alertDaysBefore * 24 * 60 * 60 * 1000L

            if (expiry <= currentTime) {
                // Expired: Move to shopping list and remove from pantry
                dao.insertShoppingItem(
                    ShoppingItem(
                        name = item.name,
                        quantity = 1,
                        isChecked = false,
                        isExpiredFromPantry = true
                    )
                )
                dao.deletePantryItem(item)
                
                NotificationHelper.showExpiryNotification(
                    applicationContext,
                    item.name,
                    "Item has expired and moved to your Shopping List.",
                    item.id.toInt()
                )
            } else if (expiry <= currentTime + alertTime) {
                // Expiring soon: Send notification
                NotificationHelper.showExpiryNotification(
                    applicationContext,
                    item.name,
                    "Item will expire in less than ${item.alertDaysBefore} days!",
                    item.id.toInt() + 10000 // Offset to avoid ID collision
                )
            }
        }

        return Result.success()
    }
}
