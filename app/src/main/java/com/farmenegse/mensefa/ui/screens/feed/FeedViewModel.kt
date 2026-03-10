package com.farmenegse.mensefa.ui.screens.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FeedUiState(
    val feedTypes: List<FeedTypeEntity> = emptyList(),
    val feedStock: List<FeedStockEntity> = emptyList(),
    val feedRecords: List<FeedRecordEntity> = emptyList(),
    val flocks: List<FlockEntity> = emptyList(),
    val showAddTypeDialog: Boolean = false,
    val showAddRecordDialog: Boolean = false,
    val showStockDialog: Boolean = false
)

class FeedViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                app.feedRepository.getAllFeedTypes(),
                app.feedRepository.getAllFeedStock(),
                app.feedRepository.getRecentFeedRecords()
            ) { types, stock, records ->
                _state.update { it.copy(feedTypes = types, feedStock = stock, feedRecords = records) }
            }.collect()
        }
        viewModelScope.launch {
            app.flockRepository.getAllFlocks().collect { flocks ->
                _state.update { it.copy(flocks = flocks) }
            }
        }
    }

    fun addFeedType(name: String, type: String, unit: String) {
        viewModelScope.launch {
            app.feedRepository.addFeedType(FeedTypeEntity(name = name, type = type, unit = unit))
            _state.update { it.copy(showAddTypeDialog = false) }
        }
    }

    fun updateStock(feedTypeId: Long, quantity: Float) {
        viewModelScope.launch {
            app.feedRepository.updateStock(feedTypeId, quantity)
            _state.update { it.copy(showStockDialog = false) }
        }
    }

    fun addFeedRecord(feedTypeId: Long, flockId: Long?, amountKg: Float, notes: String) {
        viewModelScope.launch {
            val record = FeedRecordEntity(feedTypeId = feedTypeId, flockId = flockId, amountKg = amountKg, notes = notes)
            app.feedRepository.addFeedRecord(record)
            app.farmLogRepository.addLog(FarmLogEntity(
                type = FarmLogType.FEED,
                description = "Fed ${amountKg}kg of feed"
            ))
            _state.update { it.copy(showAddRecordDialog = false) }
        }
    }

    fun deleteFeedRecord(record: FeedRecordEntity) {
        viewModelScope.launch { app.feedRepository.deleteFeedRecord(record) }
    }

    fun getStockForType(typeId: Long): FeedStockEntity? =
        _state.value.feedStock.find { it.feedTypeId == typeId }

    fun getTypeName(typeId: Long): String =
        _state.value.feedTypes.find { it.id == typeId }?.name ?: "Unknown"

    fun showAddTypeDialog() = _state.update { it.copy(showAddTypeDialog = true) }
    fun hideAddTypeDialog() = _state.update { it.copy(showAddTypeDialog = false) }
    fun showAddRecordDialog() = _state.update { it.copy(showAddRecordDialog = true) }
    fun hideAddRecordDialog() = _state.update { it.copy(showAddRecordDialog = false) }
    fun showStockDialog() = _state.update { it.copy(showStockDialog = true) }
    fun hideStockDialog() = _state.update { it.copy(showStockDialog = false) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FeedViewModel(FarmManagerApplication.instance) as T
        }
    }
}
