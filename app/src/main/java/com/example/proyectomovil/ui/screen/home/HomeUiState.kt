package com.example.proyectomovil.ui.screen.home

import androidx.compose.ui.graphics.Color
import com.example.proyectomovil.domain.model.Category
import com.example.proyectomovil.domain.model.Transaction
import com.example.proyectomovil.ui.components.BalanceView
import com.example.proyectomovil.ui.components.PieChartData
import java.time.YearMonth

/**
 * Estado de la UI de la pantalla Home
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val currentMonth: YearMonth = YearMonth.now(),
    val balance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val expensesByCategory: Map<Category, Double> = emptyMap(),
    val isBalanceVisible: Boolean = true,
    val selectedBalanceView: BalanceView = BalanceView.INCOME,
    val userName: String = "Usuario",
    val error: String? = null
) {
    /**
     * Obtiene el porcentaje de cada categoría respecto al total de gastos
     */
    fun getCategoryPercentages(): Map<Category, Double> {
        if (totalExpense == 0.0) return emptyMap()

        return expensesByCategory.mapValues { (_, amount) ->
            (amount / totalExpense) * 100
        }
    }

    /**
     * Obtiene las top 3 categorías con mayor gasto
     */
    fun getTopCategories(limit: Int = 3): List<Pair<Category, Double>> {
        return expensesByCategory.entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { it.key to it.value }
    }

    /**
     * Verifica si hay datos para mostrar
     */
    fun hasData(): Boolean {
        return recentTransactions.isNotEmpty()
    }

    /**
     * Obtiene el mensaje de saludo según la hora
     */
    fun getGreetingMessage(): String {
        val hour = java.time.LocalTime.now().hour
        return when (hour) {
            in 0..11 -> "¡Buenos días, $userName!"
            in 12..18 -> "¡Buenas tardes, $userName!"
            else -> "¡Buenas noches, $userName!"
        }
    }

    /**
     * Convierte los datos de gastos por categoría a formato PieChart
     */
    fun getPieChartData(): List<PieChartData> {
        if (totalExpense == 0.0 || expensesByCategory.isEmpty()) {
            return emptyList()
        }

        return expensesByCategory
            .filter { it.value > 0 } // Solo categorías con gastos
            .map { (category, amount) ->
                val percentage = ((amount / totalExpense) * 100).toFloat()
                PieChartData(
                    label = category.name,
                    value = amount,
                    color = Color(category.color),
                    percentage = percentage
                )
            }
            .sortedByDescending { it.percentage } // Ordenar por porcentaje descendente
    }
}