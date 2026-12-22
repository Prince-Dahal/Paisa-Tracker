package com.example.paisatracker

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val dao: ExpenseDao) {
    fun expensesNewestFirst(): Flow<List<ExpenseEntity>> = dao.getExpensesNewestFirst()

    fun monthlyExpenses(startMillis: Long, endMillis: Long): Flow<List<ExpenseEntity>> =
        dao.getExpensesInRange(startMillis, endMillis)

    suspend fun addManual(
        title: String,
        amountPaisa: Long,
        timeMillis: Long,
        category: String = "Personal"
    ): Boolean =
        dao.insert(
            ExpenseEntity(
                amountPaisa = amountPaisa,
                sourceApp = "Manual",
                category = category,
                timeMillis = timeMillis,
                title = title,
                notificationKey = null,
            )
        ) > 0

    suspend fun addDetected(expense: ExpenseEntity): Boolean = dao.insert(expense) > 0

    suspend fun deleteExpense(id: Long) = dao.deleteById(id)

    suspend fun monthlyTotalPaisa(startMillis: Long, endMillis: Long): Long =
        dao.getTotalAmountPaisaInRange(startMillis, endMillis)
}
