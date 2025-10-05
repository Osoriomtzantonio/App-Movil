package com.example.proyectomovil.domain.usecase

import com.example.proyectomovil.data.repository.ExpensesRepository
import com.example.proyectomovil.domain.model.Transaction

class AddTransaction(
    private val repository: ExpensesRepository
) {
    /**
     * Agrega una nueva transacción validando los datos
     * @return Result con el ID de la transacción creada o un error
     */
    suspend operator fun invoke(transaction: Transaction): Result<Long> {
        return try {
            // Validar la transacción
            if (!transaction.isValid()) {
                return Result.failure(IllegalArgumentException("El monto debe ser mayor a 0"))
            }

            // Validar que la categoría exista si se proporciona
            if (transaction.category != null) {
                val categoryExists = repository.getCategoryById(transaction.category.id)
                if (categoryExists == null) {
                    return Result.failure(IllegalArgumentException("La categoría seleccionada no existe"))
                }
            }

            // Insertar la transacción
            val transactionId = repository.insertTransaction(transaction.toEntity())

            Result.success(transactionId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza una transacción existente
     */
    suspend fun update(transaction: Transaction): Result<Unit> {
        return try {
            if (!transaction.isValid()) {
                return Result.failure(IllegalArgumentException("El monto debe ser mayor a 0"))
            }

            if (transaction.id == 0L) {
                return Result.failure(IllegalArgumentException("No se puede actualizar una transacción sin ID"))
            }

            repository.updateTransaction(transaction.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Elimina una transacción
     */
    suspend fun delete(transactionId: Long): Result<Unit> {
        return try {
            repository.deleteTransactionById(transactionId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}