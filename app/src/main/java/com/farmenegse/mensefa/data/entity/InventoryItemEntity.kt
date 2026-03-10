package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = InventoryCategory.OTHER,
    val quantity: Float,
    val unit: String,
    val minQuantity: Float = 0f,
    val notes: String = ""
)

object InventoryCategory {
    const val FEED = "FEED"
    const val MEDICINE = "MEDICINE"
    const val EQUIPMENT = "EQUIPMENT"
    const val BEDDING = "BEDDING"
    const val OTHER = "OTHER"
    val all = listOf(FEED, MEDICINE, EQUIPMENT, BEDDING, OTHER)
}
