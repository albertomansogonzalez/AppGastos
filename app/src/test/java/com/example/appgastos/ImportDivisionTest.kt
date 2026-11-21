package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Locale

class ImportDivisionTest {

    private val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT)
    private val date = sdf.parse("21/11/2026")!!.time

    private fun dividirEntreDos(monto: Double): Double {
        return BigDecimal.valueOf(Math.abs(monto))
            .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP)
            .toDouble()
    }

    @Test
    fun testDivisionPorDosRedondeoCorrecto() {
        assertEquals(50.00, dividirEntreDos(100.00), 0.0001)
        assertEquals(35.00, dividirEntreDos(69.99), 0.0001) // 34.995 -> 35.00
        assertEquals(12.25, dividirEntreDos(24.50), 0.0001)
        assertEquals(1000.00, dividirEntreDos(2000.00), 0.0001)
        assertEquals(0.51, dividirEntreDos(1.01), 0.0001) // 0.505 -> 0.51
        assertEquals(0.50, dividirEntreDos(1.00), 0.0001)
    }

    @Test
    fun testGastosEIngresosDivididosSeCreanCorrectamente() {
        // Gasto de 80€ en el CSV -> importado como 40€
        val gasto = Gasto(
            concepto = "Compra supermercado",
            monto = dividirEntreDos(80.0),
            categoria = "Alimentación",
            fecha = date,
            tipo = TipoTransaccion.GASTO
        )
        assertEquals(40.0, gasto.monto, 0.0001)
        assertEquals(TipoTransaccion.GASTO, gasto.tipo)

        // Nómina de 2400€ en el CSV -> importada como 1200€
        val nomina = Gasto(
            concepto = "Nómina Noviembre",
            monto = dividirEntreDos(2400.0),
            categoria = "Nómina",
            fecha = date,
            tipo = TipoTransaccion.INGRESO
        )
        assertEquals(1200.0, nomina.monto, 0.0001)
        assertEquals(TipoTransaccion.INGRESO, nomina.tipo)
        assertTrue(nomina.esNomina)
    }

    @Test
    fun testDeduplicacionConImportesDivididos() {
        val existingDbItem = Gasto(
            concepto = "Cena restaurante",
            monto = dividirEntreDos(60.0), // 30.0 en BD
            categoria = "Ocio",
            fecha = date,
            tipo = TipoTransaccion.GASTO
        )

        val incomingItem = Gasto(
            concepto = "  cena restaurante  ",
            monto = dividirEntreDos(60.0), // 30.0 al reimportar
            categoria = "Restaurante",
            fecha = date,
            tipo = TipoTransaccion.GASTO
        )

        val (nuevos, duplicados) = Gasto.filterNewGastos(listOf(incomingItem), listOf(existingDbItem))
        assertEquals(0, nuevos.size)
        assertEquals(1, duplicados.size)
    }
}
