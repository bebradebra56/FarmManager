package com.farmenegse.mensefa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "finance_records")
data class FinanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val category: String,
    val amount: Double,
    val description: String = "",
    val date: Long = System.currentTimeMillis()
)

object FinanceType {
    const val INCOME = "INCOME"
    const val EXPENSE = "EXPENSE"
}

object IncomeCategory {
    const val EGGS_SOLD = "EGGS SOLD"
    const val CHICKEN_SOLD = "CHICKEN SOLD"
    const val CHICKS_SOLD = "CHICKS SOLD"
    const val OTHER = "OTHER"
    val all = listOf(EGGS_SOLD, CHICKEN_SOLD, CHICKS_SOLD, OTHER)
}

object ExpenseCategory {
    const val FEED = "FEED"
    const val MEDICINE = "MEDICINE"
    const val ELECTRICITY = "ELECTRICITY"
    const val EQUIPMENT = "EQUIPMENT"
    const val LABOR = "LABOR"
    const val OTHER = "OTHER"
    val all = listOf(FEED, MEDICINE, ELECTRICITY, EQUIPMENT, LABOR, OTHER)
}
