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
    fun testBuscarBizumsEnRango10DiasAntes30DiasDespues() {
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
            concepto = "Bizum antiguo -11 días",
            monto = 20.0,
            categoria = "Bizum",
            fecha = crearFecha(-11),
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

        val encontrados = Gasto.buscarBizumsEnRango(gastoRef, lista)

        assertEquals(3, encontrados.size)
        val ids = encontrados.map { it.id }
        assertTrue(ids.contains(2))
        assertTrue(ids.contains(3))
        assertTrue(ids.contains(4))
        // No deben estar los que están fuera del rango (-10 a +30) ni los que no son ingresos bizum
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

        val encontrados = Gasto.buscarBizumsEnRango(gastoRef, listOf(gastoRef, ingresoConDescBizum))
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

    @Test
    fun testSeleccionMultipleBizumsYSumaTotal() {
        val gastoRef = Gasto(
            id = 1,
            concepto = "Cena de grupo",
            monto = 60.0,
            categoria = "Restaurante",
            fecha = crearFecha(0),
            tipo = TipoTransaccion.GASTO
        )

        val bizum1 = Gasto(id = 2, concepto = "Bizum Marta", monto = 15.0, categoria = "Bizum", fecha = crearFecha(1), tipo = TipoTransaccion.INGRESO)
        val bizum2 = Gasto(id = 3, concepto = "Bizum Carlos", monto = 20.0, categoria = "Bizum", fecha = crearFecha(2), tipo = TipoTransaccion.INGRESO)
        val bizum3 = Gasto(id = 4, concepto = "Bizum Laura", monto = 15.0, categoria = "Bizum", fecha = crearFecha(3), tipo = TipoTransaccion.INGRESO)

        val encontrados = Gasto.buscarBizumsEnRango(gastoRef, listOf(gastoRef, bizum1, bizum2, bizum3))
        assertEquals(3, encontrados.size)

        // Simular selección múltiple (por ejemplo, seleccionar bizum1 y bizum2)
        val seleccionados = setOf(2L, 3L)
        val listaSeleccionados = encontrados.filter { it.id in seleccionados }
        assertEquals(2, listaSeleccionados.size)
        val totalSuma = listaSeleccionados.sumOf { it.monto }
        assertEquals(35.0, totalSuma, 0.001)
    }

    @Test
    fun testGastoBizumsEnlazadosModelo() {
        val gastoSinBizums = Gasto(concepto = "Gasolina", monto = 50.0, categoria = "Transporte")
        assertTrue(gastoSinBizums.bizumsEnlazados.isEmpty())

        val gastoConBizums = Gasto(
            concepto = "Cena compartida",
            monto = 80.0,
            categoria = "Restaurante",
            bizumsEnlazados = listOf(10L, 11L, 12L)
        )
        assertEquals(3, gastoConBizums.bizumsEnlazados.size)
        assertEquals(listOf(10L, 11L, 12L), gastoConBizums.bizumsEnlazados)
    }

    @Test
    fun testSoloGastosDebenEnlazarBizums() {
        val gasto = Gasto(concepto = "Cena", monto = 40.0, categoria = "Restaurante", tipo = TipoTransaccion.GASTO)
        val ingreso = Gasto(concepto = "Nómina", monto = 2000.0, categoria = "Nómina", tipo = TipoTransaccion.INGRESO)

        assertTrue(!gasto.esIngreso)
        assertTrue(ingreso.esIngreso)
    }

    @Test
    fun testCalculoGastoNetoConBizumsEnlazados() {
        val bizum1 = Gasto(id = 2, concepto = "Bizum Marta", monto = 15.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)
        val bizum2 = Gasto(id = 3, concepto = "Bizum Carlos", monto = 10.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)

        // Caso 1: Gasto con bizums enlazados (50€ - 25€ = 25€)
        val gasto = Gasto(
            id = 1,
            concepto = "Cena grupo",
            monto = 50.0,
            categoria = "Restaurante",
            tipo = TipoTransaccion.GASTO,
            bizumsEnlazados = listOf(2L, 3L)
        )
        val todos = listOf(gasto, bizum1, bizum2)
        val neto = Gasto.calcularGastoNetoConBizums(gasto, todos)
        assertEquals(25.0, neto, 0.001)

        // Caso 2: Gasto sin bizums enlazados
        val gastoSinBizums = Gasto(id = 4, concepto = "Cine", monto = 12.0, categoria = "Ocio", tipo = TipoTransaccion.GASTO)
        assertEquals(12.0, Gasto.calcularGastoNetoConBizums(gastoSinBizums, todos), 0.001)

        // Caso 3: Gasto cubierto al 100% (25€ - 25€ = 0€)
        val gastoCubierto = Gasto(
            id = 5,
            concepto = "Regalo común",
            monto = 25.0,
            categoria = "Regalo",
            tipo = TipoTransaccion.GASTO,
            bizumsEnlazados = listOf(2L, 3L)
        )
        assertEquals(0.0, Gasto.calcularGastoNetoConBizums(gastoCubierto, todos), 0.001)
    }

    @Test
    fun testBuscarGastosEnlazadosDesdeIngreso() {
        val bizum1 = Gasto(id = 10, concepto = "Bizum de Pedro", monto = 20.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)
        val bizum2 = Gasto(id = 11, concepto = "Bizum de Ana", monto = 15.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)
        val bizumSinEnlazar = Gasto(id = 12, concepto = "Bizum suelto", monto = 10.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)

        val gasto1 = Gasto(
            id = 1,
            concepto = "Cena fin de semana",
            monto = 50.0,
            categoria = "Restaurante",
            tipo = TipoTransaccion.GASTO,
            bizumsEnlazados = listOf(10L, 11L)
        )

        val gasto2 = Gasto(
            id = 2,
            concepto = "Taxi compartido",
            monto = 30.0,
            categoria = "Transporte",
            tipo = TipoTransaccion.GASTO,
            bizumsEnlazados = listOf(10L)
        )

        val todos = listOf(gasto1, gasto2, bizum1, bizum2, bizumSinEnlazar)

        // bizum1 está enlazado tanto a gasto1 como a gasto2
        val gastosDeBizum1 = Gasto.buscarGastosEnlazados(bizum1, todos)
        assertEquals(2, gastosDeBizum1.size)
        assertTrue(gastosDeBizum1.any { it.id == 1L })
        assertTrue(gastosDeBizum1.any { it.id == 2L })

        // bizum2 está enlazado solo a gasto1
        val gastosDeBizum2 = Gasto.buscarGastosEnlazados(bizum2, todos)
        assertEquals(1, gastosDeBizum2.size)
        assertEquals(1L, gastosDeBizum2[0].id)
        assertEquals("Cena fin de semana", gastosDeBizum2[0].concepto)

        // bizumSinEnlazar no tiene gastos enlazados
        val gastosDeBizumSuelto = Gasto.buscarGastosEnlazados(bizumSinEnlazar, todos)
        assertTrue(gastosDeBizumSuelto.isEmpty())

        // Si se pasa un gasto en vez de un ingreso, debe devolver lista vacía
        val gastosDeUnGasto = Gasto.buscarGastosEnlazados(gasto1, todos)
        assertTrue(gastosDeUnGasto.isEmpty())
    }

    @Test
    fun testBuscarBizumsEnRangoExcluyeBizumsEnlazadosAOtrosGastos() {
        val gasto1 = Gasto(
            id = 1L,
            concepto = "Cena grupo",
            monto = 60.0,
            categoria = "Restaurante",
            fecha = crearFecha(0),
            tipo = TipoTransaccion.GASTO,
            bizumsEnlazados = listOf(10L)
        )

        val gasto2 = Gasto(
            id = 2L,
            concepto = "Comida trabajo",
            monto = 40.0,
            categoria = "Restaurante",
            fecha = crearFecha(1),
            tipo = TipoTransaccion.GASTO,
            bizumsEnlazados = listOf(20L)
        )

        val bizumDeGasto1 = Gasto(
            id = 10L,
            concepto = "Bizum Pedro cena",
            monto = 20.0,
            categoria = "Bizum",
            fecha = crearFecha(0),
            tipo = TipoTransaccion.INGRESO
        )

        val bizumDeGasto2 = Gasto(
            id = 20L,
            concepto = "Bizum Juan comida",
            monto = 20.0,
            categoria = "Bizum",
            fecha = crearFecha(1),
            tipo = TipoTransaccion.INGRESO
        )

        val bizumSinEnlazar = Gasto(
            id = 30L,
            concepto = "Bizum Maria suelto",
            monto = 15.0,
            categoria = "Bizum",
            fecha = crearFecha(2),
            tipo = TipoTransaccion.INGRESO
        )

        val todos = listOf(gasto1, gasto2, bizumDeGasto1, bizumDeGasto2, bizumSinEnlazar)

        // Al buscar Bizums disponibles para gasto1:
        // - bizumDeGasto1 (id 10) debe aparecer porque pertenece a este gasto (para poder mantenerlo o desenlazarlo)
        // - bizumSinEnlazar (id 30) debe aparecer porque no tiene ningún enlace
        // - bizumDeGasto2 (id 20) NO debe aparecer porque ya está enlazado a otro gasto (gasto2)
        val paraGasto1 = Gasto.buscarBizumsEnRango(gasto1, todos)
        assertEquals(2, paraGasto1.size)
        assertTrue(paraGasto1.any { it.id == 10L })
        assertTrue(paraGasto1.any { it.id == 30L })
        assertTrue(paraGasto1.none { it.id == 20L })

        // Al buscar Bizums para un gasto nuevo sin enlaces (gasto3):
        val gastoNuevo = Gasto(
            id = 3L,
            concepto = "Cine",
            monto = 50.0,
            categoria = "Ocio",
            fecha = crearFecha(0),
            tipo = TipoTransaccion.GASTO
        )
        val paraGastoNuevo = Gasto.buscarBizumsEnRango(gastoNuevo, todos)
        // Solo debe aparecer bizumSinEnlazar (id 30), ya que los otros dos están enlazados a gasto1 y gasto2
        assertEquals(1, paraGastoNuevo.size)
        assertEquals(30L, paraGastoNuevo[0].id)

        // Si se deshabilita el filtro soloSinEnlaceAOtro, deben aparecer los 3 bizums (todos tienen monto <= 50.0)
        val todosSinFiltro = Gasto.buscarBizumsEnRango(gastoNuevo, todos, soloSinEnlaceAOtro = false)
        assertEquals(3, todosSinFiltro.size)
    }

    @Test
    fun testBuscarBizumsEnRangoOrdenaPorMenorDiferenciaDeFecha() {
        val gastoRef = Gasto(
            id = 1L,
            concepto = "Cena grupo",
            monto = 100.0,
            categoria = "Restaurante",
            fecha = crearFecha(0),
            tipo = TipoTransaccion.GASTO
        )

        val bizumMas10Dias = Gasto(id = 10L, concepto = "Bizum +10 días", monto = 20.0, categoria = "Bizum", fecha = crearFecha(10), tipo = TipoTransaccion.INGRESO)
        val bizumMismoDia = Gasto(id = 20L, concepto = "Bizum Mismo día", monto = 20.0, categoria = "Bizum", fecha = crearFecha(0), tipo = TipoTransaccion.INGRESO)
        val bizumMenos2Dias = Gasto(id = 30L, concepto = "Bizum -2 días", monto = 20.0, categoria = "Bizum", fecha = crearFecha(-2), tipo = TipoTransaccion.INGRESO)
        val bizumMas1Dia = Gasto(id = 40L, concepto = "Bizum +1 día", monto = 20.0, categoria = "Bizum", fecha = crearFecha(1), tipo = TipoTransaccion.INGRESO)
        val bizumMas20Dias = Gasto(id = 50L, concepto = "Bizum +20 días", monto = 20.0, categoria = "Bizum", fecha = crearFecha(20), tipo = TipoTransaccion.INGRESO)

        // Lista en orden desordenado
        val lista = listOf(bizumMas10Dias, bizumMas20Dias, bizumMismoDia, bizumMenos2Dias, bizumMas1Dia)

        val encontrados = Gasto.buscarBizumsEnRango(gastoRef, lista)

        assertEquals(5, encontrados.size)
        // El orden debe ser por menor diferencia de fecha:
        // 1º bizumMismoDia (diff = 0)
        // 2º bizumMas1Dia (diff = 1)
        // 3º bizumMenos2Dias (diff = 2)
        // 4º bizumMas10Dias (diff = 10)
        // 5º bizumMas20Dias (diff = 20)
        assertEquals(20L, encontrados[0].id)
        assertEquals(40L, encontrados[1].id)
        assertEquals(30L, encontrados[2].id)
        assertEquals(10L, encontrados[3].id)
        assertEquals(50L, encontrados[4].id)
    }

    @Test
    fun testBuscarBizumsEnRangoSoloMontoMenorOIgual() {
        val gastoRef = Gasto(
            id = 1L,
            concepto = "Cena compartida",
            monto = 50.0,
            categoria = "Restaurante",
            fecha = crearFecha(0),
            tipo = TipoTransaccion.GASTO
        )

        val bizumMenor = Gasto(id = 10L, concepto = "Bizum menor", monto = 20.0, categoria = "Bizum", fecha = crearFecha(1), tipo = TipoTransaccion.INGRESO)
        val bizumIgual = Gasto(id = 20L, concepto = "Bizum exacto", monto = 50.0, categoria = "Bizum", fecha = crearFecha(2), tipo = TipoTransaccion.INGRESO)
        val bizumDentroTolerancia5Pct = Gasto(id = 30L, concepto = "Bizum +5% exacto", monto = 52.5, categoria = "Bizum", fecha = crearFecha(3), tipo = TipoTransaccion.INGRESO)
        val bizumSuperaTolerancia = Gasto(id = 35L, concepto = "Bizum supera 5%", monto = 52.6, categoria = "Bizum", fecha = crearFecha(3), tipo = TipoTransaccion.INGRESO)
        val bizumMayorDoble = Gasto(id = 40L, concepto = "Bizum mucho mayor", monto = 100.0, categoria = "Bizum", fecha = crearFecha(4), tipo = TipoTransaccion.INGRESO)
        val bizumMenor2 = Gasto(id = 50L, concepto = "Bizum menor 2", monto = 10.0, categoria = "Bizum", fecha = crearFecha(5), tipo = TipoTransaccion.INGRESO)

        val lista = listOf(bizumMenor, bizumIgual, bizumDentroTolerancia5Pct, bizumSuperaTolerancia, bizumMayorDoble, bizumMenor2)

        val encontrados = Gasto.buscarBizumsEnRango(gastoRef, lista)

        // Deben aparecer los que tienen monto <= 50.0 * 1.05 = 52.5 (bizumMenor, bizumIgual, bizumDentroTolerancia5Pct, bizumMenor2)
        assertEquals(4, encontrados.size)
        val ids = encontrados.map { it.id }
        assertTrue(ids.contains(10L))
        assertTrue(ids.contains(20L))
        assertTrue(ids.contains(30L))
        assertTrue(ids.contains(50L))
        assertTrue(!ids.contains(35L))
        assertTrue(!ids.contains(40L))

        // Si se deshabilita el filtro de monto, deben aparecer todos los 6 bizums
        val todosSinFiltro = Gasto.buscarBizumsEnRango(gastoRef, lista, soloMontoMenorOIgual = false)
        assertEquals(6, todosSinFiltro.size)
    }
}
