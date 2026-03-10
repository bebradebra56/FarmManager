package com.farmenegse.mensefa.ui.screens.farmlog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.FarmLogEntity
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FarmLogUiState(
    val logs: List<FarmLogEntity> = emptyList(),
    val filterType: String = "ALL"
)

class FarmLogViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(FarmLogUiState())
    val state: StateFlow<FarmLogUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.farmLogRepository.getAllLogs().collect { logs ->
                _state.update { it.copy(logs = logs) }
            }
        }
    }

    fun filteredLogs(): List<FarmLogEntity> {
        val s = _state.value
        return if (s.filterType == "ALL") s.logs else s.logs.filter { it.type == s.filterType }
    }

    fun setFilter(type: String) = _state.update { it.copy(filterType = type) }

    fun deleteLog(log: FarmLogEntity) {
        viewModelScope.launch { app.farmLogRepository.deleteLog(log) }
    }

    fun clearAll() {
        viewModelScope.launch { app.farmLogRepository.clearAll() }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FarmLogViewModel(FarmManagerApplication.instance) as T
        }
    }
}
