package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "egg_records")
data class EggRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flockId: Long? = null,
    val count: Int,
    val size: String = EggSize.MEDIUM,
    val defectsCount: Int = 0,
    val notes: String = "",
    val collectedAt: Long = System.currentTimeMillis()
)

object EggSize {
    const val SMALL = "SMALL"
    const val MEDIUM = "MEDIUM"
    const val LARGE = "LARGE"
    val all = listOf(SMALL, MEDIUM, LARGE)
}
