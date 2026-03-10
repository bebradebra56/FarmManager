package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incubation_batches")
data class IncubationBatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val startDate: Long = System.currentTimeMillis(),
    val eggCount: Int,
    val temperature: Float = 37.5f,
    val humidity: Float = 55f,
    val turnsPerDay: Int = 3,
    val notes: String = "",
    val status: String = IncubationStatus.ACTIVE
)

object IncubationStatus {
    const val ACTIVE = "ACTIVE"
    const val LOCKDOWN = "LOCKDOWN"
    const val HATCHED = "HATCHED"
    const val FAILED = "FAILED"
    val all = listOf(ACTIVE, LOCKDOWN, HATCHED, FAILED)
}
