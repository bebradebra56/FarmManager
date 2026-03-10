package com.farmenegse.mensefa.ui.screens.eggs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class EggUiState(
    val records: List<EggRecordEntity> = emptyList(),
    val flocks: List<FlockEntity> = emptyList(),
    val todayCount: Int = 0,
    val weekCount: Int = 0,
    val chartData: List<Pair<String, Float>> = emptyList(),
    val showAddDialog: Boolean = false
)

class EggViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(EggUiState())
    val state: StateFlow<EggUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.eggRepository.getRecentEggRecords(30).collect { records ->
                _state.update { it.copy(records = records) }
                buildChartData(records)
            }
        }
        viewModelScope.launch {
            app.eggRepository.getTodayEggCount().collect { count ->
                _state.update { it.copy(todayCount = count ?: 0) }
            }
        }
        viewModelScope.launch {
            app.flockRepository.getAllFlocks().collect { flocks ->
                _state.update { it.copy(flocks = flocks) }
            }
        }
        loadWeekCount()
    }

    private fun buildChartData(records: List<EggRecordEntity>) {
        val cal = Calendar.getInstance()
        val grouped = mutableMapOf<String, Int>()
        repeat(7) { i ->
        val sdf = java.text.SimpleDateFormat("MM/dd", java.util.Locale.ENGLISH)
        val label = sdf.format(cal.time)
            grouped[label] = 0
            cal.add(Calendar.DAY_OF_MONTH, -1)
        }
        val sdf = java.text.SimpleDateFormat("MM/dd", java.util.Locale.ENGLISH)
        records.forEach { rec ->
            val key = sdf.format(java.util.Date(rec.collectedAt))
            if (grouped.containsKey(key)) grouped[key] = (grouped[key] ?: 0) + rec.count
        }
        val chartData = grouped.entries.reversed().map { (k, v) -> k to v.toFloat() }
        _state.update { it.copy(chartData = chartData) }
    }

    private fun loadWeekCount() {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, -7)
        val start = cal.timeInMillis
        val end = System.currentTimeMillis()
        viewModelScope.launch {
            app.eggRepository.getEggRecordsInRange(start, end).collect { records ->
                _state.update { it.copy(weekCount = records.sumOf { it.count }) }
            }
        }
    }

    fun addEggRecord(flockId: Long?, count: Int, size: String, defects: Int, notes: String) {
        viewModelScope.launch {
            val record = EggRecordEntity(flockId = flockId, count = count, size = size, defectsCount = defects, notes = notes)
            app.eggRepository.addEggRecord(record)
            app.farmLogRepository.addLog(FarmLogEntity(
                type = FarmLogType.COLLECT_EGGS,
                description = "Collected $count eggs (size: $size)"
            ))
            _state.update { it.copy(showAddDialog = false) }
        }
    }

    fun deleteRecord(record: EggRecordEntity) {
        viewModelScope.launch { app.eggRepository.deleteEggRecord(record) }
    }

    fun showAddDialog() = _state.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() = _state.update { it.copy(showAddDialog = false) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                EggViewModel(FarmManagerApplication.instance) as T
        }
    }
}
