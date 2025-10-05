package com.example.proyectomovil.core.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateFormats {

    // Formatters
    val ISO_DATE: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE // yyyy-MM-dd
    val DISPLAY_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val DISPLAY_DATE_SHORT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM")
    val MONTH_YEAR: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
    val YEAR_MONTH: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM")

    /**
     * Convierte LocalDate a String en formato ISO (yyyy-MM-dd)
     */
    fun LocalDate.toIsoString(): String {
        return this.format(ISO_DATE)
    }

    /**
     * Convierte String en formato ISO a LocalDate
     */
    fun String.toLocalDate(): LocalDate {
        return LocalDate.parse(this, ISO_DATE)
    }

    /**
     * Formatea LocalDate para mostrar en UI (dd/MM/yyyy)
     */
    fun LocalDate.toDisplayString(): String {
        return this.format(DISPLAY_DATE)
    }

    /**
     * Formatea LocalDate en formato corto (dd MMM)
     */
    fun LocalDate.toShortDisplayString(): String {
        return this.format(DISPLAY_DATE_SHORT)
    }

    /**
     * Obtiene el nombre del mes y año (Enero 2025)
     */
    fun YearMonth.toDisplayString(): String {
        val locale = Locale.getDefault()
        val monthName = this.month.getDisplayName(TextStyle.FULL, locale)
        return "$monthName ${this.year}"
    }

    /**
     * Obtiene el primer día del mes
     */
    fun YearMonth.firstDay(): LocalDate {
        return this.atDay(1)
    }

    /**
     * Obtiene el último día del mes
     */
    fun YearMonth.lastDay(): LocalDate {
        return this.atEndOfMonth()
    }

    /**
     * Convierte YearMonth a String en formato yyyy-MM
     */
    fun YearMonth.toIsoString(): String {
        return this.format(YEAR_MONTH)
    }

    /**
     * Obtiene el YearMonth actual
     */
    fun currentYearMonth(): YearMonth {
        return YearMonth.now()
    }

    /**
     * Obtiene la fecha actual
     */
    fun currentDate(): LocalDate {
        return LocalDate.now()
    }

    /**
     * Verifica si una fecha está en el mes actual
     */
    fun LocalDate.isInCurrentMonth(): Boolean {
        val current = currentYearMonth()
        return this.year == current.year && this.monthValue == current.monthValue
    }

    /**
     * Obtiene el YearMonth de una fecha
     */
    fun LocalDate.toYearMonth(): YearMonth {
        return YearMonth.of(this.year, this.month)
    }

    /**
     * Navega al mes anterior
     */
    fun YearMonth.previousMonth(): YearMonth {
        return this.minusMonths(1)
    }

    /**
     * Navega al mes siguiente
     */
    fun YearMonth.nextMonth(): YearMonth {
        return this.plusMonths(1)
    }

    /**
     * Verifica si es el mes actual
     */
    fun YearMonth.isCurrentMonth(): Boolean {
        return this == currentYearMonth()
    }
}