package com.example.appgastos

import com.example.appgastos.data.csv.CsvValidator
import com.example.appgastos.ui.screens.iconoCategoria
import com.example.appgastos.ui.viewmodel.GastosViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Wifi
import org.junit.Assert.assertEquals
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
    }
}
