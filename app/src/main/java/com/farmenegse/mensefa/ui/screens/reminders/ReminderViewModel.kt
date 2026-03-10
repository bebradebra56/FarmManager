package com.farmenegse.mensefa.ui.screens.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.ReminderEntity
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ReminderUiState(
    val reminders: List<ReminderEntity> = emptyList(),
    val showCompleted: Boolean = false,
    val showAddDialog: Boolean = false
)

class ReminderViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(ReminderUiState())
    val state: StateFlow<ReminderUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.reminderRepository.getAllReminders().collect { reminders ->
                _state.update { it.copy(reminders = reminders) }
            }
        }
    }

    fun addReminder(title: String, description: String, category: String, dueDate: Long) {
        viewModelScope.launch {
            val reminder = ReminderEntity(title = title, description = description, category = category, dueDate = dueDate)
            app.reminderRepository.addReminder(reminder)
            _state.update { it.copy(showAddDialog = false) }
        }
    }

    fun markDone(reminder: ReminderEntity) {
        viewModelScope.launch { app.reminderRepository.markDone(reminder) }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch { app.reminderRepository.deleteReminder(reminder) }
    }

    fun filteredReminders(): List<ReminderEntity> {
        val s = _state.value
        return if (s.showCompleted) s.reminders else s.reminders.filter { !it.isCompleted }
    }

    fun toggleShowCompleted() = _state.update { it.copy(showCompleted = !it.showCompleted) }
    fun showAddDialog() = _state.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() = _state.update { it.copy(showAddDialog = false) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ReminderViewModel(FarmManagerApplication.instance) as T
        }
    }
}
