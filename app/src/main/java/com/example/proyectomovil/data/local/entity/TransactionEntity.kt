package com.example.proyectomovil.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val type: String, // "GASTO" | "INGRESO"
    val categoryId: Long?,
    val date: String, // ISO yyyy-MM-dd
    val note: String?
)