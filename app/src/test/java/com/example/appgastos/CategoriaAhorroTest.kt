package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoriaAhorroTest {

    @Test
    fun testEsAhorroDetectaStringAhorroEnConcepto() {
        val gasto1 = Gasto(
            concepto = "Traspaso a cuenta Ahorro",
            monto = 150.0,
            categoria = "Ahorro",
            tipo = TipoTransaccion.GASTO
        )
        val gasto2 = Gasto(
            concepto = "Ahorro mensual periódico",
            monto = 200.0,
            categoria = "Otros",
            tipo = TipoTransaccion.GASTO
        )
        val gasto3 = Gasto(
            concepto = "Aportación hucha ahorro",
            monto = 50.0,
            categoria = "Otros",
            tipo = TipoTransaccion.GASTO
        )
        val gastoComun = Gasto(
            concepto = "Supermercado Mercadona",
            monto = 45.0,
            categoria = "Alimentación",
            tipo = TipoTransaccion.GASTO
        )

        assertTrue(gasto1.esAhorro)
        assertTrue(gasto2.esAhorro)
        assertTrue(gasto3.esAhorro)
        assertFalse(gastoComun.esAhorro)
    }

    @Test
    fun testFiltradoPorCategoriaAhorro() {
        val lista = listOf(
            Gasto(concepto = "Ahorro mensual", monto = 100.0, categoria = "Ahorro", tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Gasolina", monto = 50.0, categoria = "Transporte", tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Hucha vacaciones", monto = 75.0, categoria = "Ahorro", tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Nómina", monto = 1800.0, categoria = "Nómina", tipo = TipoTransaccion.INGRESO)
        )

        val soloAhorro = lista.filter { it.esAhorro }
        assertEquals(2, soloAhorro.size)
        assertEquals(175.0, soloAhorro.sumOf { it.monto }, 0.001)
    }

    @Test
    fun testFiltroGastosExcluyeAhorros() {
        val lista = listOf(
            Gasto(concepto = "Ahorro mensual", monto = 100.0, categoria = "Ahorro", tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Gasolina", monto = 50.0, categoria = "Transporte", tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Restaurante", monto = 40.0, categoria = "Alimentación", tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Bizum recibido", monto = 30.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)
        )

        val soloGastosSinAhorro = lista.filter { !it.esIngreso && !it.esAhorro }
        assertEquals(2, soloGastosSinAhorro.size)
        assertEquals(90.0, soloGastosSinAhorro.sumOf { it.monto }, 0.001)
    }
}
