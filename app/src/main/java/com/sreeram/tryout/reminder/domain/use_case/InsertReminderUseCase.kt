package com.sreeram.tryout.reminder.domain.use_case

import com.sreeram.tryout.reminder.domain.model.Reminder
import com.sreeram.tryout.reminder.domain.repository.ReminderRepository
import javax.inject.Inject

class InsertReminderUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository
) {

    suspend operator fun invoke(reminder: Reminder) = reminderRepository.insert(reminder)
}