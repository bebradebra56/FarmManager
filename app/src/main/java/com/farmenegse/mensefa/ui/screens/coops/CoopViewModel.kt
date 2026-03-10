package com.farmenegse.mensefa.ui.screens.coops

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CoopUiState(
    val coops: List<CoopEntity> = emptyList(),
    val showAddDialog: Boolean = false,
    val editCoop: CoopEntity? = null
)

class CoopViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(CoopUiState())
    val state: StateFlow<CoopUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.coopRepository.getAllCoops().collect { coops ->
                _state.update { it.copy(coops = coops) }
            }
        }
    }

    fun addCoop(name: String, capacity: Int, temperature: Float, humidity: Float, notes: String) {
        viewModelScope.launch {
            val coop = CoopEntity(name = name, capacity = capacity, temperature = temperature, humidity = humidity, notes = notes)
            app.coopRepository.addCoop(coop)
            _state.update { it.copy(showAddDialog = false) }
        }
    }

    fun updateCoop(coop: CoopEntity) {
        viewModelScope.launch {
            app.coopRepository.updateCoop(coop)
            _state.update { it.copy(editCoop = null) }
        }
    }

    fun markCleaned(coop: CoopEntity) {
        viewModelScope.launch {
            val updated = coop.copy(lastCleaned = System.currentTimeMillis())
            app.coopRepository.updateCoop(updated)
            app.farmLogRepository.addLog(FarmLogEntity(
                type = FarmLogType.COOP_CLEAN,
                description = "Coop '${coop.name}' cleaned"
            ))
        }
    }

    fun deleteCoop(coop: CoopEntity) {
        viewModelScope.launch { app.coopRepository.deleteCoop(coop) }
    }

    fun showAddDialog() = _state.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() = _state.update { it.copy(showAddDialog = false) }
    fun startEdit(coop: CoopEntity) = _state.update { it.copy(editCoop = coop) }
    fun stopEdit() = _state.update { it.copy(editCoop = null) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CoopViewModel(FarmManagerApplication.instance) as T
        }
    }
}
