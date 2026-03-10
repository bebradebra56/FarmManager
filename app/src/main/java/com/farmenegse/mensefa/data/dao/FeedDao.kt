package com.farmenegse.mensefa.data.dao

import androidx.room.*
import com.farmenegse.mensefa.data.entity.FeedRecordEntity
import com.farmenegse.mensefa.data.entity.FeedStockEntity
import com.farmenegse.mensefa.data.entity.FeedTypeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedDao {
    @Query("SELECT * FROM feed_types ORDER BY name ASC")
    fun getAllFeedTypes(): Flow<List<FeedTypeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedType(feedType: FeedTypeEntity): Long

    @Update
    suspend fun updateFeedType(feedType: FeedTypeEntity)

    @Delete
    suspend fun deleteFeedType(feedType: FeedTypeEntity)

    @Query("SELECT * FROM feed_stock ORDER BY lastUpdated DESC")
    fun getAllFeedStock(): Flow<List<FeedStockEntity>>

    @Query("SELECT * FROM feed_stock WHERE feedTypeId = :feedTypeId LIMIT 1")
    suspend fun getStockForFeedType(feedTypeId: Long): FeedStockEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedStock(stock: FeedStockEntity): Long

    @Update
    suspend fun updateFeedStock(stock: FeedStockEntity)

    @Query("SELECT * FROM feed_records ORDER BY date DESC")
    fun getAllFeedRecords(): Flow<List<FeedRecordEntity>>

    @Query("SELECT * FROM feed_records ORDER BY date DESC LIMIT :limit")
    fun getRecentFeedRecords(limit: Int = 20): Flow<List<FeedRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedRecord(record: FeedRecordEntity): Long

    @Delete
    suspend fun deleteFeedRecord(record: FeedRecordEntity)
}
