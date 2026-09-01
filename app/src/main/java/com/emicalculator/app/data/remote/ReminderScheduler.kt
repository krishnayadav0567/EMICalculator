package com.emicalculator.app.data.remote

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.emicalculator.app.domain.model.Loan
import com.emicalculator.app.domain.model.Reminder
import com.emicalculator.app.domain.model.ReminderType
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Schedules EMI reminder notifications via WorkManager. */
@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun schedule(reminder: Reminder, loan: Loan) {
        val delay = nextTriggerDelay(reminder)
        val data = Data.Builder()
            .putString(
                ReminderWorker.KEY_TITLE,
                "${loan.name} EMI Reminder"
            )
            .putString(
                ReminderWorker.KEY_MESSAGE,
                "Your ${loan.name} EMI is due tomorrow."
            )
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInputData(data)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .addTag("reminder_${reminder.id}")
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    fun cancel(reminder: Reminder) {
        WorkManager.getInstance(context).cancelAllWorkByTag("reminder_${reminder.id}")
    }

    private fun nextTriggerDelay(reminder: Reminder): Long {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, reminder.hour)
            set(Calendar.MINUTE, reminder.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        when (reminder.type) {
            ReminderType.MONTHLY -> {
                next.set(Calendar.DAY_OF_MONTH, reminder.dayOfMonth.coerceIn(1, 28))
                if (next.timeInMillis <= now.timeInMillis) next.add(Calendar.MONTH, 1)
            }
            ReminderType.WEEKLY -> {
                if (next.timeInMillis <= now.timeInMillis) next.add(Calendar.DAY_OF_MONTH, 7)
            }
            ReminderType.CUSTOM -> {
                if (next.timeInMillis <= now.timeInMillis) next.add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        return (next.timeInMillis - now.timeInMillis).coerceAtLeast(1000)
    }
}
