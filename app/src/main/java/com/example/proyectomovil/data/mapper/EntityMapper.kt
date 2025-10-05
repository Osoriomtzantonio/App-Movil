package com.example.proyectomovil.data.mapper

import com.example.proyectomovil.data.local.entity.CategoryEntity
import com.example.proyectomovil.data.local.entity.TransactionEntity
import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.model.Transaction
import java.time.LocalDate

/**
 * Convierte CategoryEntity a Category (modelo de dominio)
 */
fun CategoryEntity.toDomainModel(): Category {
    return Category(
        id = this.id,
        name = this.name,
        icon = this.icon,
        color = this.color
    )
}

/**
 * Convierte Category a CategoryEntity
 */
fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = this.id,
        name = this.name,
        icon = this.icon,
        color = this.color
    )
}

/**
 * Convierte TransactionEntity a Transaction (modelo de dominio)
 * Nota: Este método no carga la categoría relacionada, debe hacerse aparte
 */
fun TransactionEntity.toDomainModel(category: Category? = null): Transaction {
    return Transaction(
        id = this.id,
        amount = this.amount,
        type = Transaction.TransactionType.valueOf(this.type),
        category = category,
        date = LocalDate.parse(this.date),
        note = this.note
    )
}

/**
 * Convierte Transaction a TransactionEntity
 */
fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = this.id,
        amount = this.amount,
        type = this.type.name,
        categoryId = this.category?.id,
        date = this.date.toString(),
        note = this.note
    )
}
