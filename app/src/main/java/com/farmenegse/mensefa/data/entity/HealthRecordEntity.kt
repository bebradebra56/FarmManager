package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_records")
data class HealthRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flockId: Long? = null,
    val birdId: Long? = null,
    val type: String,
    val description: String,
    val treatment: String = "",
    val medication: String = "",
    val affectedCount: Int = 0,
    val date: Long = System.currentTimeMillis()
)

object HealthEventType {
    const val DISEASE = "DISEASE"
    const val TREATMENT = "TREATMENT"
    const val VACCINATION = "VACCINATION"
    const val DEATH = "DEATH"
    const val CHECKUP = "CHECKUP"
    val all = listOf(DISEASE, TREATMENT, VACCINATION, DEATH, CHECKUP)
}
