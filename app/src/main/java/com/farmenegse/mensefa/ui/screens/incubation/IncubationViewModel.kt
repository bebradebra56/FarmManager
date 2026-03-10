package com.farmenegse.mensefa.ui.screens.incubation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class IncubationUiState(
    val batches: List<IncubationBatchEntity> = emptyList(),
    val showAddDialog: Boolean = false
)

class IncubationViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(IncubationUiState())
    val state: StateFlow<IncubationUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.incubationRepository.getAllBatches().collect { batches ->
                _state.update { it.copy(batches = batches) }
            }
        }
    }

    fun addBatch(name: String, eggCount: Int, temperature: Float, humidity: Float, turnsPerDay: Int, notes: String) {
        viewModelScope.launch {
            val batch = IncubationBatchEntity(
                name = name, eggCount = eggCount, temperature = temperature,
                humidity = humidity, turnsPerDay = turnsPerDay, notes = notes
            )
            val id = app.incubationRepository.addBatch(batch)
            app.farmLogRepository.addLog(FarmLogEntity(
                type = FarmLogType.HATCH,
                description = "Started incubation batch '$name' with $eggCount eggs",
                relatedId = id, relatedType = "INCUBATION"
            ))
            _state.update { it.copy(showAddDialog = false) }
        }
    }

    fun updateStatus(batch: IncubationBatchEntity, newStatus: String) {
        viewModelScope.launch {
            app.incubationRepository.updateBatch(batch.copy(status = newStatus))
            if (newStatus == IncubationStatus.HATCHED) {
                app.farmLogRepository.addLog(FarmLogEntity(
                    type = FarmLogType.HATCH,
                    description = "Batch '${batch.name}' hatched successfully"
                ))
            }
        }
    }

    fun deleteBatch(batch: IncubationBatchEntity) {
        viewModelScope.launch { app.incubationRepository.deleteBatch(batch) }
    }

    fun showAddDialog() = _state.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() = _state.update { it.copy(showAddDialog = false) }

    fun daysInCubation(batch: IncubationBatchEntity): Int {
        val diff = System.currentTimeMillis() - batch.startDate
        return (diff / (1000L * 60 * 60 * 24)).toInt()
    }

    fun hatchDate(batch: IncubationBatchEntity): Long = batch.startDate + 21L * 24 * 60 * 60 * 1000

    fun estimatedHatch(batch: IncubationBatchEntity): Int =
        (batch.eggCount * 0.75).toInt()

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                IncubationViewModel(FarmManagerApplication.instance) as T
        }
    }
}
