package com.example.appgastos

import com.example.appgastos.data.model.FiltroMesAnioHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FiltroMesAnioTest {

    @Test
    fun testNombresMeses() {
        assertEquals("Enero", FiltroMesAnioHelper.nombreMes(1))
        assertEquals("Noviembre", FiltroMesAnioHelper.nombreMes(11))
        assertEquals("Diciembre", FiltroMesAnioHelper.nombreMes(12))
        assertEquals("", FiltroMesAnioHelper.nombreMes(0))
        assertEquals("", FiltroMesAnioHelper.nombreMes(13))
    }

    @Test
    fun testObtenerLimites() {
        val keys = listOf("2026-11", "2026-10", "2025-01", "2024-05", "2025-12")
        val limites = FiltroMesAnioHelper.obtenerLimites(keys)
        assertEquals(Pair(2024, 5), limites?.first)
        assertEquals(Pair(2026, 11), limites?.second)

        // Lista con un único mes
        val limitesUno = FiltroMesAnioHelper.obtenerLimites(listOf("2026-03"))
        assertEquals(Pair(2026, 3), limitesUno?.first)
        assertEquals(Pair(2026, 3), limitesUno?.second)

        // Lista vacía
        assertNull(FiltroMesAnioHelper.obtenerLimites(emptyList()))
    }

    @Test
    fun testLimitesDeNavegacionPorMes() {
        // Límites: Mayo 2024 (2024-05) a Noviembre 2026 (2026-11)
        val minYear = 2024
        val minMonth = 5
        val maxYear = 2026
        val maxMonth = 11

        // En el límite superior: Noviembre 2026
        assertFalse(FiltroMesAnioHelper.puedeAvanzarMes(2026, 11, maxYear, maxMonth))
        assertTrue(FiltroMesAnioHelper.puedeRetrocederMes(2026, 11, minYear, minMonth))
        assertEquals(Pair(2026, 11), FiltroMesAnioHelper.siguienteMes(2026, 11, maxYear, maxMonth))
        assertEquals(Pair(2026, 10), FiltroMesAnioHelper.anteriorMes(2026, 11, minYear, minMonth))

        // En el límite inferior: Mayo 2024
        assertFalse(FiltroMesAnioHelper.puedeRetrocederMes(2024, 5, minYear, minMonth))
        assertTrue(FiltroMesAnioHelper.puedeAvanzarMes(2024, 5, maxYear, maxMonth))
        assertEquals(Pair(2024, 5), FiltroMesAnioHelper.anteriorMes(2024, 5, minYear, minMonth))
        assertEquals(Pair(2024, 6), FiltroMesAnioHelper.siguienteMes(2024, 5, maxYear, maxMonth))

        // Cambio de año hacia adelante: Diciembre 2025 -> Enero 2026
        assertTrue(FiltroMesAnioHelper.puedeAvanzarMes(2025, 12, maxYear, maxMonth))
        assertEquals(Pair(2026, 1), FiltroMesAnioHelper.siguienteMes(2025, 12, maxYear, maxMonth))

        // Cambio de año hacia atrás: Enero 2026 -> Diciembre 2025
        assertTrue(FiltroMesAnioHelper.puedeRetrocederMes(2026, 1, minYear, minMonth))
        assertEquals(Pair(2025, 12), FiltroMesAnioHelper.anteriorMes(2026, 1, minYear, minMonth))
    }

    @Test
    fun testLimitesDeNavegacionPorAno() {
        val minYear = 2024
        val maxYear = 2026

        assertTrue(FiltroMesAnioHelper.puedeAvanzarAno(2024, maxYear))
        assertTrue(FiltroMesAnioHelper.puedeAvanzarAno(2025, maxYear))
        assertFalse(FiltroMesAnioHelper.puedeAvanzarAno(2026, maxYear))

        assertFalse(FiltroMesAnioHelper.puedeRetrocederAno(2024, minYear))
        assertTrue(FiltroMesAnioHelper.puedeRetrocederAno(2025, minYear))
        assertTrue(FiltroMesAnioHelper.puedeRetrocederAno(2026, minYear))
    }

    @Test
    fun testCambiarAnoAjustaMes() {
        val minYear = 2024
        val minMonth = 5
        val maxYear = 2026
        val maxMonth = 11

        // Al cambiar al año 2024 (cuyo límite inferior es mes 5):
        // Si el mes seleccionado era Febrero (2), se ajusta a Mayo (5)
        val res1 = FiltroMesAnioHelper.cambiarAno(2024, 2, minYear, minMonth, maxYear, maxMonth)
        assertEquals(Pair(2024, 5), res1)

        // Si el mes seleccionado era Agosto (8), se mantiene en Agosto
        val res2 = FiltroMesAnioHelper.cambiarAno(2024, 8, minYear, minMonth, maxYear, maxMonth)
        assertEquals(Pair(2024, 8), res2)

        // Al cambiar al año 2026 (cuyo límite superior es mes 11):
        // Si el mes seleccionado era Diciembre (12), se ajusta a Noviembre (11)
        val res3 = FiltroMesAnioHelper.cambiarAno(2026, 12, minYear, minMonth, maxYear, maxMonth)
        assertEquals(Pair(2026, 11), res3)

        // En un año intermedio (2025), se permiten del 1 al 12
        val res4 = FiltroMesAnioHelper.cambiarAno(2025, 1, minYear, minMonth, maxYear, maxMonth)
        assertEquals(Pair(2025, 1), res4)
        val res5 = FiltroMesAnioHelper.cambiarAno(2025, 12, minYear, minMonth, maxYear, maxMonth)
        assertEquals(Pair(2025, 12), res5)
    }

    @Test
    fun testRangoMesesParaAno() {
        val minYear = 2024
        val minMonth = 5
        val maxYear = 2026
        val maxMonth = 11

        assertEquals(5..12, FiltroMesAnioHelper.rangoMesesParaAno(2024, minYear, minMonth, maxYear, maxMonth))
        assertEquals(1..12, FiltroMesAnioHelper.rangoMesesParaAno(2025, minYear, minMonth, maxYear, maxMonth))
        assertEquals(1..11, FiltroMesAnioHelper.rangoMesesParaAno(2026, minYear, minMonth, maxYear, maxMonth))
    }
}
