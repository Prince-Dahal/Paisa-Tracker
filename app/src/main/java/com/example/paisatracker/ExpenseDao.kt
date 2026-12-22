package com.example.paisatracker

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY timeMillis DESC")
    fun getExpensesNewestFirst(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM expenses WHERE timeMillis >= :startMillis AND timeMillis < :endMillis")
    fun getExpensesInRange(startMillis: Long, endMillis: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT COALESCE(SUM(amountPaisa), 0) FROM expenses WHERE timeMillis >= :startMillis AND timeMillis < :endMillis")
    suspend fun getTotalAmountPaisaInRange(startMillis: Long, endMillis: Long): Long
}
