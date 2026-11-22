package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GastoCompensadoTest {

    @Test
    fun testGastoConIngresoAContinuacionMismoMontoSeExcluye() {
        val lista = listOf(
            Gasto(id = 1, concepto = "Compra Zara", monto = 45.0, categoria = "Compras", tipo = TipoTransaccion.GASTO),
            Gasto(id = 2, concepto = "Devolucion Zara", monto = 45.0, categoria = "Devolución", tipo = TipoTransaccion.INGRESO),
            Gasto(id = 3, concepto = "Supermercado", monto = 60.0, categoria = "Alimentación", tipo = TipoTransaccion.GASTO)
        )

        val resultado = Gasto.filtrarGastosSinIngresoAContinuacion(lista)
        assertEquals(1, resultado.size)
        assertEquals("Supermercado", resultado[0].concepto)
        assertEquals(60.0, resultado[0].monto, 0.001)
    }

    @Test
    fun testGastoConIngresoDistintoMontoNoSeExcluye() {
        val lista = listOf(
            Gasto(id = 1, concepto = "Compra Zara", monto = 45.0, categoria = "Compras", tipo = TipoTransaccion.GASTO),
            Gasto(id = 2, concepto = "Bizum amigo", monto = 20.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO),
            Gasto(id = 3, concepto = "Supermercado", monto = 60.0, categoria = "Alimentación", tipo = TipoTransaccion.GASTO)
        )

        val resultado = Gasto.filtrarGastosSinIngresoAContinuacion(lista)
        assertEquals(2, resultado.size)
        assertEquals(listOf("Compra Zara", "Supermercado"), resultado.map { it.concepto })
    }

    @Test
    fun testGastoConIngresoAnteriorCronologicoMismoMontoSeExcluye() {
        val lista = listOf(
            Gasto(id = 2, concepto = "Reembolso", monto = 30.0, categoria = "Devolución", tipo = TipoTransaccion.INGRESO),
            Gasto(id = 1, concepto = "Gasto inicial", monto = 30.0, categoria = "Ocio", tipo = TipoTransaccion.GASTO),
            Gasto(id = 3, concepto = "Gasolina", monto = 50.0, categoria = "Transporte", tipo = TipoTransaccion.GASTO)
        )

        val resultado = Gasto.filtrarGastosSinIngresoAContinuacion(lista)
        assertEquals(1, resultado.size)
        assertEquals("Gasolina", resultado[0].concepto)
    }

    @Test
    fun testUnSoloIngresoSoloCancelaUnGastoIdentico() {
        // Dos compras idénticas de 25€ pero una sola devolución de 25€ a continuación de la segunda
        val lista = listOf(
            Gasto(id = 1, concepto = "Cena 1", monto = 25.0, categoria = "Restaurante", tipo = TipoTransaccion.GASTO),
            Gasto(id = 2, concepto = "Cena 2", monto = 25.0, categoria = "Restaurante", tipo = TipoTransaccion.GASTO),
            Gasto(id = 3, concepto = "Devolución Cena", monto = 25.0, categoria = "Devolución", tipo = TipoTransaccion.INGRESO)
        )

        val resultado = Gasto.filtrarGastosSinIngresoAContinuacion(lista)
        assertEquals(1, resultado.size)
        assertEquals("Cena 1", resultado[0].concepto)
    }

    @Test
    fun testAhorroNoApareceEnGastos() {
        val lista = listOf(
            Gasto(id = 1, concepto = "Ahorro mensual", monto = 100.0, categoria = "Ahorro", tipo = TipoTransaccion.GASTO),
            Gasto(id = 2, concepto = "Farmacia", monto = 15.0, categoria = "Salud", tipo = TipoTransaccion.GASTO)
        )

        val resultado = Gasto.filtrarGastosSinIngresoAContinuacion(lista)
        assertEquals(1, resultado.size)
        assertEquals("Farmacia", resultado[0].concepto)
    }
}
