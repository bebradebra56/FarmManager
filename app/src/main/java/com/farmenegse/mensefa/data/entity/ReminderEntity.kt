package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = ReminderCategory.OTHER,
    val dueDate: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false
)

object ReminderCategory {
    const val VACCINATION = "VACCINATION"
    const val EQUIPMENT = "EQUIPMENT"
    const val CLEANING = "CLEANING"
    const val INCUBATION = "INCUBATION"
    const val FEEDING = "FEEDING"
    const val OTHER = "OTHER"
    val all = listOf(VACCINATION, EQUIPMENT, CLEANING, INCUBATION, FEEDING, OTHER)
}
