package com.example.appgastos

import com.example.appgastos.data.csv.CsvValidator
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.screens.CatalogoIconos
import com.example.appgastos.ui.screens.ManzanaIcon
import com.example.appgastos.ui.screens.colorCategoria
import com.example.appgastos.ui.screens.iconoCategoria
import com.example.appgastos.ui.viewmodel.GastosViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.SendToMobile
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoriasTest {

    @Test
    fun testNuevasCategoriasEstanEnDefaultGastos() {
        val defaultGastos = GastosViewModel.DEFAULT_CATEGORIAS_GASTO
        assertTrue(defaultGastos.contains("Gasolina"))
        assertTrue(defaultGastos.contains("Regalo"))
        assertTrue(defaultGastos.contains("Internet"))
        assertTrue(defaultGastos.contains("Donaciones"))
        assertTrue(defaultGastos.contains("Restaurante"))
        assertTrue(defaultGastos.contains("Ropa"))
    }

    @Test
    fun testRegaloNoEstaEnDefaultIngresos() {
        val defaultIngresos = GastosViewModel.DEFAULT_CATEGORIAS_INGRESO
        assertFalse(defaultIngresos.contains("Regalo"))
    }

    @Test
    fun testAhorroNoEstaEnDefaultIngresosPeroSiEnGastos() {
        val defaultIngresos = GastosViewModel.DEFAULT_CATEGORIAS_INGRESO
        assertFalse(defaultIngresos.contains("Ahorro"))
        val defaultGastos = GastosViewModel.DEFAULT_CATEGORIAS_GASTO
        assertTrue(defaultGastos.contains("Ahorro"))
    }

    @Test
    fun testIconosParaNuevasCategorias() {
        assertEquals(Icons.Default.LocalGasStation, iconoCategoria("Gasolina"))
        assertEquals(Icons.Default.LocalGasStation, iconoCategoria("gasoil"))
        assertEquals(Icons.Default.CardGiftcard, iconoCategoria("Regalo"))
        assertEquals(Icons.Default.Wifi, iconoCategoria("Internet"))
        assertEquals(Icons.Default.Wifi, iconoCategoria("Fibra"))
        assertEquals(Icons.Default.VolunteerActivism, iconoCategoria("Donaciones"))
        assertEquals(Icons.Default.VolunteerActivism, iconoCategoria("ONG"))
        assertEquals(Icons.Default.Restaurant, iconoCategoria("Restaurante"))
        assertEquals(Icons.Default.Restaurant, iconoCategoria("Bar"))
        assertEquals(Icons.Default.Checkroom, iconoCategoria("Ropa"))
        assertEquals(Icons.Default.Checkroom, iconoCategoria("calzado"))
        assertEquals(Icons.Default.Checkroom, iconoCategoria("vestir"))
        assertEquals(ManzanaIcon, iconoCategoria("Alimentación"))
        assertEquals(ManzanaIcon, iconoCategoria("comida"))
    }

    @Test
    fun testColoresCategorias() {
        assertEquals(Color(0xFFEA580C), colorCategoria("Gasolina"))
        assertEquals(Color(0xFFE11D48), colorCategoria("Restaurante"))
        assertEquals(Color(0xFF2563EB), colorCategoria("Internet"))
        assertEquals(Color(0xFFEC4899), colorCategoria("Regalo"))
        assertEquals(Color(0xFF14B8A6), colorCategoria("Donaciones"))
        assertEquals(Color(0xFF0D9488), colorCategoria("Ahorro"))
        assertEquals(Color(0xFFE53935), colorCategoria("Alimentación"))
        assertEquals(Color(0xFF0284C7), colorCategoria("Transporte"))
        assertEquals(Color(0xFFC026D3), colorCategoria("Ropa"))
    }

    @Test
    fun testCatalogoIconosYPersonalizacion() {
        // Verificar catálogo
        assertTrue(CatalogoIconos.LISTA_ICONOS.size >= 50)
        assertTrue(CatalogoIconos.GRUPOS.contains("Comida"))
        assertTrue(CatalogoIconos.GRUPOS.contains("Transporte"))
        assertTrue(CatalogoIconos.GRUPOS.contains("Finanzas"))

        // Verificar búsqueda por id
        assertEquals(Icons.Default.DirectionsCar, CatalogoIconos.buscarVector("coche"))
        assertEquals(Icons.Default.FitnessCenter, CatalogoIconos.buscarVector("gym"))
        assertEquals(ManzanaIcon, CatalogoIconos.buscarVector("manzana"))

        // Por defecto "Gasolina" tiene icono de gasolinera
        assertEquals(Icons.Default.LocalGasStation, iconoCategoria("Gasolina"))

        // Con personalización asignada ("coche"), iconoCategoria debe devolver el icono personalizado
        assertEquals(Icons.Default.DirectionsCar, iconoCategoria("Gasolina", iconoPersonalizadoId = "coche"))

        // Si se pasa null como personalizado, debe devolver el icono por defecto
        assertEquals(Icons.Default.LocalGasStation, iconoCategoria("Gasolina", iconoPersonalizadoId = null))
    }

    @Test
    fun testCatalogoIconosTienenColorPropio() {
        assertTrue(CatalogoIconos.LISTA_ICONOS.isNotEmpty())
        // Comprobar que todos los iconos tienen color asignado y hay variedad
        val colores = CatalogoIconos.LISTA_ICONOS.map { it.color }.distinct()
        assertTrue("Debe haber variedad de colores entre los iconos", colores.size >= 15)
        // Comprobar colores específicos de iconos conocidos
        val manzana = CatalogoIconos.LISTA_ICONOS.first { it.id == "manzana" }
        assertEquals(Color(0xFFE53935), manzana.color)
        val gasolina = CatalogoIconos.LISTA_ICONOS.first { it.id == "gasolina" }
        assertEquals(Color(0xFFEA580C), gasolina.color)
        val cine = CatalogoIconos.LISTA_ICONOS.first { it.id == "cine" }
        assertEquals(Color(0xFF7C3AED), cine.color)
        val wifi = CatalogoIconos.LISTA_ICONOS.first { it.id == "wifi" }
        assertEquals(Color(0xFF2563EB), wifi.color)
    }

    @Test
    fun testNuevosIconosCatalogo() {
        assertEquals(Icons.Default.LocalParking, CatalogoIconos.buscarVector("parking"))
        assertEquals(Icons.Default.Chair, CatalogoIconos.buscarVector("muebles"))
        assertEquals(Icons.Default.LocalFlorist, CatalogoIconos.buscarVector("planta"))
        assertEquals(Icons.Default.ChildCare, CatalogoIconos.buscarVector("bebe"))
        assertEquals(Icons.Default.ContentCut, CatalogoIconos.buscarVector("peluqueria"))
        assertEquals(Icons.Default.Percent, CatalogoIconos.buscarVector("intereses"))
        assertEquals(Icons.Default.Smartphone, CatalogoIconos.buscarVector("movil"))
        assertEquals(Icons.Default.LocalTaxi, CatalogoIconos.buscarVector("taxi"))

        // Comprobar detección automática en iconoCategoria
        assertEquals(Icons.Default.LocalParking, iconoCategoria("Parking"))
        assertEquals(Icons.Default.LocalParking, iconoCategoria("Aparcamiento"))
        assertEquals(Icons.Default.LocalTaxi, iconoCategoria("Taxi"))
        assertEquals(Icons.Default.LocalTaxi, iconoCategoria("Uber"))
        assertEquals(Icons.Default.Chair, iconoCategoria("Muebles"))
        assertEquals(Icons.Default.LocalFlorist, iconoCategoria("Planta"))
        assertEquals(Icons.Default.ChildCare, iconoCategoria("Bebé"))
        assertEquals(Icons.Default.ContentCut, iconoCategoria("Peluquería"))
        assertEquals(Icons.Default.Percent, iconoCategoria("Intereses", esIngreso = true))
        assertEquals(Icons.Default.Smartphone, iconoCategoria("Móvil"))
    }

    @Test
    fun testDivisionIconosGastosEIngresos() {
        val gastos = CatalogoIconos.LISTA_ICONOS_GASTO
        val ingresos = CatalogoIconos.LISTA_ICONOS_INGRESO

        assertTrue(gastos.isNotEmpty())
        assertTrue(ingresos.isNotEmpty())
        assertEquals(CatalogoIconos.LISTA_ICONOS.size, gastos.size + ingresos.size)

        val idsGastos = gastos.map { it.id }.toSet()
        val idsIngresos = ingresos.map { it.id }.toSet()
        assertTrue("No debe haber IDs compartidos entre gastos e ingresos", idsGastos.intersect(idsIngresos).isEmpty())

        assertTrue(CatalogoIconos.iconosParaTipo(esGasto = true).all { it.tipo == TipoTransaccion.GASTO })
        assertTrue(CatalogoIconos.iconosParaTipo(esGasto = false).all { it.tipo == TipoTransaccion.INGRESO })

        val gruposGasto = CatalogoIconos.gruposParaTipo(esGasto = true)
        assertTrue(gruposGasto.contains("Comida"))
        assertTrue(gruposGasto.contains("Transporte"))
        assertTrue(gruposGasto.contains("Hogar"))
        assertFalse(gruposGasto.contains("Efectivo"))
        assertFalse(gruposGasto.contains("Extras"))

        val gruposIngreso = CatalogoIconos.gruposParaTipo(esGasto = false)
        assertTrue(gruposIngreso.contains("Trabajo"))
        assertTrue(gruposIngreso.contains("Finanzas"))
        assertTrue(gruposIngreso.contains("Efectivo"))
        assertTrue(gruposIngreso.contains("Extras"))
        assertFalse(gruposIngreso.contains("Comida"))
        assertFalse(gruposIngreso.contains("Transporte"))
        assertFalse(gruposIngreso.contains("Hogar"))
        assertFalse(gruposIngreso.contains("Ocio"))
        assertFalse(gruposIngreso.contains("Salud"))

        // Validación por tipo
        assertTrue(CatalogoIconos.esIconoValidoParaTipo("coche", esGasto = true))
        assertFalse(CatalogoIconos.esIconoValidoParaTipo("coche", esGasto = false))
        assertTrue(CatalogoIconos.esIconoValidoParaTipo("ahorro", esGasto = true))
        assertFalse(CatalogoIconos.esIconoValidoParaTipo("ahorro", esGasto = false))

        assertTrue(CatalogoIconos.esIconoValidoParaTipo("nomina", esGasto = false))
        assertFalse(CatalogoIconos.esIconoValidoParaTipo("nomina", esGasto = true))
        assertTrue(CatalogoIconos.esIconoValidoParaTipo("intereses", esGasto = false))
        assertFalse(CatalogoIconos.esIconoValidoParaTipo("intereses", esGasto = true))
        assertTrue(CatalogoIconos.esIconoValidoParaTipo("bizum", esGasto = false))
        assertFalse(CatalogoIconos.esIconoValidoParaTipo("bizum", esGasto = true))

        assertEquals(Icons.Default.DirectionsCar, CatalogoIconos.buscarVector("coche", esGasto = true))
        assertEquals(null, CatalogoIconos.buscarVector("coche", esGasto = false))
        assertEquals(Icons.Default.Payments, CatalogoIconos.buscarVector("nomina", esGasto = false))
        assertEquals(null, CatalogoIconos.buscarVector("nomina", esGasto = true))

        // iconoCategoria debe rechazar iconoPersonalizadoId del tipo opuesto
        assertEquals(
            Icons.Default.LocalGasStation,
            iconoCategoria("Gasolina", esIngreso = false, iconoPersonalizadoId = "nomina")
        )
        assertEquals(
            Icons.Default.Payments,
            iconoCategoria("Nómina", esIngreso = true, iconoPersonalizadoId = "coche")
        )
        assertEquals(
            Icons.AutoMirrored.Filled.SendToMobile,
            iconoCategoria("Nómina", esIngreso = true, iconoPersonalizadoId = "bizum")
        )

        // Detección por defecto para categorías de ingresos
        assertEquals(Icons.Default.Payments, iconoCategoria("Nómina", esIngreso = true))
        assertEquals(Icons.AutoMirrored.Filled.SendToMobile, iconoCategoria("Bizum", esIngreso = true))
        assertEquals(Icons.Default.SwapHoriz, iconoCategoria("Transferencia", esIngreso = true))
        assertEquals(Icons.Default.CurrencyExchange, iconoCategoria("Devolución", esIngreso = true))
        assertEquals(Icons.Default.Percent, iconoCategoria("Intereses", esIngreso = true))
        assertEquals(Icons.Default.AccountBalance, iconoCategoria("Banco", esIngreso = true))
        assertEquals(Icons.Default.EmojiEvents, iconoCategoria("Paga extra", esIngreso = true))
        assertEquals(Icons.AutoMirrored.Filled.TrendingUp, iconoCategoria("Entrada cualquiera", esIngreso = true))
    }
}
