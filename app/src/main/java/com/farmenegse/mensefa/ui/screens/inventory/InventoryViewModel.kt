package com.farmenegse.mensefa.ui.screens.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class InventoryUiState(
    val items: List<InventoryItemEntity> = emptyList(),
    val lowStockItems: List<InventoryItemEntity> = emptyList(),
    val selectedCategory: String = "ALL",
    val showAddDialog: Boolean = false,
    val editItem: InventoryItemEntity? = null
)

class InventoryViewModel(private val app: FarmManagerApplication) : ViewModel() {

    private val _state = MutableStateFlow(InventoryUiState())
    val state: StateFlow<InventoryUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.inventoryRepository.getAllItems().collect { items ->
                _state.update { it.copy(items = items) }
            }
        }
        viewModelScope.launch {
            app.inventoryRepository.getLowStockItems().collect { items ->
                _state.update { it.copy(lowStockItems = items) }
            }
        }
    }

    fun addItem(name: String, category: String, quantity: Float, unit: String, minQuantity: Float, notes: String) {
        viewModelScope.launch {
            val item = InventoryItemEntity(name = name, category = category, quantity = quantity, unit = unit, minQuantity = minQuantity, notes = notes)
            app.inventoryRepository.addItem(item)
            _state.update { it.copy(showAddDialog = false) }
        }
    }

    fun updateItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            app.inventoryRepository.updateItem(item)
            _state.update { it.copy(editItem = null) }
        }
    }

    fun deleteItem(item: InventoryItemEntity) {
        viewModelScope.launch { app.inventoryRepository.deleteItem(item) }
    }

    fun filteredItems(): List<InventoryItemEntity> {
        val s = _state.value
        return if (s.selectedCategory == "ALL") s.items else s.items.filter { it.category == s.selectedCategory }
    }

    fun setCategory(cat: String) = _state.update { it.copy(selectedCategory = cat) }
    fun showAddDialog() = _state.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() = _state.update { it.copy(showAddDialog = false) }
    fun startEdit(item: InventoryItemEntity) = _state.update { it.copy(editItem = item) }
    fun stopEdit() = _state.update { it.copy(editItem = null) }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                InventoryViewModel(FarmManagerApplication.instance) as T
        }
    }
}
