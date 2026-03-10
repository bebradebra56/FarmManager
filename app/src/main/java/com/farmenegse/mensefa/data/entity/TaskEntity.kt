package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = TaskCategory.OTHER,
    val dueDate: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val isRecurring: Boolean = false,
    val recurIntervalDays: Int = 1,
    val priority: String = TaskPriority.MEDIUM
)

object TaskCategory {
    const val EGGS = "EGGS"
    const val WATER = "WATER"
    const val FEEDING = "FEEDING"
    const val CLEANING = "CLEANING"
    const val HEALTH = "HEALTH"
    const val INCUBATION = "INCUBATION"
    const val OTHER = "OTHER"
    val all = listOf(EGGS, WATER, FEEDING, CLEANING, HEALTH, INCUBATION, OTHER)
}

object TaskPriority {
    const val LOW = "LOW"
    const val MEDIUM = "MEDIUM"
    const val HIGH = "HIGH"
    val all = listOf(LOW, MEDIUM, HIGH)
}
