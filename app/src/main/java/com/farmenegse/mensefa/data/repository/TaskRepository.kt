package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.TaskDao
import com.farmenegse.mensefa.data.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class TaskRepository(private val dao: TaskDao) {
    fun getAllTasks(): Flow<List<TaskEntity>> = dao.getAllTasks()
    fun getPendingTasks(): Flow<List<TaskEntity>> = dao.getPendingTasks()

    fun getTodayTasks(): Flow<List<TaskEntity>> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val end = cal.timeInMillis
        return dao.getTasksForDay(start, end)
    }

    fun getTodayTaskCount(): Flow<Int> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val end = cal.timeInMillis
        return dao.getTodayTaskCount(start, end)
    }

    suspend fun addTask(task: TaskEntity): Long = dao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = dao.deleteTask(task)
    suspend fun toggleComplete(task: TaskEntity) = dao.updateTask(task.copy(isCompleted = !task.isCompleted))
}
