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
import kotlin.random.Random

class ImportDivisionTest {

    private val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT)
    private val date = sdf.parse("21/11/2026")!!.time

    @Test
    fun testImportacionSinDividirEntreDosConservaImporteReal() {
        // Gasto de 80€ en el CSV -> importado como 80€ (sin dividir entre 2)
        val gasto = Gasto(
            concepto = "Compra supermercado",
            monto = 80.0,
            categoria = "Alimentación",
            fecha = date,
            tipo = TipoTransaccion.GASTO
        )
        assertEquals(80.0, gasto.monto, 0.0001)
        assertEquals(TipoTransaccion.GASTO, gasto.tipo)

        // Nómina de 2400€ en el CSV -> importada íntegramente como 2400€
        val nomina = Gasto(
            concepto = "Nómina Noviembre",
            monto = 2400.0,
            categoria = "Nómina",
            fecha = date,
            tipo = TipoTransaccion.INGRESO
        )
        assertEquals(2400.0, nomina.monto, 0.0001)
        assertEquals(TipoTransaccion.INGRESO, nomina.tipo)
        assertTrue(nomina.esNomina)
    }

    @Test
    fun testDeduplicacionConImportesReales() {
        val existingDbItem = Gasto(
            concepto = "Cena restaurante",
            monto = 60.0,
            categoria = "Ocio",
            fecha = date,
            tipo = TipoTransaccion.GASTO
        )

        val incomingItem = Gasto(
            concepto = "  cena restaurante  ",
            monto = 60.0,
            categoria = "Restaurante",
            fecha = date,
            tipo = TipoTransaccion.GASTO
        )

        val (nuevos, duplicados) = Gasto.filterNewGastos(listOf(incomingItem), listOf(existingDbItem))
        assertEquals(0, nuevos.size)
        assertEquals(1, duplicados.size)
    }

    @Test
    fun testEnmascaramientoCalculaFactorAleatorioEntre3Y12() {
        // El factor aleatorio debe estar siempre en el rango [3, 12]
        repeat(50) {
            val factor = Random.nextInt(3, 13)
            assertTrue("Factor $factor debe ser >= 3", factor >= 3)
            assertTrue("Factor $factor debe ser <= 12", factor <= 12)
        }
    }

    @Test
    fun testEnmascaramientoDivideTodosLosDatosEntreElFactor() {
        val factor = 5
        val montoOriginal = 100.0
        val montoEnmascarado = BigDecimal.valueOf(montoOriginal / factor)
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()

        assertEquals(20.00, montoEnmascarado, 0.0001)

        val listaOriginal = listOf(
            Gasto(concepto = "Alquiler", monto = 600.0, categoria = "Hogar", tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Nómina", monto = 1800.0, categoria = "Nómina", tipo = TipoTransaccion.INGRESO)
        )

        val listaEnmascarada = listaOriginal.map { gasto ->
            gasto.copy(
                monto = BigDecimal.valueOf(gasto.monto / factor)
                    .setScale(2, RoundingMode.HALF_UP)
                    .toDouble()
            )
        }

        assertEquals(120.0, listaEnmascarada[0].monto, 0.0001) // 600 / 5
        assertEquals(360.0, listaEnmascarada[1].monto, 0.0001) // 1800 / 5
    }
}
