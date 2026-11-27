package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.screens.ModoEscalaEjeX
import com.example.appgastos.ui.screens.agruparBloquesAnioEjeX
import com.example.appgastos.ui.screens.calcularEvolucionAhorroAnual
import com.example.appgastos.ui.screens.calcularEvolucionAhorroMensual
import com.example.appgastos.ui.screens.calcularEvolucionNominasMensual
import com.example.appgastos.ui.screens.calcularPorcentajeAhorroSobreNominas
import com.example.appgastos.ui.screens.calcularScrollTrasZoomHorizontal
import com.example.appgastos.ui.screens.calcularSuavizadoMensual
import com.example.appgastos.ui.screens.calcularTopeEjeYRobusto
import com.example.appgastos.ui.screens.calcularZoomHorizontalAhorro
import com.example.appgastos.ui.screens.determinarModoEscalaEjeX
import java.util.Calendar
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

    private fun fechaMes(anio: Int, mes1Based: Int, dia: Int = 15): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, anio)
            set(Calendar.MONTH, mes1Based - 1)
            set(Calendar.DAY_OF_MONTH, dia)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun testEvolucionAhorroMensualOrdenCronologicoYRellenoDeMesesVacios() {
        val movimientos = listOf(
            // Marzo 2026: 250 € en dos movimientos
            Gasto(id = 1, concepto = "Ahorro marzo 1", monto = 150.0, categoria = "Ahorro", fecha = fechaMes(2026, 3, 5), tipo = TipoTransaccion.GASTO),
            Gasto(id = 2, concepto = "Ahorro marzo 2", monto = 100.0, categoria = "Ahorro", fecha = fechaMes(2026, 3, 20), tipo = TipoTransaccion.GASTO),
            // Enero 2026: 200 € (desordenado intencionadamente)
            Gasto(id = 3, concepto = "Hucha enero", monto = 200.0, categoria = "Ahorro", fecha = fechaMes(2026, 1, 10), tipo = TipoTransaccion.GASTO),
            // Gasto normal e ingreso (no deben entrar en el ahorro)
            Gasto(id = 4, concepto = "Mercadona", monto = 80.0, categoria = "Alimentación", fecha = fechaMes(2026, 2, 12), tipo = TipoTransaccion.GASTO),
            Gasto(id = 5, concepto = "Nómina", monto = 2000.0, categoria = "Nómina", fecha = fechaMes(2026, 2, 1), tipo = TipoTransaccion.INGRESO)
        )

        val evolucion = calcularEvolucionAhorroMensual(movimientos)

        // Debe contener Enero, Febrero (con 0 €) y Marzo 2026 en orden cronológico
        assertEquals(3, evolucion.size)

        assertEquals("2026-01", evolucion[0].mesKey)
        assertEquals(200.0, evolucion[0].ahorroMes, 0.001)
        assertEquals(200.0, evolucion[0].ahorroAcumulado, 0.001)
        assertEquals(1, evolucion[0].cantidadMovimientos)

        assertEquals("2026-02", evolucion[1].mesKey)
        assertEquals(0.0, evolucion[1].ahorroMes, 0.001)
        assertEquals(200.0, evolucion[1].ahorroAcumulado, 0.001)
        assertEquals(0, evolucion[1].cantidadMovimientos)

        assertEquals("2026-03", evolucion[2].mesKey)
        assertEquals(250.0, evolucion[2].ahorroMes, 0.001)
        assertEquals(450.0, evolucion[2].ahorroAcumulado, 0.001)
        assertEquals(2, evolucion[2].cantidadMovimientos)
    }

    @Test
    fun testEvolucionAhorroVaciaSinMovimientosDeAhorro() {
        val movimientos = listOf(
            Gasto(id = 1, concepto = "Gasolina", monto = 50.0, categoria = "Gasolina", fecha = fechaMes(2026, 4), tipo = TipoTransaccion.GASTO)
        )
        assertTrue(calcularEvolucionAhorroMensual(movimientos).isEmpty())
    }

    @Test
    fun testZoomHorizontalAhorroRespetaLimites() {
        // Hacer zoom in
        assertEquals(1.5f, calcularZoomHorizontalAhorro(1.0f, 1.5f, minZoom = 0.4f, maxZoom = 4.0f), 0.001f)
        // Hacer zoom out por debajo de 1.0 hasta minZoom
        assertEquals(0.5f, calcularZoomHorizontalAhorro(1.0f, 0.5f, minZoom = 0.4f, maxZoom = 4.0f), 0.001f)
        assertEquals(0.4f, calcularZoomHorizontalAhorro(0.5f, 0.5f, minZoom = 0.4f, maxZoom = 4.0f), 0.001f)
        // Tope superior maxZoom
        assertEquals(4.0f, calcularZoomHorizontalAhorro(3.0f, 2.0f, minZoom = 0.4f, maxZoom = 4.0f), 0.001f)
    }

    @Test
    fun testScrollTrasZoomHorizontalMantieneCentroideAnclado() {
        // Con scroll 100 y centroide en 150 (punto de contenido = 250), al duplicar zoom (1x -> 2x),
        // ese punto pasa a 500 -> scroll esperado = 500 - 150 = 350
        assertEquals(
            350,
            calcularScrollTrasZoomHorizontal(
                scrollActual = 100f,
                centroideX = 150f,
                zoomAnterior = 1.0f,
                zoomNuevo = 2.0f
            )
        )
        // Al deshacer zoom (2x -> 1x) desde 350 con centroide 150 -> vuelve a 100
        assertEquals(
            100,
            calcularScrollTrasZoomHorizontal(
                scrollActual = 350f,
                centroideX = 150f,
                zoomAnterior = 2.0f,
                zoomNuevo = 1.0f
            )
        )
        // Nunca negativo
        assertEquals(
            0,
            calcularScrollTrasZoomHorizontal(
                scrollActual = 0f,
                centroideX = 100f,
                zoomAnterior = 2.0f,
                zoomNuevo = 1.0f
            )
        )
    }

    @Test
    fun testEvolucionNominasMensualOrdenYRellenoDeMesesVacios() {
        val movimientos = listOf(
            // Marzo 2026: nómina + extra (2 movimientos de nómina)
            Gasto(id = 1, concepto = "Nómina Marzo", monto = 2100.0, categoria = "Nómina", fecha = fechaMes(2026, 3, 28), tipo = TipoTransaccion.INGRESO),
            Gasto(id = 2, concepto = "Salario extra", monto = 400.0, categoria = "Nómina", fecha = fechaMes(2026, 3, 15), tipo = TipoTransaccion.INGRESO),
            // Enero 2026: nómina
            Gasto(id = 3, concepto = "Nómina Enero", monto = 2000.0, categoria = "Nómina", fecha = fechaMes(2026, 1, 28), tipo = TipoTransaccion.INGRESO),
            // Otros movimientos que no son nómina (no deben sumarse)
            Gasto(id = 4, concepto = "Bizum amigo", monto = 30.0, categoria = "Bizum", fecha = fechaMes(2026, 2, 10), tipo = TipoTransaccion.INGRESO),
            Gasto(id = 5, concepto = "Ahorro febrero", monto = 300.0, categoria = "Ahorro", fecha = fechaMes(2026, 2, 12), tipo = TipoTransaccion.GASTO)
        )

        val evolucion = calcularEvolucionNominasMensual(movimientos)

        assertEquals(3, evolucion.size)
        assertEquals("2026-01", evolucion[0].mesKey)
        assertEquals(2000.0, evolucion[0].ahorroMes, 0.001)
        assertEquals(2000.0, evolucion[0].ahorroAcumulado, 0.001)
        assertEquals(1, evolucion[0].cantidadMovimientos)

        assertEquals("2026-02", evolucion[1].mesKey)
        assertEquals(0.0, evolucion[1].ahorroMes, 0.001)
        assertEquals(2000.0, evolucion[1].ahorroAcumulado, 0.001)
        assertEquals(0, evolucion[1].cantidadMovimientos)

        assertEquals("2026-03", evolucion[2].mesKey)
        assertEquals(2500.0, evolucion[2].ahorroMes, 0.001)
        assertEquals(4500.0, evolucion[2].ahorroAcumulado, 0.001)
        assertEquals(2, evolucion[2].cantidadMovimientos)
    }

    @Test
    fun testEvolucionNominasVaciaSinNominas() {
        val movimientos = listOf(
            Gasto(id = 1, concepto = "Ahorro mensual", monto = 200.0, categoria = "Ahorro", fecha = fechaMes(2026, 4), tipo = TipoTransaccion.GASTO),
            Gasto(id = 2, concepto = "Bizum recibido", monto = 20.0, categoria = "Bizum", fecha = fechaMes(2026, 4), tipo = TipoTransaccion.INGRESO)
        )
        assertTrue(calcularEvolucionNominasMensual(movimientos).isEmpty())
    }

    @Test
    fun testModoEscalaEjeXSegunZoom() {
        // Zoom muy alejado (< 34dp por mes): mostrar solo los años
        assertEquals(ModoEscalaEjeX.SOLO_ANIOS, determinarModoEscalaEjeX(15f))
        assertEquals(ModoEscalaEjeX.SOLO_ANIOS, determinarModoEscalaEjeX(33.9f))
        // Zoom intermedio (34..44dp por mes): meses cortos
        assertEquals(ModoEscalaEjeX.MESES_CORTOS, determinarModoEscalaEjeX(34f))
        assertEquals(ModoEscalaEjeX.MESES_CORTOS, determinarModoEscalaEjeX(43.5f))
        // Zoom normal / acercado (>= 44dp por mes): mes + año
        assertEquals(ModoEscalaEjeX.MESES_CON_ANIO, determinarModoEscalaEjeX(44f))
        assertEquals(ModoEscalaEjeX.MESES_CON_ANIO, determinarModoEscalaEjeX(60f))
    }

    @Test
    fun testAgruparBloquesAnioEjeXMultianio() {
        val movimientos = listOf(
            Gasto(id = 1, concepto = "Ahorro nov 2024", monto = 100.0, categoria = "Ahorro", fecha = fechaMes(2024, 11), tipo = TipoTransaccion.GASTO),
            Gasto(id = 2, concepto = "Ahorro feb 2026", monto = 150.0, categoria = "Ahorro", fecha = fechaMes(2026, 2), tipo = TipoTransaccion.GASTO)
        )
        val puntos = calcularEvolucionAhorroMensual(movimientos)
        // Nov-Dic 2024 (2 meses), Ene-Dic 2025 (12 meses), Ene-Feb 2026 (2 meses)
        val bloques = agruparBloquesAnioEjeX(puntos)

        assertEquals(3, bloques.size)
        assertEquals("2024", bloques[0].anio)
        assertEquals(0, bloques[0].indiceInicio)
        assertEquals(2, bloques[0].cantidadMeses)

        assertEquals("2025", bloques[1].anio)
        assertEquals(2, bloques[1].indiceInicio)
        assertEquals(12, bloques[1].cantidadMeses)

        assertEquals("2026", bloques[2].anio)
        assertEquals(14, bloques[2].indiceInicio)
        assertEquals(2, bloques[2].cantidadMeses)
    }

    @Test
    fun testTopeEjeYRobustoRecortaValoresAtipicosMuyAltos() {
        // Mayoría de meses entre 200 y 310 €, un pico aislado de 4500 €
        val conPico = listOf(200.0, 250.0, 300.0, 280.0, 220.0, 310.0, 4500.0)
        val tope = calcularTopeEjeYRobusto(conPico)
        assertEquals(310.0 * 1.15, tope, 0.01)
        assertTrue("El tope debe quedar muy por debajo del pico atípico", tope < 500.0)

        // Ahorro constante (IQR == 0) + un pico de 3000 €
        val constanteConPico = listOf(300.0, 300.0, 300.0, 300.0, 300.0, 3000.0)
        val topeConstante = calcularTopeEjeYRobusto(constanteConPico)
        assertEquals(300.0 * 1.15, topeConstante, 0.01)

        // Con meses intermedios a 0 € (no deben distorsionar el tope)
        val conCeros = listOf(0.0, 200.0, 0.0, 250.0, 220.0, 240.0, 5000.0)
        val topeConCeros = calcularTopeEjeYRobusto(conCeros)
        assertEquals(250.0 * 1.15, topeConCeros, 0.01)

        // Sin outliers: mantiene exactamente el máximo real
        val sinOutliers = listOf(200.0, 300.0, 400.0, 500.0, 600.0, 700.0)
        assertEquals(700.0, calcularTopeEjeYRobusto(sinOutliers), 0.01)

        // Pocos datos (< 4 meses positivos): mantiene el máximo real
        assertEquals(4000.0, calcularTopeEjeYRobusto(listOf(200.0, 250.0, 4000.0)), 0.01)
    }

    @Test
    fun testSuavizadoMensualMediaMovilCentrada() {
        // Vacío y 1 elemento se devuelven sin cambios
        assertEquals(emptyList<Double>(), calcularSuavizadoMensual(emptyList()))
        assertEquals(listOf(300.0), calcularSuavizadoMensual(listOf(300.0)))

        // 2 elementos: cada uno promediado con su único vecino
        val dos = calcularSuavizadoMensual(listOf(100.0, 200.0))
        assertEquals(2, dos.size)
        assertEquals(150.0, dos[0], 0.001)
        assertEquals(150.0, dos[1], 0.001)

        // 5 elementos: extremos (2 valores), interiores (anterior + actual + siguiente) / 3
        val cinco = calcularSuavizadoMensual(listOf(100.0, 400.0, 100.0, 200.0, 500.0))
        assertEquals(5, cinco.size)
        assertEquals(250.0, cinco[0], 0.001)          // (100 + 400) / 2
        assertEquals(200.0, cinco[1], 0.001)          // (100 + 400 + 100) / 3
        assertEquals(700.0 / 3.0, cinco[2], 0.001)    // (400 + 100 + 200) / 3
        assertEquals(800.0 / 3.0, cinco[3], 0.001)    // (100 + 200 + 500) / 3
        assertEquals(350.0, cinco[4], 0.001)          // (200 + 500) / 2
    }

    @Test
    fun testEvolucionAhorroAnualAgrupaPorAnioYSumaCorrectamente() {
        assertTrue(calcularEvolucionAhorroAnual(emptyList()).isEmpty())

        val movimientos = listOf(
            // 2024: Nov (200) y Dic (300) -> 500 €, 2 meses cubiertos
            Gasto(id = 1, concepto = "Ahorro nov 24", monto = 200.0, categoria = "Ahorro", fecha = fechaMes(2024, 11), tipo = TipoTransaccion.GASTO),
            Gasto(id = 2, concepto = "Ahorro dic 24", monto = 300.0, categoria = "Ahorro", fecha = fechaMes(2024, 12), tipo = TipoTransaccion.GASTO),
            // 2025: 1200 € en 2 movimientos -> 12 meses cubiertos (media 100 €/mes)
            Gasto(id = 3, concepto = "Ahorro mar 25", monto = 700.0, categoria = "Ahorro", fecha = fechaMes(2025, 3), tipo = TipoTransaccion.GASTO),
            Gasto(id = 4, concepto = "Ahorro oct 25", monto = 500.0, categoria = "Ahorro", fecha = fechaMes(2025, 10), tipo = TipoTransaccion.GASTO),
            // 2026: Ene (400) y Feb (0 -> solo Ene si termina en Feb) -> 2 meses cubiertos
            Gasto(id = 5, concepto = "Ahorro ene 26", monto = 400.0, categoria = "Ahorro", fecha = fechaMes(2026, 1), tipo = TipoTransaccion.GASTO),
            Gasto(id = 6, concepto = "Ahorro feb 26", monto = 200.0, categoria = "Ahorro", fecha = fechaMes(2026, 2), tipo = TipoTransaccion.GASTO)
        )

        val mensuales = calcularEvolucionAhorroMensual(movimientos)
        val anuales = calcularEvolucionAhorroAnual(mensuales)

        assertEquals(3, anuales.size)

        assertEquals("2024", anuales[0].anio)
        assertEquals(500.0, anuales[0].ahorroAnual, 0.001)
        assertEquals(2, anuales[0].cantidadMovimientos)
        assertEquals(2, anuales[0].mesesCubiertos)
        assertEquals(250.0, anuales[0].mediaMensualAnio, 0.001)

        assertEquals("2025", anuales[1].anio)
        assertEquals(1200.0, anuales[1].ahorroAnual, 0.001)
        assertEquals(2, anuales[1].cantidadMovimientos)
        assertEquals(12, anuales[1].mesesCubiertos)
        assertEquals(100.0, anuales[1].mediaMensualAnio, 0.001)

        assertEquals("2026", anuales[2].anio)
        assertEquals(600.0, anuales[2].ahorroAnual, 0.001)
        assertEquals(2, anuales[2].cantidadMovimientos)
        assertEquals(2, anuales[2].mesesCubiertos)
        assertEquals(300.0, anuales[2].mediaMensualAnio, 0.001)
    }

    @Test
    fun testPorcentajeAhorroSobreNominas() {
        assertEquals(25.0, calcularPorcentajeAhorroSobreNominas(500.0, 2000.0)!!, 0.001)
        assertEquals(0.0, calcularPorcentajeAhorroSobreNominas(0.0, 1800.0)!!, 0.001)
        assertEquals(125.0, calcularPorcentajeAhorroSobreNominas(2500.0, 2000.0)!!, 0.001)
        org.junit.Assert.assertNull(calcularPorcentajeAhorroSobreNominas(300.0, 0.0))
        org.junit.Assert.assertNull(calcularPorcentajeAhorroSobreNominas(0.0, 0.0))
    }
}
