package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.FlockDao
import com.farmenegse.mensefa.data.entity.BirdEntity
import com.farmenegse.mensefa.data.entity.FlockEntity
import kotlinx.coroutines.flow.Flow

class FlockRepository(private val dao: FlockDao) {
    fun getAllFlocks(): Flow<List<FlockEntity>> = dao.getAllFlocks()
    fun getTotalChickenCount(): Flow<Int?> = dao.getTotalChickenCount()
    suspend fun getFlockById(id: Long): FlockEntity? = dao.getFlockById(id)
    fun getBirdsForFlock(flockId: Long): Flow<List<BirdEntity>> = dao.getBirdsForFlock(flockId)

    suspend fun addFlock(flock: FlockEntity): Long = dao.insertFlock(flock)
    suspend fun updateFlock(flock: FlockEntity) = dao.updateFlock(flock)
    suspend fun deleteFlock(flock: FlockEntity) = dao.deleteFlock(flock)

    suspend fun addBird(bird: BirdEntity): Long = dao.insertBird(bird)
    suspend fun deleteBird(bird: BirdEntity) = dao.deleteBird(bird)
}
