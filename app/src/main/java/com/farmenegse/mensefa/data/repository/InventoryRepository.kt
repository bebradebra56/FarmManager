package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.InventoryDao
import com.farmenegse.mensefa.data.entity.InventoryItemEntity
import kotlinx.coroutines.flow.Flow

class InventoryRepository(private val dao: InventoryDao) {
    fun getAllItems(): Flow<List<InventoryItemEntity>> = dao.getAllItems()
    fun getLowStockItems(): Flow<List<InventoryItemEntity>> = dao.getLowStockItems()
    fun getItemsByCategory(category: String): Flow<List<InventoryItemEntity>> = dao.getItemsByCategory(category)

    suspend fun addItem(item: InventoryItemEntity): Long = dao.insertItem(item)
    suspend fun updateItem(item: InventoryItemEntity) = dao.updateItem(item)
    suspend fun deleteItem(item: InventoryItemEntity) = dao.deleteItem(item)
}
