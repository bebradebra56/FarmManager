package com.farmenegse.mensefa.ui.screens.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FinanceUiState(
    val records: List<FinanceRecordEntity> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val showAddDialog: Boolean = false,
    val filterType: String = "ALL"
)

class FinanceViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(FinanceUiState())
    val state: StateFlow<FinanceUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.financeRepository.getAllRecords().collect { records ->
                _state.update { it.copy(records = records) }
            }
        }
        viewModelScope.launch {
            app.financeRepository.getTotalIncome().collect { income ->
                _state.update { it.copy(totalIncome = income ?: 0.0) }
            }
        }
        viewModelScope.launch {
            app.financeRepository.getTotalExpense().collect { expense ->
                _state.update { it.copy(totalExpense = expense ?: 0.0) }
            }
        }
    }

    val balance get() = _state.value.totalIncome - _state.value.totalExpense

    fun addRecord(type: String, category: String, amount: Double, description: String, date: Long) {
        viewModelScope.launch {
            val record = FinanceRecordEntity(type = type, category = category, amount = amount, description = description, date = date)
            app.financeRepository.addRecord(record)
            app.farmLogRepository.addLog(FarmLogEntity(
                type = FarmLogType.FINANCE,
                description = "$type: $category - $${"%.2f".format(amount)}"
            ))
            _state.update { it.copy(showAddDialog = false) }
        }
    }

    fun deleteRecord(record: FinanceRecordEntity) {
        viewModelScope.launch { app.financeRepository.deleteRecord(record) }
    }

    fun filteredRecords(): List<FinanceRecordEntity> {
        val s = _state.value
        return if (s.filterType == "ALL") s.records else s.records.filter { it.type == s.filterType }
    }

    fun setFilter(filter: String) = _state.update { it.copy(filterType = filter) }
    fun showAddDialog() = _state.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() = _state.update { it.copy(showAddDialog = false) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FinanceViewModel(FarmManagerApplication.instance) as T
        }
    }
}
