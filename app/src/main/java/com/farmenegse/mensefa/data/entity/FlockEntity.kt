package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flocks")
data class FlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val count: Int,
    val breed: String,
    val ageWeeks: Int = 0,
    val weightGrams: Float = 0f,
    val healthStatus: String = "GOOD",
    val coopId: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "birds")
data class BirdEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flockId: Long,
    val tagId: String,
    val birthDate: Long = System.currentTimeMillis(),
    val weightGrams: Float = 0f,
    val breed: String = "",
    val notes: String = ""
)

object FlockType {
    const val BROILERS = "BROILERS"
    const val LAYERS = "LAYERS"
    const val YOUNG = "YOUNG"
    const val INCUBATION = "INCUBATION"
    val all = listOf(BROILERS, LAYERS, YOUNG, INCUBATION)
}

object HealthStatus {
    const val GOOD = "GOOD"
    const val FAIR = "FAIR"
    const val POOR = "POOR"
    val all = listOf(GOOD, FAIR, POOR)
}
