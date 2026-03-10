package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.EggDao
import com.farmenegse.mensefa.data.entity.EggRecordEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class EggRepository(private val dao: EggDao) {
    fun getAllEggRecords(): Flow<List<EggRecordEntity>> = dao.getAllEggRecords()
    fun getRecentEggRecords(limit: Int = 30): Flow<List<EggRecordEntity>> = dao.getRecentEggRecords(limit)

    fun getTodayEggCount(): Flow<Int?> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val end = cal.timeInMillis
        return dao.getTotalEggsInRange(start, end)
    }

    fun getEggRecordsInRange(start: Long, end: Long): Flow<List<EggRecordEntity>> =
        dao.getEggRecordsInRange(start, end)

    suspend fun addEggRecord(record: EggRecordEntity): Long = dao.insertEggRecord(record)
    suspend fun deleteEggRecord(record: EggRecordEntity) = dao.deleteEggRecord(record)
}
