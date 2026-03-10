package com.farmenegse.mensefa.data.dao

import androidx.room.*
import com.farmenegse.mensefa.data.entity.HealthRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    @Query("SELECT * FROM health_records ORDER BY date DESC")
    fun getAllHealthRecords(): Flow<List<HealthRecordEntity>>

    @Query("SELECT * FROM health_records WHERE type = :type ORDER BY date DESC")
    fun getHealthRecordsByType(type: String): Flow<List<HealthRecordEntity>>

    @Query("SELECT * FROM health_records WHERE flockId = :flockId ORDER BY date DESC")
    fun getHealthRecordsForFlock(flockId: Long): Flow<List<HealthRecordEntity>>

    @Query("SELECT COUNT(*) FROM health_records WHERE type = 'DEATH' AND date >= :start AND date < :end")
    fun getMortalityInRange(start: Long, end: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthRecord(record: HealthRecordEntity): Long

    @Update
    suspend fun updateHealthRecord(record: HealthRecordEntity)

    @Delete
    suspend fun deleteHealthRecord(record: HealthRecordEntity)
}
