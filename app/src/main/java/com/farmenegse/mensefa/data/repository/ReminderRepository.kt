package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.ReminderDao
import com.farmenegse.mensefa.data.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

class ReminderRepository(private val dao: ReminderDao) {
    fun getAllReminders(): Flow<List<ReminderEntity>> = dao.getAllReminders()
    fun getPendingReminders(): Flow<List<ReminderEntity>> = dao.getPendingReminders()
    fun getOverdueCount(now: Long = System.currentTimeMillis()): Flow<Int> = dao.getOverdueCount(now)

    suspend fun addReminder(reminder: ReminderEntity): Long = dao.insertReminder(reminder)
    suspend fun updateReminder(reminder: ReminderEntity) = dao.updateReminder(reminder)
    suspend fun deleteReminder(reminder: ReminderEntity) = dao.deleteReminder(reminder)
    suspend fun markDone(reminder: ReminderEntity) = dao.updateReminder(reminder.copy(isCompleted = true))
}
