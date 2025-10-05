package com.example.proyectomovil.data.repository

import com.example.proyectomovil.data.local.dao.CategoryDao
import com.example.proyectomovil.data.local.dao.TransactionDao
import com.example.proyectomovil.data.local.entity.CategoryEntity
import com.example.proyectomovil.data.local.entity.TransactionEntity
import com.example.proyectomovil.data.mapper.toDomainModel
import com.example.proyectomovil.data.mapper.toEntity
import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExpensesRepository(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao
) {

    // Transaction operations
    fun getAllTransactions(): Flow<List<TransactionEntity>> =
        transactionDao.getAllTransactions()

    // Métodos con modelos de dominio
    fun getAllTransactionsDomain(): Flow<List<Transaction>> =
        getAllTransactions().map { entities ->
            entities.map { entity ->
                val category = entity.categoryId?.let { getCategoryById(it)?.toDomainModel() }
                entity.toDomainModel(category)
            }
        }

    suspend fun getTransactionById(id: Long): TransactionEntity? =
        transactionDao.getTransactionById(id)

    suspend fun getTransactionByIdDomain(id: Long): Transaction? {
        val entity = transactionDao.getTransactionById(id) ?: return null
        val category = entity.categoryId?.let { getCategoryById(it)?.toDomainModel() }
        return entity.toDomainModel(category)
    }

    fun getTransactionsByDateRange(startDate: String, endDate: String): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByDateRange(startDate, endDate)

    fun getTransactionsByCategory(categoryId: Long): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByCategory(categoryId)

    fun getTransactionsByType(type: String): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByType(type)

    fun getTransactionsByMonth(month: String): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByMonth(month)

    suspend fun insertTransaction(transaction: TransactionEntity): Long =
        transactionDao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) =
        transactionDao.updateTransaction(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) =
        transactionDao.deleteTransaction(transaction)

    suspend fun deleteTransactionById(id: Long) =
        transactionDao.deleteTransactionById(id)

    // Category operations
    fun getAllCategories(): Flow<List<CategoryEntity>> =
        categoryDao.getAllCategories()

    // Métodos con modelos de dominio
    fun getAllCategoriesDomain(): Flow<List<Category>> =
        categoryDao.getAllCategories().map { entities ->
            entities.map { it.toDomainModel() }
        }

    suspend fun getCategoryById(id: Long): CategoryEntity? =
        categoryDao.getCategoryById(id)

    suspend fun getCategoryByIdDomain(id: Long): Category? =
        categoryDao.getCategoryById(id)?.toDomainModel()

    suspend fun getCategoryByName(name: String): CategoryEntity? =
        categoryDao.getCategoryByName(name)

    suspend fun insertCategory(category: CategoryEntity): Long =
        categoryDao.insertCategory(category)

    suspend fun updateCategory(category: CategoryEntity) =
        categoryDao.updateCategory(category)

    suspend fun deleteCategory(category: CategoryEntity) =
        categoryDao.deleteCategory(category)

    // Business logic operations
    fun getMonthlyBalance(month: String): Flow<Double> =
        getTransactionsByMonth(month).map { transactions ->
            transactions.fold(0.0) { acc, transaction ->
                when (transaction.type) {
                    "INGRESO" -> acc + transaction.amount
                    "GASTO" -> acc - transaction.amount
                    else -> acc
                }
            }
        }

    fun getMonthlyIncomes(month: String): Flow<Double> =
        getTransactionsByMonth(month).map { transactions ->
            transactions.filter { it.type == "INGRESO" }
                .sumOf { it.amount }
        }

    fun getMonthlyExpenses(month: String): Flow<Double> =
        getTransactionsByMonth(month).map { transactions ->
            transactions.filter { it.type == "GASTO" }
                .sumOf { it.amount }
        }

    fun getExpensesByCategory(month: String): Flow<Map<CategoryEntity, Double>> =
        getTransactionsByMonth(month).map { transactions ->
            transactions.filter { it.type == "GASTO" && it.categoryId != null }
                .groupBy { it.categoryId }
                .mapNotNull { (categoryId, transactionList) ->
                    categoryId?.let { id ->
                        getCategoryById(id)?.let { category ->
                            category to transactionList.sumOf { it.amount }
                        }
                    }
                }
                .toMap()
        }

    fun getExpensesByCategoryDomain(month: String): Flow<Map<Category, Double>> =
        getTransactionsByMonth(month).map { transactions ->
            transactions.filter { it.type == "GASTO" && it.categoryId != null }
                .groupBy { it.categoryId }
                .mapNotNull { (categoryId, transactionList) ->
                    categoryId?.let { id ->
                        getCategoryById(id)?.toDomainModel()?.let { category ->
                            category to transactionList.sumOf { it.amount }
                        }
                    }
                }
                .toMap()
        }
}