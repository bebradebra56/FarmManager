package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feed_types")
data class FeedTypeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String = FeedCategory.COMPOUND,
    val unit: String = "kg"
)

@Entity(tableName = "feed_stock")
data class FeedStockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val feedTypeId: Long,
    val quantityKg: Float,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "feed_records")
data class FeedRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val feedTypeId: Long,
    val flockId: Long? = null,
    val amountKg: Float,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)

object FeedCategory {
    const val COMPOUND = "COMPOUND"
    const val GRAIN = "GRAIN"
    const val SUPPLEMENT = "SUPPLEMENT"
    const val VITAMIN = "VITAMIN"
    val all = listOf(COMPOUND, GRAIN, SUPPLEMENT, VITAMIN)
}
