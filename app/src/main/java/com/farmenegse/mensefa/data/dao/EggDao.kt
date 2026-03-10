package com.farmenegse.mensefa.data.dao

import androidx.room.*
import com.farmenegse.mensefa.data.entity.EggRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EggDao {
    @Query("SELECT * FROM egg_records ORDER BY collectedAt DESC")
    fun getAllEggRecords(): Flow<List<EggRecordEntity>>

    @Query("SELECT * FROM egg_records WHERE collectedAt >= :start AND collectedAt < :end ORDER BY collectedAt DESC")
    fun getEggRecordsInRange(start: Long, end: Long): Flow<List<EggRecordEntity>>

    @Query("SELECT SUM(count) FROM egg_records WHERE collectedAt >= :start AND collectedAt < :end")
    fun getTotalEggsInRange(start: Long, end: Long): Flow<Int?>

    @Query("SELECT * FROM egg_records ORDER BY collectedAt DESC LIMIT :limit")
    fun getRecentEggRecords(limit: Int = 30): Flow<List<EggRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEggRecord(record: EggRecordEntity): Long

    @Update
    suspend fun updateEggRecord(record: EggRecordEntity)

    @Delete
    suspend fun deleteEggRecord(record: EggRecordEntity)
}
