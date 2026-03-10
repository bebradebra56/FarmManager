package com.farmenegse.mensefa.ui.screens.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HealthUiState(
    val records: List<HealthRecordEntity> = emptyList(),
    val flocks: List<FlockEntity> = emptyList(),
    val filter: String = "ALL",
    val showAddDialog: Boolean = false
)

class HealthViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(HealthUiState())
    val state: StateFlow<HealthUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.healthRepository.getAllHealthRecords().collect { records ->
                _state.update { it.copy(records = records) }
            }
        }
        viewModelScope.launch {
            app.flockRepository.getAllFlocks().collect { flocks ->
                _state.update { it.copy(flocks = flocks) }
            }
        }
    }

    fun addRecord(flockId: Long?, type: String, description: String, treatment: String, medication: String, affectedCount: Int) {
        viewModelScope.launch {
            val record = HealthRecordEntity(
                flockId = flockId, type = type, description = description,
                treatment = treatment, medication = medication, affectedCount = affectedCount
            )
            app.healthRepository.addHealthRecord(record)
            val logType = if (type == HealthEventType.VACCINATION) FarmLogType.VACCINATION else FarmLogType.TREATMENT
            app.farmLogRepository.addLog(FarmLogEntity(
                type = logType,
                description = "$type: $description"
            ))
            if (type == HealthEventType.DEATH && affectedCount > 0) {
                val flock = flocks().find { it.id == flockId }
                if (flock != null) {
                    val updated = flock.copy(count = (flock.count - affectedCount).coerceAtLeast(0))
                    app.flockRepository.updateFlock(updated)
                }
                app.farmLogRepository.addLog(FarmLogEntity(
                    type = FarmLogType.DEATH,
                    description = "Death recorded: $affectedCount birds"
                ))
            }
            _state.update { it.copy(showAddDialog = false) }
        }
    }

    private fun flocks() = _state.value.flocks

    fun deleteRecord(record: HealthRecordEntity) {
        viewModelScope.launch { app.healthRepository.deleteHealthRecord(record) }
    }

    fun setFilter(filter: String) = _state.update { it.copy(filter = filter) }

    fun filteredRecords(): List<HealthRecordEntity> {
        val s = _state.value
        return if (s.filter == "ALL") s.records else s.records.filter { it.type == s.filter }
    }

    fun showAddDialog() = _state.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() = _state.update { it.copy(showAddDialog = false) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HealthViewModel(FarmManagerApplication.instance) as T
        }
    }
}
