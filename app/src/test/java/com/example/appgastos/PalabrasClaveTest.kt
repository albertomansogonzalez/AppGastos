package com.example.appgastos

import com.example.appgastos.data.csv.CsvValidator
import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.viewmodel.GastosViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PalabrasClaveTest {

    @Test
    fun testPalabrasPorDefectoGastos() {
        val palabrasAlimentacion = GastosViewModel.obtenerPalabrasPorDefecto("Alimentación", esGasto = true)
        assertTrue(palabrasAlimentacion.contains("mercadona"))
        assertTrue(palabrasAlimentacion.contains("carrefour"))
        assertTrue(palabrasAlimentacion.contains("lidl"))
        assertTrue(palabrasAlimentacion.contains("alimento"))
        org.junit.Assert.assertFalse(palabrasAlimentacion.contains("aliment"))
        org.junit.Assert.assertFalse(palabrasAlimentacion.contains("santa teresa"))

        val palabrasGasolina = GastosViewModel.obtenerPalabrasPorDefecto("Gasolina", esGasto = true)
        assertTrue(palabrasGasolina.contains("repsol"))
        assertTrue(palabrasGasolina.contains("cepsa"))
        assertTrue(palabrasGasolina.contains("combustible"))

        val palabrasRestaurante = GastosViewModel.obtenerPalabrasPorDefecto("Restaurante", esGasto = true)
        assertTrue(palabrasRestaurante.contains("restaurante"))
        assertTrue(palabrasRestaurante.contains("burger"))

        val palabrasInternet = GastosViewModel.obtenerPalabrasPorDefecto("Internet", esGasto = true)
        assertTrue(palabrasInternet.contains("internet"))
        assertTrue(palabrasInternet.contains("fibra"))

        val palabrasDonaciones = GastosViewModel.obtenerPalabrasPorDefecto("Donaciones", esGasto = true)
        assertTrue(palabrasDonaciones.contains("donacion"))
        assertTrue(palabrasDonaciones.contains("ong"))

        val palabrasRopa = GastosViewModel.obtenerPalabrasPorDefecto("Ropa", esGasto = true)
        assertTrue(palabrasRopa.contains("ropa"))
        assertTrue(palabrasRopa.contains("zara"))
        assertTrue(palabrasRopa.contains("stradivarius"))
        assertTrue(palabrasRopa.contains("calzado"))
    }

    @Test
    fun testPalabrasPorDefectoIngresos() {
        val palabrasNomina = GastosViewModel.obtenerPalabrasPorDefecto("Nómina", esGasto = false)
        assertTrue(palabrasNomina.contains("nomina"))
        assertTrue(palabrasNomina.contains("salario"))
        assertTrue(palabrasNomina.contains("sueldo"))

        val palabrasBizum = GastosViewModel.obtenerPalabrasPorDefecto("Bizum", esGasto = false)
        assertTrue(palabrasBizum.contains("bizum"))

        val palabrasTransferencia = GastosViewModel.obtenerPalabrasPorDefecto("Transferencia", esGasto = false)
        assertTrue(palabrasTransferencia.contains("transferencia"))
        assertTrue(palabrasTransferencia.contains("traspaso"))
    }

    @Test
    fun testPalabrasPorDefectoInsensibleMayusculasYTildes() {
        val palabras1 = GastosViewModel.obtenerPalabrasPorDefecto("alimentacion", esGasto = true)
        assertTrue(palabras1.contains("mercadona"))

        val palabras2 = GastosViewModel.obtenerPalabrasPorDefecto("NOMINA", esGasto = false)
        assertTrue(palabras2.contains("nomina"))
    }

    @Test
    fun testInferirCategoriaSinCustomRules() {
        assertEquals("Alimentación", CsvValidator.inferirCategoria("Compra Mercadona"))
        assertEquals("Alimentación", CsvValidator.inferirCategoria("Compra alimento para casa"))
        assertEquals("Otros", CsvValidator.inferirCategoria("Pasteleria Santa Teresa"))
        assertEquals("Gasolina", CsvValidator.inferirCategoria("Estación Repsol"))
        assertEquals("Restaurante", CsvValidator.inferirCategoria("Cena McDonalds"))
        assertEquals("Internet", CsvValidator.inferirCategoria("Recibo Digi Fibra"))
        assertEquals("Donaciones", CsvValidator.inferirCategoria("Aportación Cruz Roja"))
        assertEquals("Regalo", CsvValidator.inferirCategoria("Compra de Regalo"))
        assertEquals("Ropa", CsvValidator.inferirCategoria("Compra Zara Moda"))
        assertEquals("Ropa", CsvValidator.inferirCategoria("Stradivarius Online"))
        assertEquals("Otros", CsvValidator.inferirCategoria("Concepto desconocido xyz"))

        assertEquals("Nómina", CsvValidator.inferirCategoriaIngreso("Nomina Empresa SL"))
        assertEquals("Bizum", CsvValidator.inferirCategoriaIngreso("Bizum de Juan"))
        assertEquals("Transferencia", CsvValidator.inferirCategoriaIngreso("Traspaso entre cuentas"))
        assertEquals("Otros", CsvValidator.inferirCategoriaIngreso("Regalo cumpleaños"))
    }

    @Test
    fun testInferirCategoriaConCustomPalabras() {
        val customMap = mapOf(
            "Mascotas" to listOf("tiendanimal", "veterinario", "kiwoko"),
            "Gasolina" to listOf("repsol", "cepsa", "bp", "shell", "petrol"),
            "Otros" to emptyList()
        )

        // Categoría nueva detectada por palabras clave personalizadas
        assertEquals("Mascotas", CsvValidator.inferirCategoria("Factura Clinica Veterinario", customMap))
        assertEquals("Mascotas", CsvValidator.inferirCategoria("Compra en Tiendanimal Online", customMap))

        // Categoría existente con palabra clave añadida
        assertEquals("Gasolina", CsvValidator.inferirCategoria("Pago en gasolinera Shell", customMap))

        // Si no coincide con customMap, recurre a reglas por defecto
        assertEquals("Alimentación", CsvValidator.inferirCategoria("Compra en Carrefour", customMap))
        assertEquals("Internet", CsvValidator.inferirCategoria("Fibra Orange", customMap))
    }

    @Test
    fun testInferirCategoriaIngresoConCustomPalabras() {
        val customMap = mapOf(
            "Alquiler" to listOf("inquilino", "renta piso"),
            "Nómina" to listOf("nomina", "salario")
        )

        assertEquals("Alquiler", CsvValidator.inferirCategoriaIngreso("Pago renta piso noviembre", customMap))
        assertEquals("Nómina", CsvValidator.inferirCategoriaIngreso("Abono de salario", customMap))
        // Regla por defecto si no está en custom
        assertEquals("Bizum", CsvValidator.inferirCategoriaIngreso("Bizum de Pedro", customMap))
    }

    @Test
    fun testReclasificarMovimientosExistentes() {
        val movimientos = listOf(
            Gasto(id = 1, concepto = "Veterinario centro", monto = 45.0, categoria = "Otros", tipo = TipoTransaccion.GASTO),
            Gasto(id = 2, concepto = "Compra Mercadona", monto = 30.0, categoria = "Alimentación", tipo = TipoTransaccion.GASTO),
            Gasto(id = 3, concepto = "Inquilino Juan piso", monto = 500.0, categoria = "Otros", tipo = TipoTransaccion.INGRESO)
        )

        val customGastos = mapOf("Mascotas" to listOf("veterinario"))
        val customIngresos = mapOf("Alquiler" to listOf("inquilino"))

        val reclasificados = movimientos.map { gasto ->
            val nuevaCat = if (gasto.esIngreso) {
                CsvValidator.inferirCategoriaIngreso(gasto.concepto, customIngresos)
            } else {
                CsvValidator.inferirCategoria(gasto.concepto, customGastos)
            }
            gasto.copy(categoria = nuevaCat)
        }

        assertEquals("Mascotas", reclasificados[0].categoria)
        assertEquals("Alimentación", reclasificados[1].categoria)
        assertEquals("Alquiler", reclasificados[2].categoria)
    }

    @Test
    fun testAplicarCategoriaAExistentesSoloAnade() {
        val categoriaEditada = "Gasolina"
        val palabrasGasolina = listOf("repsol", "cepsa", "shell")

        val movimientos = listOf(
            Gasto(id = 1, concepto = "Pago en Shell estacion", monto = 50.0, categoria = "Otros", tipo = TipoTransaccion.GASTO),
            Gasto(id = 2, concepto = "Compra Mercadona", monto = 30.0, categoria = "Alimentación", tipo = TipoTransaccion.GASTO),
            Gasto(id = 3, concepto = "Antiguo Repsol", monto = 40.0, categoria = "Gasolina", tipo = TipoTransaccion.GASTO),
            Gasto(id = 4, concepto = "Recibo Digi Fibra", monto = 25.0, categoria = "Otros", tipo = TipoTransaccion.GASTO),
            // Gasto 5 ya tenía "Gasolina", pero su concepto no coincide con las palabras clave.
            // Con la nueva regla, ¡NO se le quita la categoría!
            Gasto(id = 5, concepto = "Lavado de coche hidro", monto = 30.0, categoria = "Gasolina", tipo = TipoTransaccion.GASTO)
        )

        val updates = mutableListOf<Pair<Long, String>>()
        for (gasto in movimientos) {
            if (gasto.esIngreso) continue
            val lower = gasto.concepto.lowercase()
            val coincide = palabrasGasolina.any { lower.contains(it) }
            if (coincide && !gasto.categoria.equals(categoriaEditada, ignoreCase = true)) {
                updates.add(Pair(gasto.id, categoriaEditada))
            }
        }

        // Solo se actualiza el movimiento 1 (Shell) para asignarlo a Gasolina.
        // El movimiento 5 mantiene su categoría Gasolina sin tocarse.
        assertEquals(1, updates.size)
        assertEquals(1L to "Gasolina", updates[0])
    }
}
