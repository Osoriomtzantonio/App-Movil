package com.example.proyectomovil.domain.model

import com.example.proyectomovil.data.local.entity.TransactionEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val category: Category?,
    val date: LocalDate,
    val note: String?
) {
    enum class TransactionType {
        GASTO,
        INGRESO;

        override fun toString(): String {
            return when (this) {
                GASTO -> "GASTO"
                INGRESO -> "INGRESO"
            }
        }

        companion object {
            fun fromString(value: String): TransactionType {
                return when (value.uppercase()) {
                    "GASTO" -> GASTO
                    "INGRESO" -> INGRESO
                    else -> throw IllegalArgumentException("Unknown transaction type: $value")
                }
            }
        }
    }

    fun toEntity(): TransactionEntity {
        return TransactionEntity(
            id = id,
            amount = amount,
            type = type.toString(),
            categoryId = category?.id,
            date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
            note = note
        )
    }

    companion object {
        fun fromEntity(entity: TransactionEntity, category: Category?): Transaction {
            return Transaction(
                id = entity.id,
                amount = entity.amount,
                type = TransactionType.fromString(entity.type),
                category = category,
                date = LocalDate.parse(entity.date, DateTimeFormatter.ISO_LOCAL_DATE),
                note = entity.note
            )
        }
    }

    fun isValid(): Boolean {
        return amount > 0
    }
}