package com.emicalculator.app.data.repository

import com.emicalculator.app.data.local.AppDatabase
import com.emicalculator.app.data.local.toDomain
import com.emicalculator.app.data.local.toEntity
import com.emicalculator.app.domain.model.Reminder
import com.emicalculator.app.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val db: AppDatabase
) : ReminderRepository {

    private val dao = db.reminderDao()

    override fun observeReminders(): Flow<List<Reminder>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun saveReminder(reminder: Reminder): Long =
        if (reminder.id == 0L) dao.insert(reminder.toEntity())
        else {
            dao.insert(reminder.toEntity())
            reminder.id
        }

    override suspend fun deleteReminder(reminder: Reminder) {
        dao.delete(reminder.toEntity())
    }
}
