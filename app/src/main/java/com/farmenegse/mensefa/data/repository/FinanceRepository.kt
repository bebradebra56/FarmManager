package com.farmenegse.mensefa.data.repository

import com.farmenegse.mensefa.data.dao.FinanceDao
import com.farmenegse.mensefa.data.entity.FinanceRecordEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class FinanceRepository(private val dao: FinanceDao) {
    fun getAllRecords(): Flow<List<FinanceRecordEntity>> = dao.getAllRecords()
    fun getTotalIncome(): Flow<Double?> = dao.getTotalIncome()
    fun getTotalExpense(): Flow<Double?> = dao.getTotalExpense()

    fun getThisMonthRecords(): Flow<List<FinanceRecordEntity>> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis
        return dao.getRecordsInRange(start, end)
    }

    fun getMonthlyIncome(start: Long, end: Long): Flow<Double?> = dao.getTotalIncomeInRange(start, end)
    fun getMonthlyExpense(start: Long, end: Long): Flow<Double?> = dao.getTotalExpenseInRange(start, end)

    suspend fun addRecord(record: FinanceRecordEntity): Long = dao.insertRecord(record)
    suspend fun updateRecord(record: FinanceRecordEntity) = dao.updateRecord(record)
    suspend fun deleteRecord(record: FinanceRecordEntity) = dao.deleteRecord(record)
}
