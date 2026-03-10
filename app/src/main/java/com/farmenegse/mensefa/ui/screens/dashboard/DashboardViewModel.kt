package com.farmenegse.mensefa.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.FarmLogEntity
import com.farmenegse.mensefa.data.entity.ReminderEntity
import com.farmenegse.mensefa.data.entity.TaskEntity
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val totalChickens: Int = 0,
    val eggsToday: Int = 0,
    val todayTaskCount: Int = 0,
    val overallHealth: String = "GOOD",
    val coopCount: Int = 0,
    val pendingReminders: List<ReminderEntity> = emptyList(),
    val recentLogs: List<FarmLogEntity> = emptyList(),
    val todayTasks: List<TaskEntity> = emptyList(),
    val lowStockCount: Int = 0
)

class DashboardViewModel(
    private val app: FarmManagerApplication
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            combine(
                app.flockRepository.getTotalChickenCount(),
                app.eggRepository.getTodayEggCount(),
                app.taskRepository.getTodayTaskCount(),
                app.coopRepository.getCoopCount(),
                app.reminderRepository.getPendingReminders()
            ) { chickens, eggs, taskCount, coops, reminders ->
                _state.update {
                    it.copy(
                        totalChickens = chickens ?: 0,
                        eggsToday = eggs ?: 0,
                        todayTaskCount = taskCount,
                        coopCount = coops,
                        pendingReminders = reminders.take(3)
                    )
                }
            }.collect()
        }

        viewModelScope.launch {
            app.farmLogRepository.getRecentLogs(5).collect { logs ->
                _state.update { it.copy(recentLogs = logs) }
            }
        }

        viewModelScope.launch {
            app.taskRepository.getTodayTasks().collect { tasks ->
                _state.update { it.copy(todayTasks = tasks) }
            }
        }

        viewModelScope.launch {
            app.inventoryRepository.getLowStockItems().collect { items ->
                _state.update { it.copy(lowStockCount = items.size) }
            }
        }

        viewModelScope.launch {
            app.flockRepository.getAllFlocks().collect { flocks ->
                val health = when {
                    flocks.any { it.healthStatus == "POOR" } -> "POOR"
                    flocks.any { it.healthStatus == "FAIR" } -> "FAIR"
                    else -> "GOOD"
                }
                _state.update { it.copy(overallHealth = health) }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                DashboardViewModel(FarmManagerApplication.instance) as T
        }
    }
}
