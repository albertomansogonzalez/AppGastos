package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.screens.CriterioOrden
import org.junit.Assert.assertEquals
import org.junit.Test

class OrdenMovimientosTest {

    private val gasto1 = Gasto(
        id = 1,
        concepto = "Supermercado",
        monto = 50.0,
        categoria = "Alimentación",
        fecha = 1000L,
        tipo = TipoTransaccion.GASTO
    )
    private val gasto2 = Gasto(
        id = 2,
        concepto = "Gasolina",
        monto = 20.0,
        categoria = "Gasolina",
        fecha = 3000L,
        tipo = TipoTransaccion.GASTO
    )
    private val gasto3 = Gasto(
        id = 3,
        concepto = "Cine",
        monto = 100.0,
        categoria = "Ocio",
        fecha = 2000L,
        tipo = TipoTransaccion.GASTO
    )

    private val lista = listOf(gasto1, gasto2, gasto3)

    private fun ordenar(
        items: List<Gasto>,
        criterio: CriterioOrden,
        descendente: Boolean
    ): List<Gasto> {
        return when (criterio) {
            CriterioOrden.FECHA -> {
                if (descendente) {
                    items.sortedWith(compareByDescending<Gasto> { it.fecha }.thenByDescending { it.id })
                } else {
                    items.sortedWith(compareBy<Gasto> { it.fecha }.thenBy { it.id })
                }
            }
            CriterioOrden.CANTIDAD -> {
                if (descendente) {
                    items.sortedWith(compareByDescending<Gasto> { it.monto }.thenByDescending { it.fecha })
                } else {
                    items.sortedWith(compareBy<Gasto> { it.monto }.thenByDescending { it.fecha })
                }
            }
            CriterioOrden.CATEGORIA -> {
                if (descendente) {
                    items.sortedWith(compareByDescending<Gasto> { it.categoria.lowercase() }.thenByDescending { it.fecha })
                } else {
                    items.sortedWith(compareBy<Gasto> { it.categoria.lowercase() }.thenByDescending { it.fecha })
                }
            }
        }
    }

    @Test
    fun testOrdenPorFechaPorDefecto() {
        val ordenado = ordenar(lista, CriterioOrden.FECHA, descendente = true)
        // 3000L (gasto2), 2000L (gasto3), 1000L (gasto1)
        assertEquals(listOf(gasto2, gasto3, gasto1), ordenado)
    }

    @Test
    fun testOrdenPorFechaAscendente() {
        val ordenado = ordenar(lista, CriterioOrden.FECHA, descendente = false)
        // 1000L (gasto1), 2000L (gasto3), 3000L (gasto2)
        assertEquals(listOf(gasto1, gasto3, gasto2), ordenado)
    }

    @Test
    fun testOrdenPorCantidad() {
        val ordenadoDesc = ordenar(lista, CriterioOrden.CANTIDAD, descendente = true)
        // 100.0 (gasto3), 50.0 (gasto1), 20.0 (gasto2)
        assertEquals(listOf(gasto3, gasto1, gasto2), ordenadoDesc)

        val ordenadoAsc = ordenar(lista, CriterioOrden.CANTIDAD, descendente = false)
        // 20.0 (gasto2), 50.0 (gasto1), 100.0 (gasto3)
        assertEquals(listOf(gasto2, gasto1, gasto3), ordenadoAsc)
    }

    @Test
    fun testOrdenPorCategoria() {
        val ordenadoAsc = ordenar(lista, CriterioOrden.CATEGORIA, descendente = false)
        // Alimentación (gasto1), Gasolina (gasto2), Ocio (gasto3)
        assertEquals(listOf(gasto1, gasto2, gasto3), ordenadoAsc)

        val ordenadoDesc = ordenar(lista, CriterioOrden.CATEGORIA, descendente = true)
        // Ocio (gasto3), Gasolina (gasto2), Alimentación (gasto1)
        assertEquals(listOf(gasto3, gasto2, gasto1), ordenadoDesc)
    }
}
