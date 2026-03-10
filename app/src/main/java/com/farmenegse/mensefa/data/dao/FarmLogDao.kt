package com.farmenegse.mensefa.data.dao

import androidx.room.*
import com.farmenegse.mensefa.data.entity.FarmLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmLogDao {
    @Query("SELECT * FROM farm_log ORDER BY date DESC")
    fun getAllLogs(): Flow<List<FarmLogEntity>>

    @Query("SELECT * FROM farm_log WHERE type = :type ORDER BY date DESC")
    fun getLogsByType(type: String): Flow<List<FarmLogEntity>>

    @Query("SELECT * FROM farm_log ORDER BY date DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 50): Flow<List<FarmLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: FarmLogEntity): Long

    @Delete
    suspend fun deleteLog(log: FarmLogEntity)

    @Query("DELETE FROM farm_log")
    suspend fun clearAll()
}
