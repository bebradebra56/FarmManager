package com.farmenegse.mensefa.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.farmenegse.mensefa.data.dao.*
import com.farmenegse.mensefa.data.entity.*

@Database(
    entities = [
        FlockEntity::class,
        BirdEntity::class,
        EggRecordEntity::class,
        IncubationBatchEntity::class,
        FeedTypeEntity::class,
        FeedStockEntity::class,
        FeedRecordEntity::class,
        HealthRecordEntity::class,
        CoopEntity::class,
        TaskEntity::class,
        FinanceRecordEntity::class,
        InventoryItemEntity::class,
        ReminderEntity::class,
        FarmLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FarmDatabase : RoomDatabase() {
    abstract fun flockDao(): FlockDao
    abstract fun eggDao(): EggDao
    abstract fun incubationDao(): IncubationDao
    abstract fun feedDao(): FeedDao
    abstract fun healthDao(): HealthDao
    abstract fun coopDao(): CoopDao
    abstract fun taskDao(): TaskDao
    abstract fun financeDao(): FinanceDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun reminderDao(): ReminderDao
    abstract fun farmLogDao(): FarmLogDao
}
