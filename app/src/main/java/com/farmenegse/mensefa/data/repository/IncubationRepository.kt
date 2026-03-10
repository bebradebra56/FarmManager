package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.IncubationDao
import com.farmenegse.mensefa.data.entity.IncubationBatchEntity
import kotlinx.coroutines.flow.Flow

class IncubationRepository(private val dao: IncubationDao) {
    fun getAllBatches(): Flow<List<IncubationBatchEntity>> = dao.getAllBatches()
    fun getActiveBatches(): Flow<List<IncubationBatchEntity>> = dao.getActiveBatches()
    suspend fun getBatchById(id: Long): IncubationBatchEntity? = dao.getBatchById(id)

    suspend fun addBatch(batch: IncubationBatchEntity): Long = dao.insertBatch(batch)
    suspend fun updateBatch(batch: IncubationBatchEntity) = dao.updateBatch(batch)
    suspend fun deleteBatch(batch: IncubationBatchEntity) = dao.deleteBatch(batch)
}
