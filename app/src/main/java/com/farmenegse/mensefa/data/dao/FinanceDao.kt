package com.farmenegse.mensefa.data.dao

import androidx.room.*
import com.farmenegse.mensefa.data.entity.FinanceRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finance_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<FinanceRecordEntity>>

    @Query("SELECT * FROM finance_records WHERE date >= :start AND date < :end ORDER BY date DESC")
    fun getRecordsInRange(start: Long, end: Long): Flow<List<FinanceRecordEntity>>

    @Query("SELECT SUM(amount) FROM finance_records WHERE type = 'INCOME' AND date >= :start AND date < :end")
    fun getTotalIncomeInRange(start: Long, end: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM finance_records WHERE type = 'EXPENSE' AND date >= :start AND date < :end")
    fun getTotalExpenseInRange(start: Long, end: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM finance_records WHERE type = 'INCOME'")
    fun getTotalIncome(): Flow<Double?>

    @Query("SELECT SUM(amount) FROM finance_records WHERE type = 'EXPENSE'")
    fun getTotalExpense(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: FinanceRecordEntity): Long

    @Update
    suspend fun updateRecord(record: FinanceRecordEntity)

    @Delete
    suspend fun deleteRecord(record: FinanceRecordEntity)
}
