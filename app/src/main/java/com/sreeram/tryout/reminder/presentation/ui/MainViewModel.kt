package com.sreeram.tryout.reminder.presentation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sreeram.tryout.reminder.domain.model.Reminder
import com.sreeram.tryout.reminder.domain.use_case.DeleteReminderUseCase
import com.sreeram.tryout.reminder.domain.use_case.GetAllRemindersUseCase
import com.sreeram.tryout.reminder.domain.use_case.InsertReminderUseCase
import com.sreeram.tryout.reminder.domain.use_case.UpdateReminderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val updateReminderUseCase: UpdateReminderUseCase,
    getAllRemindersUseCase: GetAllRemindersUseCase,
    private val insertReminderUseCase: InsertReminderUseCase,
    private val deleteReminderUseCase: DeleteReminderUseCase
): ViewModel() {

    val uiState = getAllRemindersUseCase.invoke().map { UIState(it) }
        .stateIn(viewModelScope, started = SharingStarted.Eagerly, initialValue = UIState())


    fun updateReminder(reminder: Reminder) = viewModelScope.launch {
        updateReminderUseCase.invoke(reminder)
    }

    fun deleteReminder(reminder: Reminder) = viewModelScope.launch {
        deleteReminderUseCase.invoke(reminder)
    }

    fun insertReminder(reminder: Reminder) = viewModelScope.launch {
        insertReminderUseCase.invoke(reminder)
    }

}

data class UIState(
    val data: List<Reminder> = emptyList()
)