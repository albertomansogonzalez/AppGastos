package com.example.appgastos

import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale

class GastoDeduplicationTest {

    private val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT)
    private val date1 = sdf.parse("20/11/2026")!!.time
    private val date2 = sdf.parse("21/11/2026")!!.time

    @Test
    fun testExactMatchIdentifiesDuplicate() {
        val g1 = Gasto(
            concepto = "Bershka.com",
            monto = 69.99,
            categoria = "Ocio",
            fecha = date1,
            iban = "ES6621006137491300119862",
            tipo = TipoTransaccion.GASTO
        )
        val g2 = Gasto(
            concepto = "  bershka.com  ",
            monto = 69.99,
            categoria = "Ropa",
            fecha = date1,
            iban = "ES6621006137491300119862",
            tipo = TipoTransaccion.GASTO
        )
        assertTrue(g1.matches(g2))
    }

    @Test
    fun testDifferentDateDoesNotMatch() {
        val g1 = Gasto(
            concepto = "Bershka.com",
            monto = 69.99,
            categoria = "Ocio",
            fecha = date1,
            tipo = TipoTransaccion.GASTO
        )
        val g2 = Gasto(
            concepto = "Bershka.com",
            monto = 69.99,
            categoria = "Ocio",
            fecha = date2,
            tipo = TipoTransaccion.GASTO
        )
        assertFalse(g1.matches(g2))
    }

    @Test
    fun testDifferentAmountDoesNotMatch() {
        val g1 = Gasto(
            concepto = "Bershka.com",
            monto = 69.99,
            categoria = "Ocio",
            fecha = date1,
            tipo = TipoTransaccion.GASTO
        )
        val g2 = Gasto(
            concepto = "Bershka.com",
            monto = 70.00,
            categoria = "Ocio",
            fecha = date1,
            tipo = TipoTransaccion.GASTO
        )
        assertFalse(g1.matches(g2))
    }

    @Test
    fun testDifferentTypeDoesNotMatch() {
        val g1 = Gasto(
            concepto = "Transferencia",
            monto = 100.0,
            categoria = "Ingresos",
            fecha = date1,
            tipo = TipoTransaccion.INGRESO
        )
        val g2 = Gasto(
            concepto = "Transferencia",
            monto = 100.0,
            categoria = "Otros",
            fecha = date1,
            tipo = TipoTransaccion.GASTO
        )
        assertFalse(g1.matches(g2))
    }

    @Test
    fun testFilterNewGastosOnlyReturnsNewItems() {
        val existing = listOf(
            Gasto(concepto = "Café", monto = 1.50, categoria = "Alimentación", fecha = date1, tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Metro", monto = 2.50, categoria = "Transporte", fecha = date1, tipo = TipoTransaccion.GASTO)
        )

        val incoming = listOf(
            Gasto(concepto = "Café", monto = 1.50, categoria = "Alimentación", fecha = date1, tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Metro", monto = 2.50, categoria = "Transporte", fecha = date1, tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Supermercado", monto = 35.80, categoria = "Alimentación", fecha = date1, tipo = TipoTransaccion.GASTO)
        )

        val (newItems, duplicates) = Gasto.filterNewGastos(incoming, existing)

        assertEquals(1, newItems.size)
        assertEquals("Supermercado", newItems[0].concepto)
        assertEquals(2, duplicates.size)
    }

    @Test
    fun testFilterNewGastosWithMultiplicity() {
        // En base de datos ya hay 1 café el 20/11
        val existing = listOf(
            Gasto(concepto = "Café", monto = 1.50, categoria = "Alimentación", fecha = date1, tipo = TipoTransaccion.GASTO)
        )

        // El nuevo extracto tiene 2 cafés el 20/11
        val incoming = listOf(
            Gasto(concepto = "Café", monto = 1.50, categoria = "Alimentación", fecha = date1, tipo = TipoTransaccion.GASTO),
            Gasto(concepto = "Café", monto = 1.50, categoria = "Alimentación", fecha = date1, tipo = TipoTransaccion.GASTO)
        )

        val (newItems, duplicates) = Gasto.filterNewGastos(incoming, existing)

        // Solo 1 nuevo debe ser añadido, y 1 marcado como duplicado
        assertEquals(1, newItems.size)
        assertEquals(1, duplicates.size)
    }

    @Test
    fun testReimportExactSameCsvFindsZeroNewItems() {
        val batch = listOf(
            Gasto(concepto = "Nómina", monto = 2000.0, categoria = "Nómina", fecha = date1, tipo = TipoTransaccion.INGRESO),
            Gasto(concepto = "Alquiler", monto = 800.0, categoria = "Hogar", fecha = date1, tipo = TipoTransaccion.GASTO)
        )

        val (newItems, duplicates) = Gasto.filterNewGastos(candidates = batch, existing = batch)

        assertEquals(0, newItems.size)
        assertEquals(2, duplicates.size)
    }

    @Test
    fun testEsNominaIdentifiesPayrollTransactions() {
        val nomina1 = Gasto(concepto = "NOMINA NOVIEMBRE", monto = 1500.0, categoria = "Nómina", tipo = TipoTransaccion.INGRESO)
        val nomina2 = Gasto(concepto = "Abono Salario Empresa", monto = 1800.0, categoria = "Ingresos", tipo = TipoTransaccion.INGRESO)
        val nomina3 = Gasto(concepto = "Ingreso sueldo", monto = 2100.0, categoria = "Transferencia", tipo = TipoTransaccion.INGRESO)
        val gastoComun = Gasto(concepto = "Mercadona", monto = 45.0, categoria = "Alimentación", tipo = TipoTransaccion.GASTO)
        val bizum = Gasto(concepto = "Bizum recibido", monto = 20.0, categoria = "Bizum", tipo = TipoTransaccion.INGRESO)

        assertTrue(nomina1.esNomina)
        assertTrue(nomina2.esNomina)
        assertTrue(nomina3.esNomina)
        assertFalse(gastoComun.esNomina)
        assertFalse(bizum.esNomina)
    }
}
