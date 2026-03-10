package com.farmenegse.mensefa.ui.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.EggRecordEntity
import com.farmenegse.mensefa.data.entity.FinanceRecordEntity
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class AnalyticsUiState(
    val eggChartData: List<Pair<String, Float>> = emptyList(),
    val financeChartData: List<Pair<String, Float>> = emptyList(),
    val totalEggs30d: Int = 0,
    val avgEggsPerDay: Float = 0f,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val feedEfficiency: Float = 0f
)

class AnalyticsViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(AnalyticsUiState())
    val state: StateFlow<AnalyticsUiState> = _state.asStateFlow()

    init {
        loadAnalytics()
    }

    private fun loadAnalytics() {
        val sdf = SimpleDateFormat("MM/dd", Locale.ENGLISH)

        viewModelScope.launch {
            app.eggRepository.getRecentEggRecords(60).collect { records ->
                val grouped = buildDailyMap(records, 14, sdf)
                val total = records.sumOf { it.count }
                _state.update {
                    it.copy(
                        eggChartData = grouped,
                        totalEggs30d = total,
                        avgEggsPerDay = if (records.isNotEmpty()) total.toFloat() / 30 else 0f
                    )
                }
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

    private fun buildDailyMap(records: List<EggRecordEntity>, days: Int, sdf: SimpleDateFormat): List<Pair<String, Float>> {
        val cal = Calendar.getInstance()
        val result = mutableListOf<Pair<String, Float>>()
        val dailyMap = LinkedHashMap<String, Int>()

        repeat(days) {
            dailyMap[sdf.format(cal.time)] = 0
            cal.add(Calendar.DAY_OF_MONTH, -1)
        }

        val sdfLocal = SimpleDateFormat("MM/dd", Locale.ENGLISH)
        records.forEach { rec ->
            val key = sdfLocal.format(Date(rec.collectedAt))
            if (dailyMap.containsKey(key)) dailyMap[key] = (dailyMap[key] ?: 0) + rec.count
        }

        dailyMap.entries.reversed().forEach { (k, v) ->
            result.add(k to v.toFloat())
        }
        return result
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AnalyticsViewModel(FarmManagerApplication.instance) as T
        }
    }
}
