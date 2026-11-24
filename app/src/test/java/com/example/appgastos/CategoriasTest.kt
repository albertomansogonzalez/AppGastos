package com.example.appgastos

import com.example.appgastos.data.csv.CsvValidator
import com.example.appgastos.ui.screens.ManzanaIcon
import com.example.appgastos.ui.screens.colorCategoria
import com.example.appgastos.ui.screens.iconoCategoria
import com.example.appgastos.ui.viewmodel.GastosViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Restaurant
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
}
