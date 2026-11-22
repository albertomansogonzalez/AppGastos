package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class EnlazarBizumsTest {

    private fun crearFecha(diasDesdeHoy: Int): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, diasDesdeHoy)
        return cal.timeInMillis
    }

    @Test
    fun testBuscarBizumsEnRango30Dias() {
        val gastoRef = Gasto(
            id = 1,
            concepto = "Cena grupo amigos",
            monto = 80.0,
            categoria = "Restaurante",
            fecha = crearFecha(0),
            tipo = TipoTransaccion.GASTO
        )

        val bizumDentroAntes = Gasto(
            id = 2,
            concepto = "Bizum de Pedro",
            monto = 20.0,
            categoria = "Bizum",
            fecha = crearFecha(-10),
            tipo = TipoTransaccion.INGRESO
        )

        val bizumDentroDespues = Gasto(
            id = 3,
            concepto = "Bizum de Ana",
            monto = 20.0,
            categoria = "Bizum",
            fecha = crearFecha(15),
            tipo = TipoTransaccion.INGRESO
        )

        val bizumMismoDia = Gasto(
            id = 4,
            concepto = "Pago bizum Carlos",
            monto = 20.0,
            categoria = "Otros",
            fecha = crearFecha(0),
            tipo = TipoTransaccion.INGRESO
        )

        val bizumFueraPasado = Gasto(
            id = 5,
            concepto = "Bizum antiguo",
            monto = 20.0,
            categoria = "Bizum",
            fecha = crearFecha(-35),
            tipo = TipoTransaccion.INGRESO
        )

        val bizumFueraFuturo = Gasto(
            id = 6,
            concepto = "Bizum futuro lejano",
            monto = 20.0,
            categoria = "Bizum",
            fecha = crearFecha(35),
            tipo = TipoTransaccion.INGRESO
        )

        val ingresoNoBizum = Gasto(
            id = 7,
            concepto = "Transferencia bancaria",
            monto = 50.0,
            categoria = "Transferencia",
            fecha = crearFecha(5),
            tipo = TipoTransaccion.INGRESO
        )

        val gastoBizum = Gasto(
            id = 8,
            concepto = "Bizum enviado cena",
            monto = 25.0,
            categoria = "Bizum",
            fecha = crearFecha(2),
            tipo = TipoTransaccion.GASTO
        )

        val lista = listOf(
            gastoRef,
            bizumDentroAntes,
            bizumDentroDespues,
            bizumMismoDia,
            bizumFueraPasado,
            bizumFueraFuturo,
            ingresoNoBizum,
            gastoBizum
        )

        val encontrados = Gasto.buscarBizumsEnRango(gastoRef, lista, 30)

        assertEquals(3, encontrados.size)
        val ids = encontrados.map { it.id }
        assertTrue(ids.contains(2))
        assertTrue(ids.contains(3))
        assertTrue(ids.contains(4))
        // No deben estar los que están fuera del rango ni los que no son ingresos bizum
        assertTrue(!ids.contains(5))
        assertTrue(!ids.contains(6))
        assertTrue(!ids.contains(7))
        assertTrue(!ids.contains(8))
        assertTrue(!ids.contains(1))
    }

    @Test
    fun testDeteccionPorDescripcion() {
        val gastoRef = Gasto(
            id = 1,
            concepto = "Regalo cumpleaños",
            monto = 50.0,
            categoria = "Otros",
            fecha = crearFecha(0),
            tipo = TipoTransaccion.GASTO
        )

        val ingresoConDescBizum = Gasto(
            id = 2,
            concepto = "Transferencia de Juan",
            monto = 25.0,
            categoria = "Otros",
            descripcion = "parte del bizum regalo",
            fecha = crearFecha(-5),
            tipo = TipoTransaccion.INGRESO
        )

        val encontrados = Gasto.buscarBizumsEnRango(gastoRef, listOf(gastoRef, ingresoConDescBizum), 30)
        assertEquals(1, encontrados.size)
        assertEquals(2, encontrados[0].id)
    }

    @Test
    fun testCalcularDiferenciaDias() {
        val hoy = crearFecha(0)
        val dentroDe3Dias = crearFecha(3)
        val hace5Dias = crearFecha(-5)

        assertEquals(0, Gasto.calcularDiferenciaDias(hoy, hoy))
        assertEquals(3, Gasto.calcularDiferenciaDias(hoy, dentroDe3Dias))
        assertEquals(-5, Gasto.calcularDiferenciaDias(hoy, hace5Dias))
    }
}
