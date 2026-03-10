package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "coops")
data class CoopEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val capacity: Int,
    val temperature: Float = 20f,
    val humidity: Float = 60f,
    val ventilation: String = "GOOD",
    val waterStatus: String = "OK",
    val lastCleaned: Long? = null,
    val notes: String = ""
)
