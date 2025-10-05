package com.example.proyectomovil.domain.usecase

import com.example.proyectomovil.data.repository.ExpensesRepository
import com.example.proyectomovil.domain.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * Caso de uso para obtener el resumen mensual de gastos e ingresos
 */
class GetMonthlySummary(
    private val repository: ExpensesRepository
) {
    /**
     * Obtiene el resumen completo del mes
     * @param yearMonth El mes y año en formato YearMonth
     * @return Flow con el resumen mensual
     */
    operator fun invoke(yearMonth: YearMonth): Flow<MonthlySummary> {
        val monthString = yearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"))

        val balanceFlow = repository.getMonthlyBalance(monthString)
        val incomesFlow = repository.getMonthlyIncomes(monthString)
        val expensesFlow = repository.getMonthlyExpenses(monthString)
        val expensesByCategoryFlow = repository.getExpensesByCategoryDomain(monthString)

        return combine(
            balanceFlow,
            incomesFlow,
            expensesFlow,
            expensesByCategoryFlow
        ) { balance, incomes, expenses, expensesByCategory ->
            MonthlySummary(
                month = yearMonth,
                balance = balance,
                totalIncomes = incomes,
                totalExpenses = expenses,
                expensesByCategory = expensesByCategory
            )
        }
    }

    /**
     * Obtiene solo el balance del mes
     */
    fun getBalance(yearMonth: YearMonth): Flow<Double> {
        val monthString = yearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"))
        return repository.getMonthlyBalance(monthString)
    }

    /**
     * Obtiene solo los ingresos del mes
     */
    fun getIncomes(yearMonth: YearMonth): Flow<Double> {
        val monthString = yearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"))
        return repository.getMonthlyIncomes(monthString)
    }

    /**
     * Obtiene solo los gastos del mes
     */
    fun getExpenses(yearMonth: YearMonth): Flow<Double> {
        val monthString = yearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"))
        return repository.getMonthlyExpenses(monthString)
    }
}

/**
 * Modelo que representa el resumen mensual
 */
data class MonthlySummary(
    val month: YearMonth,
    val balance: Double,
    val totalIncomes: Double,
    val totalExpenses: Double,
    val expensesByCategory: Map<Category, Double>
) {
    /**
     * Calcula el porcentaje de cada categoría respecto al total de gastos
     */
    fun getCategoryPercentages(): Map<Category, Double> {
        if (totalExpenses == 0.0) return emptyMap()

        return expensesByCategory.mapValues { (_, amount) ->
            (amount / totalExpenses) * 100
        }
    }

    /**
     * Obtiene las categorías ordenadas por mayor gasto
     */
    fun getTopCategories(limit: Int = 5): List<Pair<Category, Double>> {
        return expensesByCategory.entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { it.key to it.value }
    }

    /**
     * Verifica si el mes está en balance positivo
     */
    fun isPositiveBalance(): Boolean = balance >= 0

    /**
     * Obtiene el porcentaje de ahorro del mes
     */
    fun getSavingsPercentage(): Double {
        if (totalIncomes == 0.0) return 0.0
        return (balance / totalIncomes) * 100
    }
}