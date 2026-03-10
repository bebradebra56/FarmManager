package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.CoopDao
import com.farmenegse.mensefa.data.entity.CoopEntity
import kotlinx.coroutines.flow.Flow

class CoopRepository(private val dao: CoopDao) {
    fun getAllCoops(): Flow<List<CoopEntity>> = dao.getAllCoops()
    fun getCoopCount(): Flow<Int> = dao.getCoopCount()
    suspend fun getCoopById(id: Long): CoopEntity? = dao.getCoopById(id)

    suspend fun addCoop(coop: CoopEntity): Long = dao.insertCoop(coop)
    suspend fun updateCoop(coop: CoopEntity) = dao.updateCoop(coop)
    suspend fun deleteCoop(coop: CoopEntity) = dao.deleteCoop(coop)
}
