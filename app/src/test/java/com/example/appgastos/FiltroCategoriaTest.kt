package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.screens.filtrarPorCategoria
import com.example.appgastos.ui.screens.filtrarPorTexto
import com.example.appgastos.ui.screens.obtenerCategoriasParaFiltro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FiltroCategoriaTest {

    private val gastoAlimentacion = Gasto(
        id = 1,
        concepto = "Mercadona",
        monto = 45.0,
        categoria = "Alimentación",
        fecha = 1000L,
        tipo = TipoTransaccion.GASTO
    )
    private val gastoGasolina = Gasto(
        id = 2,
        concepto = "Repsol",
        monto = 60.0,
        categoria = "Gasolina",
        fecha = 2000L,
        tipo = TipoTransaccion.GASTO
    )
    private val gastoCustom = Gasto(
        id = 3,
        concepto = "Veterinario",
        monto = 35.0,
        categoria = "Mascotas",
        fecha = 2500L,
        tipo = TipoTransaccion.GASTO
    )
    private val ingresoNomina = Gasto(
        id = 4,
        concepto = "Nómina mensual",
        monto = 2000.0,
        categoria = "Nómina",
        fecha = 3000L,
        tipo = TipoTransaccion.INGRESO
    )
    private val ingresoBizum = Gasto(
        id = 5,
        concepto = "Bizum cena",
        monto = 15.0,
        categoria = "Bizum",
        fecha = 3500L,
        tipo = TipoTransaccion.INGRESO
    )

    private val todosLosMovimientos = listOf(
        gastoAlimentacion,
        gastoGasolina,
        gastoCustom,
        ingresoNomina,
        ingresoBizum
    )

    @Test
    fun testFiltrarPorCategoriaNullOVacioDevuelveTodos() {
        assertEquals(todosLosMovimientos, filtrarPorCategoria(todosLosMovimientos, null))
        assertEquals(todosLosMovimientos, filtrarPorCategoria(todosLosMovimientos, ""))
        assertEquals(todosLosMovimientos, filtrarPorCategoria(todosLosMovimientos, "   "))
    }

    @Test
    fun testFiltrarPorCategoriaIgnoraMayusculas() {
        val filtrados = filtrarPorCategoria(todosLosMovimientos, "gasolina")
        assertEquals(listOf(gastoGasolina), filtrados)
    }

    @Test
    fun testFiltrarPorCategoriaSinCoincidenciasDevuelveVacio() {
        val filtrados = filtrarPorCategoria(todosLosMovimientos, "Ocio")
        assertTrue(filtrados.isEmpty())
    }

    @Test
    fun testObtenerCategoriasParaFiltroTipoGastosSoloIncluyeCategoriasDeGasto() {
        val catsGasto = listOf("Alimentación", "Gasolina", "Otros")

        val resultado = obtenerCategoriasParaFiltro("GASTOS", catsGasto, todosLosMovimientos)

        assertTrue(resultado.contains("Alimentación"))
        assertTrue(resultado.contains("Gasolina"))
        assertTrue(resultado.contains("Otros"))
        assertTrue("Debe incluir categorías existentes en los movimientos de gasto", resultado.contains("Mascotas"))
        assertFalse(resultado.contains("Nómina"))
        assertFalse(resultado.contains("Bizum"))
        assertEquals(1, resultado.count { it.equals("Gasolina", ignoreCase = true) })
    }

    @Test
    fun testObtenerCategoriasParaFiltroVacioCuandoNoEsGastos() {
        val catsGasto = listOf("Alimentación", "Gasolina", "Otros")

        assertTrue(obtenerCategoriasParaFiltro("TODOS", catsGasto, todosLosMovimientos).isEmpty())
        assertTrue(obtenerCategoriasParaFiltro("INGRESOS", catsGasto, todosLosMovimientos).isEmpty())
        assertTrue(obtenerCategoriasParaFiltro("NOMINAS", catsGasto, todosLosMovimientos).isEmpty())
        assertTrue(obtenerCategoriasParaFiltro("AHORRO", catsGasto, todosLosMovimientos).isEmpty())
    }

    @Test
    fun testFiltrarPorTextoVacioDevuelveTodos() {
        assertEquals(todosLosMovimientos, filtrarPorTexto(todosLosMovimientos, ""))
        assertEquals(todosLosMovimientos, filtrarPorTexto(todosLosMovimientos, "   "))
    }

    @Test
    fun testFiltrarPorTextoEnConceptoCategoriaYDescripcionSinAcentos() {
        val conDescripcion = Gasto(
            id = 6,
            concepto = "Compra tienda",
            monto = 25.0,
            categoria = "Hogar",
            fecha = 4000L,
            tipo = TipoTransaccion.GASTO,
            descripcion = "Lámpara de salón"
        )
        val lista = todosLosMovimientos + conDescripcion

        // Por concepto (sin distinción de mayúsculas ni acentos)
        assertEquals(listOf(gastoAlimentacion), filtrarPorTexto(lista, "mercadona"))
        assertEquals(listOf(ingresoNomina), filtrarPorTexto(lista, "nomina"))

        // Por categoría (sin acentos)
        assertEquals(listOf(gastoAlimentacion), filtrarPorTexto(lista, "alimentacion"))

        // Por descripción (sin acentos)
        assertEquals(listOf(conDescripcion), filtrarPorTexto(lista, "lampara"))
        assertEquals(listOf(conDescripcion), filtrarPorTexto(lista, "SALON"))

        // Sin coincidencias
        assertTrue(filtrarPorTexto(lista, "vuelo inexistente").isEmpty())
    }
}
