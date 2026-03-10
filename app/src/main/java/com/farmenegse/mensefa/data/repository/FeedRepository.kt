package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.FeedDao
import com.farmenegse.mensefa.data.entity.FeedRecordEntity
import com.farmenegse.mensefa.data.entity.FeedStockEntity
import com.farmenegse.mensefa.data.entity.FeedTypeEntity
import kotlinx.coroutines.flow.Flow

class FeedRepository(private val dao: FeedDao) {
    fun getAllFeedTypes(): Flow<List<FeedTypeEntity>> = dao.getAllFeedTypes()
    fun getAllFeedStock(): Flow<List<FeedStockEntity>> = dao.getAllFeedStock()
    fun getAllFeedRecords(): Flow<List<FeedRecordEntity>> = dao.getAllFeedRecords()
    fun getRecentFeedRecords(): Flow<List<FeedRecordEntity>> = dao.getRecentFeedRecords()

    suspend fun addFeedType(feedType: FeedTypeEntity): Long = dao.insertFeedType(feedType)
    suspend fun updateFeedType(feedType: FeedTypeEntity) = dao.updateFeedType(feedType)
    suspend fun deleteFeedType(feedType: FeedTypeEntity) = dao.deleteFeedType(feedType)

    suspend fun getStockForFeedType(feedTypeId: Long): FeedStockEntity? =
        dao.getStockForFeedType(feedTypeId)

    suspend fun updateStock(feedTypeId: Long, quantity: Float) {
        val existing = dao.getStockForFeedType(feedTypeId)
        if (existing != null) {
            dao.updateFeedStock(existing.copy(quantityKg = quantity, lastUpdated = System.currentTimeMillis()))
        } else {
            dao.insertFeedStock(FeedStockEntity(feedTypeId = feedTypeId, quantityKg = quantity))
        }
    }

    suspend fun addFeedRecord(record: FeedRecordEntity): Long {
        val existing = dao.getStockForFeedType(record.feedTypeId)
        if (existing != null) {
            val newQty = (existing.quantityKg - record.amountKg).coerceAtLeast(0f)
            dao.updateFeedStock(existing.copy(quantityKg = newQty, lastUpdated = System.currentTimeMillis()))
        }
        return dao.insertFeedRecord(record)
    }

    suspend fun deleteFeedRecord(record: FeedRecordEntity) = dao.deleteFeedRecord(record)
}
