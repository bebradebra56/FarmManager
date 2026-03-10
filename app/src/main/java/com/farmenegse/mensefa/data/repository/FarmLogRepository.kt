package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.FarmLogDao
import com.farmenegse.mensefa.data.entity.FarmLogEntity
import kotlinx.coroutines.flow.Flow

class FarmLogRepository(private val dao: FarmLogDao) {
    fun getAllLogs(): Flow<List<FarmLogEntity>> = dao.getAllLogs()
    fun getRecentLogs(limit: Int = 50): Flow<List<FarmLogEntity>> = dao.getRecentLogs(limit)
    fun getLogsByType(type: String): Flow<List<FarmLogEntity>> = dao.getLogsByType(type)

    suspend fun addLog(log: FarmLogEntity): Long = dao.insertLog(log)
    suspend fun deleteLog(log: FarmLogEntity) = dao.deleteLog(log)
    suspend fun clearAll() = dao.clearAll()
}
