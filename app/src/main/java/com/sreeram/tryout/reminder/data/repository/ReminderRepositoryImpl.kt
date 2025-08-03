package com.sreeram.tryout.reminder.data.repository

import com.sreeram.tryout.reminder.data.local.ReminderDao
import com.sreeram.tryout.reminder.domain.model.Reminder
import com.sreeram.tryout.reminder.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao
): ReminderRepository {
    override suspend fun insert(reminder: Reminder) {
        reminderDao.insert(reminder)
    }

    override suspend fun update(reminder: Reminder) {
        reminderDao.update(reminder)
    }

    override suspend fun delete(reminder: Reminder) {
        reminderDao.delete(reminder)
    }

    override fun getAllReminders(): Flow<List<Reminder>> {
        return reminderDao.getAllReminders()
    }
}