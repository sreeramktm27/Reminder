package com.sreeram.tryout.reminder.domain.use_case

import com.sreeram.tryout.reminder.domain.repository.ReminderRepository
import javax.inject.Inject

class GetAllRemindersUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository
) {

    operator fun invoke() = reminderRepository.getAllReminders()
}