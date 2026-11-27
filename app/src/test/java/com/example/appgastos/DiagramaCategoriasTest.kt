package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.screens.agruparGastosPorCategoria
import com.example.appgastos.ui.screens.calcularEvolucionGastosMensual
import com.example.appgastos.ui.screens.calcularSumaGastos
import com.example.appgastos.ui.screens.calcularTopeEjeYVisible
import java.util.Calendar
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

    @Test
    fun testCalcularSumaGastosVacio() {
        val resumen = calcularSumaGastos(emptyList(), emptyList())
        assertEquals(0.0, resumen.totalGastos, 0.001)
        assertEquals(0.0, resumen.totalDescuentoBizums, 0.001)
        assertEquals(0.0, resumen.totalNeto, 0.001)
        assertEquals(0, resumen.cantidad)
    }

    @Test
    fun testCalcularSumaGastosSinBizums() {
        val g1 = Gasto(id = 1L, concepto = "Compra", monto = 75.5, categoria = "Alimentación", fecha = 1000L, tipo = TipoTransaccion.GASTO)
        val g2 = Gasto(id = 2L, concepto = "Gasolina", monto = 40.0, categoria = "Gasolina", fecha = 2000L, tipo = TipoTransaccion.GASTO)

        val gastos = listOf(g1, g2)
        val resumen = calcularSumaGastos(gastos, gastos)

        assertEquals(115.5, resumen.totalGastos, 0.001)
        assertEquals(0.0, resumen.totalDescuentoBizums, 0.001)
        assertEquals(115.5, resumen.totalNeto, 0.001)
        assertEquals(2, resumen.cantidad)
    }

    @Test
    fun testCalcularSumaGastosConBizums() {
        val bizum = Gasto(id = 10L, concepto = "Bizum cena", monto = 30.0, categoria = "Bizum", fecha = 1500L, tipo = TipoTransaccion.INGRESO)
        val g1 = Gasto(id = 1L, concepto = "Cena", monto = 80.0, categoria = "Restaurante", fecha = 1000L, tipo = TipoTransaccion.GASTO, bizumsEnlazados = listOf(10L))
        val g2 = Gasto(id = 2L, concepto = "Cine", monto = 20.0, categoria = "Ocio", fecha = 2000L, tipo = TipoTransaccion.GASTO)

        val todos = listOf(g1, g2, bizum)
        val gastos = listOf(g1, g2)
        val resumen = calcularSumaGastos(gastos, todos)

        assertEquals(100.0, resumen.totalGastos, 0.001)
        assertEquals(30.0, resumen.totalDescuentoBizums, 0.001)
        assertEquals(70.0, resumen.totalNeto, 0.001)
        assertEquals(2, resumen.cantidad)
    }

    @Test
    fun testEsBizumDetectaCorrectamente() {
        val bizumCat = Gasto(id = 1L, concepto = "De Juan", monto = 15.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)
        val bizumCon = Gasto(id = 2L, concepto = "Bizum cena", monto = 25.0, categoria = "Otros", tipo = TipoTransaccion.INGRESO)
        val gastoBizum = Gasto(id = 3L, concepto = "Bizum cena", monto = 25.0, categoria = "Bizum", tipo = TipoTransaccion.GASTO)
        val nomina = Gasto(id = 4L, concepto = "Nómina", monto = 1500.0, categoria = "Nómina", tipo = TipoTransaccion.INGRESO)

        assertTrue(bizumCat.esBizum)
        assertTrue(bizumCon.esBizum)
        org.junit.Assert.assertFalse(gastoBizum.esBizum)
        org.junit.Assert.assertFalse(nomina.esBizum)
    }

    @Test
    fun testCalcularSumaBizumsNoEnlazados() {
        val bizum1 = Gasto(id = 10L, concepto = "Bizum cena", monto = 30.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)
        val bizum2 = Gasto(id = 11L, concepto = "Bizum cine", monto = 15.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)
        val bizum3 = Gasto(id = 12L, concepto = "Bizum taxi", monto = 10.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)

        // Gasto que enlaza solo a bizum1 (30€)
        val gasto = Gasto(id = 1L, concepto = "Cena", monto = 80.0, categoria = "Restaurante", tipo = TipoTransaccion.GASTO, bizumsEnlazados = listOf(10L))

        val todos = listOf(gasto, bizum1, bizum2, bizum3)
        val periodo = listOf(gasto, bizum1, bizum2, bizum3)

        val noEnlazados = Gasto.buscarBizumsNoEnlazados(periodo, todos)
        assertEquals(2, noEnlazados.size)
        // bizum2 (15€) y bizum3 (10€) no están enlazados -> Total = 25€
        val sumaNoEnlazados = Gasto.calcularSumaBizumsNoEnlazados(periodo, todos)
        assertEquals(25.0, sumaNoEnlazados, 0.001)
    }

    @Test
    fun testCalcularSumaBizumsNoEnlazadosCuandoTodosEstanEnlazados() {
        val bizum1 = Gasto(id = 10L, concepto = "Bizum cena", monto = 30.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)
        val gasto = Gasto(id = 1L, concepto = "Cena", monto = 80.0, categoria = "Restaurante", tipo = TipoTransaccion.GASTO, bizumsEnlazados = listOf(10L))

        val todos = listOf(gasto, bizum1)
        val sumaNoEnlazados = Gasto.calcularSumaBizumsNoEnlazados(todos, todos)
        assertEquals(0.0, sumaNoEnlazados, 0.001)
    }

    private fun fechaMes(year: Int, month: Int, day: Int = 15): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, day, 12, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    @Test
    fun testCalcularEvolucionGastosMensualVacio() {
        val resultado = calcularEvolucionGastosMensual(emptyList())
        assertTrue(resultado.isEmpty())
    }

    @Test
    fun testCalcularEvolucionGastosMensualUsaCalculoDeGastoNetoYRellenaMesesIntermedios() {
        // Enero: 120€ gasto + 300€ ahorro (no suma al gasto neto) + 20€ devolución no nómina -> Gasto neto = 100€
        val gEne = Gasto(id = 1L, concepto = "Supermercado", monto = 120.0, categoria = "Alimentación", fecha = fechaMes(2026, 1), tipo = TipoTransaccion.GASTO)
        val ahorroEne = Gasto(id = 2L, concepto = "Hucha", monto = 300.0, categoria = "Ahorro", fecha = fechaMes(2026, 1), tipo = TipoTransaccion.GASTO)
        val devEne = Gasto(id = 6L, concepto = "Devolución tienda", monto = 20.0, categoria = "Devolución", fecha = fechaMes(2026, 1, 18), tipo = TipoTransaccion.INGRESO)
        // Febrero: solo nómina (no se resta ni genera gasto neto) -> Gasto neto = 0€
        val nominaFeb = Gasto(id = 3L, concepto = "Nómina", monto = 2000.0, categoria = "Nómina", fecha = fechaMes(2026, 2), tipo = TipoTransaccion.INGRESO)
        // Marzo: 80€ cena + 30€ bizum (aunque no esté enlazado, en Gasto Neto se descuenta todo ingreso no nómina) + 1800€ nómina -> Gasto neto = 50€
        val bizumMar = Gasto(id = 4L, concepto = "Bizum cena", monto = 30.0, categoria = "Bizum", fecha = fechaMes(2026, 3, 16), tipo = TipoTransaccion.INGRESO)
        val gMar = Gasto(id = 5L, concepto = "Cena", monto = 80.0, categoria = "Restaurante", fecha = fechaMes(2026, 3, 15), tipo = TipoTransaccion.GASTO)
        val nominaMar = Gasto(id = 7L, concepto = "Nómina", monto = 1800.0, categoria = "Nómina", fecha = fechaMes(2026, 3, 1), tipo = TipoTransaccion.INGRESO)

        val resultado = calcularEvolucionGastosMensual(listOf(gEne, ahorroEne, devEne, nominaFeb, bizumMar, gMar, nominaMar))

        assertEquals(3, resultado.size)
        assertEquals("2026-01", resultado[0].mesKey)
        assertEquals(100.0, resultado[0].ahorroMes, 0.001)
        assertEquals(1, resultado[0].cantidadMovimientos)

        assertEquals("2026-02", resultado[1].mesKey)
        assertEquals(0.0, resultado[1].ahorroMes, 0.001)
        assertEquals(0, resultado[1].cantidadMovimientos)

        assertEquals("2026-03", resultado[2].mesKey)
        assertEquals(50.0, resultado[2].ahorroMes, 0.001)
        assertEquals(1, resultado[2].cantidadMovimientos)
        assertEquals(150.0, resultado[2].ahorroAcumulado, 0.001)
    }

    @Test
    fun testCalcularTopeEjeYVisibleSeAdaptaAlRangoDesplazado() {
        // 6 meses de 100px cada uno (total 600px), viewport de 200px (2 meses visibles)
        val valores = listOf(100.0, 200.0, 1500.0, 300.0, 450.0, 250.0)

        // Al principio (meses 0 y 1 visibles -> 100, 200)
        assertEquals(200.0, calcularTopeEjeYVisible(valores, scrollPx = 0f, viewportWidthPx = 200f, totalWidthPx = 600f), 0.001)

        // En medio (meses 2 y 3 visibles -> 1500, 300)
        assertEquals(1500.0, calcularTopeEjeYVisible(valores, scrollPx = 200f, viewportWidthPx = 200f, totalWidthPx = 600f), 0.001)

        // Al final (meses 4 y 5 visibles -> 450, 250)
        assertEquals(450.0, calcularTopeEjeYVisible(valores, scrollPx = 400f, viewportWidthPx = 200f, totalWidthPx = 600f), 0.001)

        // Zoom completamente alejado (todos visibles -> 1500)
        assertEquals(1500.0, calcularTopeEjeYVisible(valores, scrollPx = 0f, viewportWidthPx = 600f, totalWidthPx = 600f), 0.001)
    }

    @Test
    fun testCalcularTopeEjeYVisibleConVentanaEnCeroUsaFallbackGlobal() {
        val valores = listOf(0.0, 0.0, 600.0, 400.0)
        // Solo visibles los dos primeros meses en 0€ -> usa el máximo global (600€) en vez de colapsar a 1€
        assertEquals(600.0, calcularTopeEjeYVisible(valores, scrollPx = 0f, viewportWidthPx = 200f, totalWidthPx = 400f), 0.001)
    }

    @Test
    fun testCalcularEvolucionGastosMensualConFiltroDeCategoriaYBusqueda() {
        val bizumCena = Gasto(id = 10L, concepto = "Bizum cena", monto = 25.0, categoria = "Bizum", fecha = fechaMes(2026, 3, 16), tipo = TipoTransaccion.INGRESO)
        val otroBizumNoEnlazado = Gasto(id = 11L, concepto = "Bizum viaje", monto = 40.0, categoria = "Bizum", fecha = fechaMes(2026, 1, 16), tipo = TipoTransaccion.INGRESO)
        val movimientos = listOf(
            // Enero: Mercadona 60€ (Alimentación) + Repsol 50€ (Gasolina) + otro bizum no enlazado (no debe restarse al filtrar)
            Gasto(id = 1L, concepto = "Mercadona", monto = 60.0, categoria = "Alimentación", fecha = fechaMes(2026, 1, 10), tipo = TipoTransaccion.GASTO),
            Gasto(id = 2L, concepto = "Repsol", monto = 50.0, categoria = "Gasolina", fecha = fechaMes(2026, 1, 12), tipo = TipoTransaccion.GASTO),
            otroBizumNoEnlazado,
            // Febrero: Carrefour 45€ (Alimentación)
            Gasto(id = 3L, concepto = "Carrefour", monto = 45.0, categoria = "Alimentación", fecha = fechaMes(2026, 2, 10), tipo = TipoTransaccion.GASTO),
            // Marzo: Mercadona 80€ + Cena 70€ con bizum enlazado de 25€ (= 45€ neto)
            Gasto(id = 4L, concepto = "Mercadona", monto = 80.0, categoria = "Alimentación", fecha = fechaMes(2026, 3, 5), tipo = TipoTransaccion.GASTO),
            Gasto(id = 5L, concepto = "Cena amigos", monto = 70.0, categoria = "Restaurante", fecha = fechaMes(2026, 3, 15), tipo = TipoTransaccion.GASTO, bizumsEnlazados = listOf(10L)),
            bizumCena
        )

        // 1. Solo filtro de categoría "Alimentación"
        val porCat = calcularEvolucionGastosMensual(movimientos, categoriaFiltro = "Alimentación")
        assertEquals(3, porCat.size)
        assertEquals(60.0, porCat[0].ahorroMes, 0.001)
        assertEquals(45.0, porCat[1].ahorroMes, 0.001)
        assertEquals(80.0, porCat[2].ahorroMes, 0.001)

        // 2. Solo búsqueda por texto "mercadona" -> Ene (60€), Feb (0€ relleno intermedio), Mar (80€)
        val porTexto = calcularEvolucionGastosMensual(movimientos, textoBusqueda = "mercadona")
        assertEquals(3, porTexto.size)
        assertEquals("2026-01", porTexto[0].mesKey)
        assertEquals(60.0, porTexto[0].ahorroMes, 0.001)
        assertEquals("2026-02", porTexto[1].mesKey)
        assertEquals(0.0, porTexto[1].ahorroMes, 0.001)
        assertEquals("2026-03", porTexto[2].mesKey)
        assertEquals(80.0, porTexto[2].ahorroMes, 0.001)

        // 3. Filtro de categoría "Restaurante" con bizum enlazado descontado (70 - 25 = 45€)
        val restaurante = calcularEvolucionGastosMensual(movimientos, categoriaFiltro = "Restaurante")
        assertEquals(1, restaurante.size)
        assertEquals("2026-03", restaurante[0].mesKey)
        assertEquals(45.0, restaurante[0].ahorroMes, 0.001)

        // 4. Búsqueda sin coincidencias devuelve lista vacía
        assertTrue(calcularEvolucionGastosMensual(movimientos, textoBusqueda = "inexistente").isEmpty())
    }
}
