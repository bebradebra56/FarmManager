package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "farm_log")
data class FarmLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val description: String,
    val date: Long = System.currentTimeMillis(),
    val relatedId: Long? = null,
    val relatedType: String? = null
)

object FarmLogType {
    const val ADD_BIRD = "ADD_BIRD"
    const val REMOVE_BIRD = "REMOVE_BIRD"
    const val COLLECT_EGGS = "COLLECT_EGGS"
    const val TREATMENT = "TREATMENT"
    const val VACCINATION = "VACCINATION"
    const val HATCH = "HATCH"
    const val FEED = "FEED"
    const val DEATH = "DEATH"
    const val COOP_CLEAN = "COOP_CLEAN"
    const val FINANCE = "FINANCE"
    const val OTHER = "OTHER"
}
