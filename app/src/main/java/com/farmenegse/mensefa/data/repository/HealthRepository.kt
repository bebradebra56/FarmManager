package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.HealthDao
import com.farmenegse.mensefa.data.entity.HealthRecordEntity
import kotlinx.coroutines.flow.Flow

class HealthRepository(private val dao: HealthDao) {
    fun getAllHealthRecords(): Flow<List<HealthRecordEntity>> = dao.getAllHealthRecords()
    fun getHealthRecordsByType(type: String): Flow<List<HealthRecordEntity>> = dao.getHealthRecordsByType(type)
    fun getHealthRecordsForFlock(flockId: Long): Flow<List<HealthRecordEntity>> = dao.getHealthRecordsForFlock(flockId)

    suspend fun addHealthRecord(record: HealthRecordEntity): Long = dao.insertHealthRecord(record)
    suspend fun updateHealthRecord(record: HealthRecordEntity) = dao.updateHealthRecord(record)
    suspend fun deleteHealthRecord(record: HealthRecordEntity) = dao.deleteHealthRecord(record)
}
