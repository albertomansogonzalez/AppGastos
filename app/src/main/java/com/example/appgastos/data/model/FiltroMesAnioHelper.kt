package com.example.appgastos.data.model

import java.util.Locale

object FiltroMesAnioHelper {
    val NOMBRES_MESES = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    fun nombreMes(mes: Int): String {
        return if (mes in 1..12) NOMBRES_MESES[mes - 1] else ""
    }

    /**
     * Extrae los límites (minAño, minMes) y (maxAño, maxMes) a partir de una lista de claves "yyyy-MM".
     * Devuelve Pair(Pair(minYear, minMonth), Pair(maxYear, maxMonth)) o null si está vacía.
     */
    fun obtenerLimites(mesKeys: List<String>): Pair<Pair<Int, Int>, Pair<Int, Int>>? {
        val validKeys = mesKeys.filter { it.matches(Regex("\\d{4}-\\d{2}")) }.sorted()
        if (validKeys.isEmpty()) return null
        val minParts = validKeys.first().split("-")
        val maxParts = validKeys.last().split("-")
        val min = Pair(minParts[0].toInt(), minParts[1].toInt())
        val max = Pair(maxParts[0].toInt(), maxParts[1].toInt())
        return Pair(min, max)
    }

    fun puedeAvanzarMes(year: Int, month: Int, maxYear: Int, maxMonth: Int): Boolean {
        return (year < maxYear) || (year == maxYear && month < maxMonth)
    }

    fun puedeRetrocederMes(year: Int, month: Int, minYear: Int, minMonth: Int): Boolean {
        return (year > minYear) || (year == minYear && month > minMonth)
    }

    fun puedeAvanzarAno(year: Int, maxYear: Int): Boolean {
        return year < maxYear
    }

    fun puedeRetrocederAno(year: Int, minYear: Int): Boolean {
        return year > minYear
    }

    /**
     * Avanza al siguiente mes. Si llega al final del año y no se ha alcanzado el límite máximo,
     * salta a enero del año siguiente.
     */
    fun siguienteMes(
        year: Int,
        month: Int,
        maxYear: Int,
        maxMonth: Int
    ): Pair<Int, Int> {
        if (!puedeAvanzarMes(year, month, maxYear, maxMonth)) {
            return Pair(year, month)
        }
        return if (month < 12) {
            Pair(year, month + 1)
        } else {
            Pair(year + 1, 1)
        }
    }

    /**
     * Retrocede al mes anterior. Si llega al inicio del año y no se ha alcanzado el límite mínimo,
     * salta a diciembre del año anterior.
     */
    fun anteriorMes(
        year: Int,
        month: Int,
        minYear: Int,
        minMonth: Int
    ): Pair<Int, Int> {
        if (!puedeRetrocederMes(year, month, minYear, minMonth)) {
            return Pair(year, month)
        }
        return if (month > 1) {
            Pair(year, month - 1)
        } else {
            Pair(year - 1, 12)
        }
    }

    /**
     * Cambia el año y ajusta el mes si queda fuera del rango permitido para ese año.
     */
    fun cambiarAno(
        targetYear: Int,
        currentMonth: Int,
        minYear: Int,
        minMonth: Int,
        maxYear: Int,
        maxMonth: Int
    ): Pair<Int, Int> {
        val clampedYear = targetYear.coerceIn(minYear, maxYear)
        val minM = if (clampedYear == minYear) minMonth else 1
        val maxM = if (clampedYear == maxYear) maxMonth else 12
        val clampedMonth = currentMonth.coerceIn(minM, maxM)
        return Pair(clampedYear, clampedMonth)
    }

    /**
     * Devuelve el rango de meses permitidos para un año específico teniendo en cuenta los límites globales.
     */
    fun rangoMesesParaAno(
        year: Int,
        minYear: Int,
        minMonth: Int,
        maxYear: Int,
        maxMonth: Int
    ): IntRange {
        val minM = if (year == minYear) minMonth else 1
        val maxM = if (year == maxYear) maxMonth else 12
        return minM..maxM
    }

    fun formatoMesKey(year: Int, month: Int): String {
        return String.format(Locale.ROOT, "%04d-%02d", year, month)
    }
}
