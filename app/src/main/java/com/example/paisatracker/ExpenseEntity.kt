package com.example.paisatracker

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    indices = [Index(value = ["notificationKey"], unique = true)]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountPaisa: Long,
    val sourceApp: String,
    val category: String,
    val timeMillis: Long,
    val title: String,
    val notificationKey: String?
)
