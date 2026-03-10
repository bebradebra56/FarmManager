package com.farmenegse.mensefa.data.dao

import androidx.room.*
import com.farmenegse.mensefa.data.entity.BirdEntity
import com.farmenegse.mensefa.data.entity.FlockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlockDao {
    @Query("SELECT * FROM flocks ORDER BY createdAt DESC")
    fun getAllFlocks(): Flow<List<FlockEntity>>

    @Query("SELECT * FROM flocks WHERE id = :id")
    suspend fun getFlockById(id: Long): FlockEntity?

    @Query("SELECT SUM(count) FROM flocks")
    fun getTotalChickenCount(): Flow<Int?>

    @Query("SELECT * FROM flocks WHERE type = :type ORDER BY createdAt DESC")
    fun getFlocksByType(type: String): Flow<List<FlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlock(flock: FlockEntity): Long

    @Update
    suspend fun updateFlock(flock: FlockEntity)

    @Delete
    suspend fun deleteFlock(flock: FlockEntity)

    @Query("SELECT * FROM birds WHERE flockId = :flockId ORDER BY id DESC")
    fun getBirdsForFlock(flockId: Long): Flow<List<BirdEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBird(bird: BirdEntity): Long

    @Delete
    suspend fun deleteBird(bird: BirdEntity)
}
