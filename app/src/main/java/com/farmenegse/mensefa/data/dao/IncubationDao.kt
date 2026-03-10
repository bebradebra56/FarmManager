package com.farmenegse.mensefa.data.dao

import androidx.room.*
import com.farmenegse.mensefa.data.entity.IncubationBatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncubationDao {
    @Query("SELECT * FROM incubation_batches ORDER BY startDate DESC")
    fun getAllBatches(): Flow<List<IncubationBatchEntity>>

    @Query("SELECT * FROM incubation_batches WHERE status = 'ACTIVE' OR status = 'LOCKDOWN' ORDER BY startDate DESC")
    fun getActiveBatches(): Flow<List<IncubationBatchEntity>>

    @Query("SELECT * FROM incubation_batches WHERE id = :id")
    suspend fun getBatchById(id: Long): IncubationBatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: IncubationBatchEntity): Long

    @Update
    suspend fun updateBatch(batch: IncubationBatchEntity)

    @Delete
    suspend fun deleteBatch(batch: IncubationBatchEntity)
}
