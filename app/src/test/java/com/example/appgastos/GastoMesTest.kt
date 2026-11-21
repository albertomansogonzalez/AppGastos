package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.ResumenMes
import com.example.appgastos.data.model.TipoTransaccion
import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale

class GastoMesTest {

    private val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT)

    @Test
    fun testMesKeyAndDisplay() {
        val fechaNov = sdf.parse("15/11/2026")!!.time
        val gasto = Gasto(
            concepto = "Compra",
            monto = 50.0,
            categoria = "Alimentación",
            fecha = fechaNov,
            tipo = TipoTransaccion.GASTO
        )

        assertEquals("2026-11", gasto.mesKey)
        assertEquals("Noviembre 2026", gasto.mesDisplay)
    }

    @Test
    fun testGroupingByMonthCalculatesTotalsCorrectly() {
        val fNov1 = sdf.parse("05/11/2026")!!.time
        val fNov2 = sdf.parse("20/11/2026")!!.time
        val fOct = sdf.parse("15/10/2026")!!.time

        val gastos = listOf(
            Gasto(concepto = "Supermercado", monto = 45.50, categoria = "Alimentación", fecha = fNov1, tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Gasolina", monto = 60.00, categoria = "Transporte", fecha = fNov2, tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Traspaso cuenta Ahorro", monto = 100.00, categoria = "Ahorro", fecha = fNov2, tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Bizum cena amigo", monto = 25.50, categoria = "Bizum", fecha = fNov2, tipo = TipoTransaccion.INGRESO),
            Gasto(concepto = "Nómina Noviembre", monto = 1800.00, categoria = "Nómina", fecha = fNov1, tipo = TipoTransaccion.INGRESO),
            Gasto(concepto = "Cena", monto = 30.00, categoria = "Ocio", fecha = fOct, tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Nómina Octubre", monto = 1800.00, categoria = "Nómina", fecha = fOct, tipo = TipoTransaccion.INGRESO)
        )

        val resumenes = gastos.groupBy { it.mesKey }
            .map { (key, list) ->
                val primerGasto = list.first()
                val totalGastos = list.filter { !it.esIngreso }.sumOf { it.monto }
                val totalAhorro = list.filter { !it.esIngreso && it.esAhorro }.sumOf { it.monto }
                val totalIngresos = list.filter { it.esIngreso }.sumOf { it.monto }
                val totalNominas = list.filter { it.esNomina && it.esIngreso }.sumOf { it.monto }
                val ingresosNoNomina = list.filter { it.esIngreso && !it.esNomina }.sumOf { it.monto }
                val gastoNeto = (totalGastos - totalAhorro) - ingresosNoNomina
                ResumenMes(
                    mesKey = key,
                    mesDisplay = primerGasto.mesDisplay,
                    totalGastos = totalGastos,
                    totalIngresos = totalIngresos,
                    totalNominas = totalNominas,
                    cantidadMovimientos = list.size,
                    totalAhorro = totalAhorro,
                    gastoNeto = gastoNeto
                )
            }
            .sortedByDescending { it.mesKey }

        assertEquals(2, resumenes.size)

        val nov = resumenes.first { it.mesKey == "2026-11" }
        assertEquals(205.50, nov.totalGastos, 0.001)
        assertEquals(100.00, nov.totalAhorro, 0.001)
        assertEquals(1825.50, nov.totalIngresos, 0.001)
        assertEquals(1800.00, nov.totalNominas, 0.001)
        assertEquals(80.00, nov.gastoNeto, 0.001) // 205.50 - 100.00 (Ahorro) - 25.50 (Bizum no nómina)
        assertEquals(5, nov.cantidadMovimientos)

        val oct = resumenes.first { it.mesKey == "2026-10" }
        assertEquals(30.00, oct.totalGastos, 0.001)
        assertEquals(0.00, oct.totalAhorro, 0.001)
        assertEquals(1800.00, oct.totalIngresos, 0.001)
        assertEquals(1800.00, oct.totalNominas, 0.001)
        assertEquals(30.00, oct.gastoNeto, 0.001) // Sin deducciones
        assertEquals(2, oct.cantidadMovimientos)
    }
}
