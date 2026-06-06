package com.example.taskwallet.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.taskwallet.data.AppDatabase
import com.example.taskwallet.data.Expense
import com.example.taskwallet.util.NotificationHelper
import kotlinx.coroutines.flow.first
import java.util.*

class RecurringPaymentWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val dao = database.taskDao()
        val currentTime = System.currentTimeMillis()

        val recurringPayments = dao.getAllRecurringPayments().first()

        for (payment in recurringPayments) {
            if (payment.nextPaymentDate <= currentTime) {
                // Payment is due: Log an expense
                dao.insertExpense(
                    Expense(
                        amount = payment.amount,
                        category = payment.category,
                        date = currentTime,
                        note = "Recurring: ${payment.title}",
                        quantity = 1
                    )
                )

                // Update next payment date
                val nextDate = calculateNextDate(payment.nextPaymentDate, payment.frequency)
                dao.updateRecurringPayment(payment.copy(nextPaymentDate = nextDate))
                
                NotificationHelper.showExpiryNotification(
                    applicationContext,
                    payment.title,
                    "Recurring payment of Rp ${payment.amount} has been logged.",
                    payment.id.toInt() + 20000
                )
            }
        }

        return Result.success()
    }

    private fun calculateNextDate(currentDate: Long, frequency: String): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = currentDate }
        when (frequency) {
            "Weekly" -> cal.add(Calendar.WEEK_OF_YEAR, 1)
            "Monthly" -> cal.add(Calendar.MONTH, 1)
            "Yearly" -> cal.add(Calendar.YEAR, 1)
        }
        return cal.timeInMillis
    }
}
