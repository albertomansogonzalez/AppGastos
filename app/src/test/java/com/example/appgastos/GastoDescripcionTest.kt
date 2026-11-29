package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.screens.filtrarPorTexto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GastoDescripcionTest {

    @Test
    fun `gasto sin descripcion devuelve null en descripcion y muestra concepto`() {
        val gasto = Gasto(
            concepto = "Mercadona compra semanal",
            monto = 55.40,
            categoria = "Alimentación",
            tipo = TipoTransaccion.GASTO
        )

        assertNull(gasto.descripcion)
        val textoMostrado = if (!gasto.descripcion.isNullOrBlank()) gasto.descripcion else gasto.concepto
        assertEquals("Mercadona compra semanal", textoMostrado)
    }

    @Test
    fun `gasto con descripcion muestra descripcion en lugar de concepto`() {
        val gasto = Gasto(
            concepto = "TFR 29384 BIZUM",
            monto = 20.0,
            categoria = "Ocio",
            tipo = TipoTransaccion.GASTO,
            descripcion = "Cena de cumpleaños de Carlos"
        )

        assertEquals("Cena de cumpleaños de Carlos", gasto.descripcion)
        val textoMostrado = if (!gasto.descripcion.isNullOrBlank()) gasto.descripcion else gasto.concepto
        assertEquals("Cena de cumpleaños de Carlos", textoMostrado)
    }

    @Test
    fun `gasto con descripcion vacia o en blanco recurre al concepto por defecto`() {
        val gasto1 = Gasto(
            concepto = "Gasolina Repsol",
            monto = 60.0,
            categoria = "Transporte",
            tipo = TipoTransaccion.GASTO,
            descripcion = ""
        )
        val gasto2 = Gasto(
            concepto = "Gasolina Repsol",
            monto = 60.0,
            categoria = "Transporte",
            tipo = TipoTransaccion.GASTO,
            descripcion = "   "
        )

        val texto1 = if (!gasto1.descripcion.isNullOrBlank()) gasto1.descripcion else gasto1.concepto
        val texto2 = if (!gasto2.descripcion.isNullOrBlank()) gasto2.descripcion else gasto2.concepto

        assertEquals("Gasolina Repsol", texto1)
        assertEquals("Gasolina Repsol", texto2)
    }

    @Test
    fun `la descripcion no afecta a la deteccion de duplicados con matches`() {
        val fecha = 1732000000000L
        val gastoSinDesc = Gasto(
            concepto = "Cafeteria",
            monto = 2.50,
            categoria = "Alimentación",
            fecha = fecha,
            tipo = TipoTransaccion.GASTO,
            descripcion = null
        )
        val gastoConDesc = Gasto(
            concepto = "Cafeteria",
            monto = 2.50,
            categoria = "Alimentación",
            fecha = fecha,
            tipo = TipoTransaccion.GASTO,
            descripcion = "Desayuno con compañeros"
        )

        assertTrue(gastoSinDesc.matches(gastoConDesc))
        assertTrue(gastoConDesc.matches(gastoSinDesc))
    }

    @Test
    fun `descripcion con palabra clave de ahorro o nomina se detecta adecuadamente`() {
        val gastoAhorro = Gasto(
            concepto = "Transferencia periódica",
            monto = 200.0,
            categoria = "Otros",
            tipo = TipoTransaccion.GASTO,
            descripcion = "Hucha vacaciones 2026"
        )
        assertTrue(gastoAhorro.esAhorro)

        val ingresoNomina = Gasto(
            concepto = "Abono transferencia",
            monto = 1800.0,
            categoria = "Ingresos",
            tipo = TipoTransaccion.INGRESO,
            descripcion = "Sueldo empresa mensual"
        )
        assertTrue(ingresoNomina.esNomina)
    }

    @Test
    fun `campo extra nota se guarda independiente del titulo y se incluye en busqueda`() {
        val gasto = Gasto(
            id = 1L,
            concepto = "TFR 1234",
            monto = 45.0,
            categoria = "Restaurante",
            tipo = TipoTransaccion.GASTO,
            descripcion = "Cena cumpleaños",
            nota = "Con amigos del trabajo en pizzería"
        )
        val otroGasto = Gasto(
            id = 2L,
            concepto = "Mercadona",
            monto = 30.0,
            categoria = "Alimentación",
            tipo = TipoTransaccion.GASTO
        )

        assertEquals("Cena cumpleaños", gasto.descripcion)
        assertEquals("Con amigos del trabajo en pizzería", gasto.nota)
        assertNull(otroGasto.nota)

        // La nota no afecta a matches (deduplicación)
        assertTrue(gasto.matches(gasto.copy(nota = null)))

        // La búsqueda por texto encuentra el movimiento por el campo extra Descripción (nota)
        val filtrados = filtrarPorTexto(listOf(gasto, otroGasto), "pizzeria")
        assertEquals(1, filtrados.size)
        assertEquals(1L, filtrados.first().id)
    }
}
