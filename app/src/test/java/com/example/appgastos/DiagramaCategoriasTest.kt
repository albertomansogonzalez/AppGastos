package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.screens.agruparGastosPorCategoria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagramaCategoriasTest {

    @Test
    fun testAgruparGastosPorCategoriaVacio() {
        val resultado = agruparGastosPorCategoria(emptyList(), emptyList())
        assertTrue(resultado.isEmpty())
    }

    @Test
    fun testAgruparGastosPorCategoriaCalculaSumasYPorcentajes() {
        val g1 = Gasto(id = 1L, concepto = "Supermercado", monto = 100.0, categoria = "Alimentación", fecha = 1000L, tipo = TipoTransaccion.GASTO)
        val g2 = Gasto(id = 2L, concepto = "Repsol", monto = 50.0, categoria = "Gasolina", fecha = 2000L, tipo = TipoTransaccion.GASTO)
        val g3 = Gasto(id = 3L, concepto = "Zara", monto = 50.0, categoria = "Ropa", fecha = 3000L, tipo = TipoTransaccion.GASTO)

        val gastos = listOf(g1, g2, g3)
        val resultado = agruparGastosPorCategoria(gastos, gastos)

        assertEquals(3, resultado.size)
        // Ordenado por mayor monto
        assertEquals("Alimentación", resultado[0].categoria)
        assertEquals(100.0, resultado[0].totalMonto, 0.001)
        assertEquals(50.0f, resultado[0].porcentaje, 0.01f)
        assertEquals(1, resultado[0].cantidad)

        assertEquals(50.0, resultado[1].totalMonto, 0.001)
        assertEquals(25.0f, resultado[1].porcentaje, 0.01f)

        assertEquals(50.0, resultado[2].totalMonto, 0.001)
        assertEquals(25.0f, resultado[2].porcentaje, 0.01f)
    }

    @Test
    fun testAgruparGastosTieneEnCuentaBizumsEnlazados() {
        // Gasto en Restaurante de 100€ con un bizum enlazado de 40€ -> Neto = 60€
        val bizum = Gasto(id = 10L, concepto = "Bizum cena", monto = 40.0, categoria = "Bizum", fecha = 1500L, tipo = TipoTransaccion.INGRESO)
        val gastoRestaurante = Gasto(
            id = 1L,
            concepto = "Cena grupo",
            monto = 100.0,
            categoria = "Restaurante",
            fecha = 1000L,
            tipo = TipoTransaccion.GASTO,
            bizumsEnlazados = listOf(10L)
        )
        // Gasto en Alimentación de 40€ sin bizums
        val gastoAlimentacion = Gasto(id = 2L, concepto = "Pan", monto = 40.0, categoria = "Alimentación", fecha = 2000L, tipo = TipoTransaccion.GASTO)

        val todos = listOf(gastoRestaurante, gastoAlimentacion, bizum)
        val gastos = listOf(gastoRestaurante, gastoAlimentacion)

        val resultado = agruparGastosPorCategoria(gastos, todos)

        // Total neto = 60 + 40 = 100€
        assertEquals(2, resultado.size)
        assertEquals("Restaurante", resultado[0].categoria)
        assertEquals(60.0, resultado[0].totalMonto, 0.001)
        assertEquals(60.0f, resultado[0].porcentaje, 0.01f)

        assertEquals("Alimentación", resultado[1].categoria)
        assertEquals(40.0, resultado[1].totalMonto, 0.001)
        assertEquals(40.0f, resultado[1].porcentaje, 0.01f)
    }

    @Test
    fun testAgruparGastosConCategoriasRepetidas() {
        val g1 = Gasto(id = 1L, concepto = "Mercadona", monto = 30.0, categoria = "Alimentación", fecha = 1000L, tipo = TipoTransaccion.GASTO)
        val g2 = Gasto(id = 2L, concepto = "Carrefour", monto = 20.0, categoria = "Alimentación", fecha = 2000L, tipo = TipoTransaccion.GASTO)

        val gastos = listOf(g1, g2)
        val resultado = agruparGastosPorCategoria(gastos, gastos)

        assertEquals(1, resultado.size)
        assertEquals("Alimentación", resultado[0].categoria)
        assertEquals(50.0, resultado[0].totalMonto, 0.001)
        assertEquals(100.0f, resultado[0].porcentaje, 0.01f)
        assertEquals(2, resultado[0].cantidad)
    }
}
