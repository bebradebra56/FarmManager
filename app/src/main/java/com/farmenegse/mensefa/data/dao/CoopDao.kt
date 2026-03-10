package com.farmenegse.mensefa.data.dao

import androidx.room.*
import com.farmenegse.mensefa.data.entity.CoopEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CoopDao {
    @Query("SELECT * FROM coops ORDER BY name ASC")
    fun getAllCoops(): Flow<List<CoopEntity>>

    @Query("SELECT * FROM coops WHERE id = :id")
    suspend fun getCoopById(id: Long): CoopEntity?

    @Query("SELECT COUNT(*) FROM coops")
    fun getCoopCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoop(coop: CoopEntity): Long

    @Update
    suspend fun updateCoop(coop: CoopEntity)

    @Delete
    suspend fun deleteCoop(coop: CoopEntity)
}
