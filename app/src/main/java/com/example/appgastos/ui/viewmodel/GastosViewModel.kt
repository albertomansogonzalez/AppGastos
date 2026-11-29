package com.example.appgastos.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appgastos.data.csv.CsvValidationResult
import com.example.appgastos.data.csv.CsvValidator
import com.example.appgastos.data.db.GastosDatabaseHelper
import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.ResumenMes
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.screens.CatalogoIconos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.random.Random

class GastosViewModel(application: Application) : AndroidViewModel(application) {

    private val dbHelper = GastosDatabaseHelper(application)
    private val prefs = application.getSharedPreferences("app_gastos_prefs", Context.MODE_PRIVATE)

    companion object {
        val DEFAULT_CATEGORIAS_GASTO = listOf(
            "Alimentación",
            "Transporte",
            "Gasolina",
            "Restaurante",
            "Hogar",
            "Internet",
            "Ocio",
            "Ropa",
            "Regalo",
            "Donaciones",
            "Ahorro",
            "Otros"
        )
        val DEFAULT_CATEGORIAS_INGRESO = listOf(
            "Nómina",
            "Bizum",
            "Transferencia",
            "Devolución",
            "Otros"
        )
        val DEFAULT_PALABRAS_GASTO: Map<String, List<String>> = mapOf(
            "Ahorro" to listOf("ahorro", "hucha"),
            "Gasolina" to listOf("repsol", "cepsa", "bp", "gasolin", "combustible"),
            "Restaurante" to listOf("restaurante", "bar", "cafe", "cafeteria", "burger", "mcdonald", "telepizza", "pizz", "dominos", "starbucks"),
            "Internet" to listOf("internet", "fibra", "vodafone", "orange", "movistar", "digi", "yoigo", "o2", "masmovil"),
            "Regalo" to listOf("regalo"),
            "Donaciones" to listOf("donacion", "donación", "donativo", "cruz roja", "unicef", "acnur", "ong"),
            "Alimentación" to listOf("mercadona", "carrefour", "lidl", "dia", "alcampo", "supermercado", "alimento", "comida", "panaderia"),
            "Transporte" to listOf("metro", "renfe", "uber", "cabify", "taxi", "peaje", "transporte"),
            "Ocio" to listOf("decathlon", "steam", "cine", "netflix", "spotify", "hbo", "ocio", "juego", "guardian"),
            "Ropa" to listOf("ropa", "zara", "pull", "stradivarius", "bershka", "mango", "h&m", "primark", "shein", "calzado", "zapato", "vestir", "moda"),
            "Hogar" to listOf("luz", "agua", "gas", "iberdrola", "endesa", "naturgy", "alquiler", "comunidad", "leroy", "ikea", "hogar"),
            "Otros" to emptyList()
        )
        val DEFAULT_PALABRAS_INGRESO: Map<String, List<String>> = mapOf(
            "Nómina" to listOf("nomina", "salario", "sueldo"),
            "Bizum" to listOf("bizum"),
            "Transferencia" to listOf("transferencia", "traspaso", "abono"),
            "Devolución" to listOf("devolucion", "reembolso"),
            "Otros" to emptyList()
        )
        private const val KEY_CATEGORIAS_GASTO = "pref_categorias_gasto"
        private const val KEY_CATEGORIAS_INGRESO = "pref_categorias_ingreso"
        private const val KEY_ENMASCARAR_ACTIVO = "pref_enmascarar_activo"
        private const val KEY_ENMASCARAR_FACTOR = "pref_enmascarar_factor"
        private const val DELIMITER = ";;"

        private fun normalizarTexto(str: String): String {
            return str.lowercase().trim()
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u")
        }

        fun obtenerPalabrasPorDefecto(categoria: String, esGasto: Boolean): List<String> {
            val defaults = if (esGasto) DEFAULT_PALABRAS_GASTO else DEFAULT_PALABRAS_INGRESO
            val catNorm = normalizarTexto(categoria)
            val entry = defaults.entries.firstOrNull {
                it.key.equals(categoria, ignoreCase = true) ||
                normalizarTexto(it.key).equals(catNorm, ignoreCase = true)
            }
            if (entry != null) return entry.value
            if (!esGasto && catNorm.contains("inversion")) {
                return listOf("interes", "dividendo")
            }
            return emptyList()
        }
    }

    private val _enmascarar = MutableStateFlow(prefs.getBoolean(KEY_ENMASCARAR_ACTIVO, false))
    val enmascarar: StateFlow<Boolean> = _enmascarar.asStateFlow()

    private val _factorEnmascaramiento = MutableStateFlow<Int?>(
        if (prefs.getBoolean(KEY_ENMASCARAR_ACTIVO, false)) {
            val f = prefs.getInt(KEY_ENMASCARAR_FACTOR, 0)
            if (f in 3..12) f else Random.nextInt(3, 13)
        } else null
    )
    val factorEnmascaramiento: StateFlow<Int?> = _factorEnmascaramiento.asStateFlow()

    fun toggleEnmascarar(activar: Boolean) {
        if (activar) {
            val nuevoFactor = Random.nextInt(3, 13) // 3..12 inclusive
            _factorEnmascaramiento.value = nuevoFactor
            _enmascarar.value = true
            prefs.edit()
                .putBoolean(KEY_ENMASCARAR_ACTIVO, true)
                .putInt(KEY_ENMASCARAR_FACTOR, nuevoFactor)
                .apply()
        } else {
            _factorEnmascaramiento.value = null
            _enmascarar.value = false
            prefs.edit()
                .putBoolean(KEY_ENMASCARAR_ACTIVO, false)
                .remove(KEY_ENMASCARAR_FACTOR)
                .apply()
        }
    }

    fun regenerarFactorEnmascaramiento() {
        if (_enmascarar.value) {
            val nuevoFactor = Random.nextInt(3, 13)
            _factorEnmascaramiento.value = nuevoFactor
            prefs.edit().putInt(KEY_ENMASCARAR_FACTOR, nuevoFactor).apply()
        }
    }

    private val _categoriasGasto = MutableStateFlow<List<String>>(cargarCategoriasGasto())
    val categoriasGasto: StateFlow<List<String>> = _categoriasGasto.asStateFlow()

    private val _categoriasIngreso = MutableStateFlow<List<String>>(cargarCategoriasIngreso())
    val categoriasIngreso: StateFlow<List<String>> = _categoriasIngreso.asStateFlow()

    private fun cargarCategoriasGasto(): List<String> {
        val raw = prefs.getString(KEY_CATEGORIAS_GASTO, null) ?: return DEFAULT_CATEGORIAS_GASTO
        val list = raw.split(DELIMITER).map { it.trim() }.filter { it.isNotEmpty() }
        if (list.isEmpty()) return DEFAULT_CATEGORIAS_GASTO
        val faltantes = DEFAULT_CATEGORIAS_GASTO.filter { def -> list.none { it.equals(def, ignoreCase = true) } }
        return if (faltantes.isNotEmpty()) {
            val unidas = (list.filterNot { it.equals("Otros", ignoreCase = true) } + faltantes.filterNot { it.equals("Otros", ignoreCase = true) } + listOf("Otros")).distinct()
            prefs.edit().putString(KEY_CATEGORIAS_GASTO, unidas.joinToString(DELIMITER)).apply()
            unidas
        } else {
            list
        }
    }

    private fun cargarCategoriasIngreso(): List<String> {
        val raw = prefs.getString(KEY_CATEGORIAS_INGRESO, null) ?: return DEFAULT_CATEGORIAS_INGRESO
        val list = raw.split(DELIMITER).map { it.trim() }.filter { it.isNotEmpty() }
            .filterNot { it.equals("Regalo", ignoreCase = true) || it.equals("Ahorro", ignoreCase = true) }
        if (list.isEmpty()) return DEFAULT_CATEGORIAS_INGRESO
        val teniaObsoleta = raw.contains("Regalo", ignoreCase = true) || raw.contains("Ahorro", ignoreCase = true)
        val faltantes = DEFAULT_CATEGORIAS_INGRESO.filter { def -> list.none { it.equals(def, ignoreCase = true) } }
        return if (faltantes.isNotEmpty() || teniaObsoleta) {
            val unidas = (list.filterNot { it.equals("Otros", ignoreCase = true) } + faltantes.filterNot { it.equals("Otros", ignoreCase = true) } + listOf("Otros")).distinct()
            prefs.edit().putString(KEY_CATEGORIAS_INGRESO, unidas.joinToString(DELIMITER)).apply()
            unidas
        } else {
            list
        }
    }

    private fun guardarCategoriasGasto(list: List<String>) {
        prefs.edit().putString(KEY_CATEGORIAS_GASTO, list.joinToString(DELIMITER)).apply()
        _categoriasGasto.value = list
    }

    private fun guardarCategoriasIngreso(list: List<String>) {
        prefs.edit().putString(KEY_CATEGORIAS_INGRESO, list.joinToString(DELIMITER)).apply()
        _categoriasIngreso.value = list
    }

    private fun prefKeyPalabras(categoria: String, esGasto: Boolean): String {
        val tipo = if (esGasto) "gasto" else "ingreso"
        val norm = normalizarTexto(categoria)
        return "pref_palabras_${tipo}_$norm"
    }

    fun obtenerPalabrasClave(categoria: String, esGasto: Boolean): List<String> {
        val key = prefKeyPalabras(categoria, esGasto)
        return if (prefs.contains(key)) {
            val raw = prefs.getString(key, "") ?: ""
            raw.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        } else {
            obtenerPalabrasPorDefecto(categoria, esGasto)
        }
    }

    private fun cargarTodasPalabrasGasto(categorias: List<String>): Map<String, List<String>> {
        return categorias.associateWith { cat -> obtenerPalabrasClave(cat, esGasto = true) }
    }

    private fun cargarTodasPalabrasIngreso(categorias: List<String>): Map<String, List<String>> {
        return categorias.associateWith { cat -> obtenerPalabrasClave(cat, esGasto = false) }
    }

    private val _palabrasClaveGasto = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val palabrasClaveGasto: StateFlow<Map<String, List<String>>> = _palabrasClaveGasto.asStateFlow()

    private val _palabrasClaveIngreso = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val palabrasClaveIngreso: StateFlow<Map<String, List<String>>> = _palabrasClaveIngreso.asStateFlow()

    private fun prefKeyIcono(categoria: String, esGasto: Boolean): String {
        val tipo = if (esGasto) "gasto" else "ingreso"
        val norm = normalizarTexto(categoria)
        return "pref_icono_${tipo}_$norm"
    }

    fun obtenerIconoCategoria(categoria: String, esGasto: Boolean): String? {
        val key = prefKeyIcono(categoria, esGasto)
        val iconId = prefs.getString(key, null)?.trim()?.ifEmpty { null } ?: return null
        return if (CatalogoIconos.esIconoValidoParaTipo(iconId, esGasto)) iconId else null
    }

    private fun cargarTodosIconosGasto(categorias: List<String>): Map<String, String> {
        return categorias.mapNotNull { cat ->
            val iconId = obtenerIconoCategoria(cat, esGasto = true)
            if (iconId != null) cat to iconId else null
        }.toMap()
    }

    private fun cargarTodosIconosIngreso(categorias: List<String>): Map<String, String> {
        return categorias.mapNotNull { cat ->
            val iconId = obtenerIconoCategoria(cat, esGasto = false)
            if (iconId != null) cat to iconId else null
        }.toMap()
    }

    private val _iconosCategoriasGasto = MutableStateFlow<Map<String, String>>(emptyMap())
    val iconosCategoriasGasto: StateFlow<Map<String, String>> = _iconosCategoriasGasto.asStateFlow()

    private val _iconosCategoriasIngreso = MutableStateFlow<Map<String, String>>(emptyMap())
    val iconosCategoriasIngreso: StateFlow<Map<String, String>> = _iconosCategoriasIngreso.asStateFlow()

    fun guardarIconoCategoria(categoria: String, esGasto: Boolean, iconId: String?) {
        val cleanIconId = iconId?.trim()?.ifEmpty { null }
        if (cleanIconId != null && !CatalogoIconos.esIconoValidoParaTipo(cleanIconId, esGasto)) {
            return
        }
        val key = prefKeyIcono(categoria, esGasto)
        if (cleanIconId != null) {
            prefs.edit().putString(key, cleanIconId).apply()
        } else {
            prefs.edit().remove(key).apply()
        }
        if (esGasto) {
            val current = _iconosCategoriasGasto.value.toMutableMap()
            if (cleanIconId != null) {
                current[categoria] = cleanIconId
            } else {
                current.remove(categoria)
            }
            _iconosCategoriasGasto.value = current
        } else {
            val current = _iconosCategoriasIngreso.value.toMutableMap()
            if (cleanIconId != null) {
                current[categoria] = cleanIconId
            } else {
                current.remove(categoria)
            }
            _iconosCategoriasIngreso.value = current
        }
    }

    fun guardarPalabrasClave(categoria: String, esGasto: Boolean, textoComas: String) {
        val key = prefKeyPalabras(categoria, esGasto)
        val palabrasList = textoComas.split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .distinct()
        prefs.edit().putString(key, palabrasList.joinToString(", ")).apply()
        if (esGasto) {
            val current = _palabrasClaveGasto.value.toMutableMap()
            current[categoria] = palabrasList
            _palabrasClaveGasto.value = current
        } else {
            val current = _palabrasClaveIngreso.value.toMutableMap()
            current[categoria] = palabrasList
            _palabrasClaveIngreso.value = current
        }
    }

    fun recalcularCategorias() {
        viewModelScope.launch(Dispatchers.IO) {
            val todos = dbHelper.getAllGastos()
            val updates = mutableListOf<Pair<Long, String>>()
            val palabrasGasto = _palabrasClaveGasto.value
            val palabrasIngreso = _palabrasClaveIngreso.value

            for (gasto in todos) {
                val nuevaCat = if (gasto.esIngreso) {
                    CsvValidator.inferirCategoriaIngreso(gasto.concepto, palabrasIngreso)
                } else {
                    CsvValidator.inferirCategoria(gasto.concepto, palabrasGasto)
                }
                if (nuevaCat != gasto.categoria) {
                    updates.add(Pair(gasto.id, nuevaCat))
                }
            }

            if (updates.isNotEmpty()) {
                dbHelper.updateCategoriasBatch(updates)
                cargarGastos()
                _mensajeConfirmacion.value = when (updates.size) {
                    1 -> "Se ha reclasificado 1 movimiento."
                    else -> "Se han reclasificado ${updates.size} movimientos."
                }
            } else {
                _mensajeConfirmacion.value = "Todos los movimientos ya coincidían con sus categorías."
            }
        }
    }

    fun aplicarCategoriaAExistentes(categoria: String, esGasto: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val todos = dbHelper.getAllGastos()
            val updates = mutableListOf<Pair<Long, String>>()
            val palabrasGasto = _palabrasClaveGasto.value
            val palabrasIngreso = _palabrasClaveIngreso.value

            val palabrasCategoria = if (esGasto) {
                palabrasGasto[categoria] ?: emptyList()
            } else {
                palabrasIngreso[categoria] ?: emptyList()
            }

            for (gasto in todos) {
                val coincideTipo = if (esGasto) !gasto.esIngreso else gasto.esIngreso
                if (!coincideTipo) continue

                val lower = gasto.concepto.lowercase()
                val coincideConEstaCategoria = palabrasCategoria.any { palabra ->
                    palabra.isNotBlank() && lower.contains(palabra.trim().lowercase())
                }

                // Solamente se añade la categoría a los elementos que tengan la palabra clave.
                // A los que ya la tenían no se les quita la categoría aunque no coincidan.
                if (coincideConEstaCategoria && !gasto.categoria.equals(categoria, ignoreCase = true)) {
                    updates.add(Pair(gasto.id, categoria))
                }
            }

            if (updates.isNotEmpty()) {
                dbHelper.updateCategoriasBatch(updates)
                cargarGastos()
                _mensajeConfirmacion.value = when (updates.size) {
                    1 -> "Se ha asignado la categoría \"$categoria\" a 1 movimiento."
                    else -> "Se ha asignado la categoría \"$categoria\" a ${updates.size} movimientos."
                }
            } else {
                _mensajeConfirmacion.value = "Ningún movimiento nuevo coincidió con las palabras clave de \"$categoria\"."
            }
        }
    }

    fun recalcularCategoria(categoria: String, esGasto: Boolean) {
        aplicarCategoriaAExistentes(categoria, esGasto)
    }

    fun agregarCategoriaGasto(nombre: String): Boolean {
        val clean = nombre.trim()
        if (clean.isEmpty() || _categoriasGasto.value.any { it.equals(clean, ignoreCase = true) }) return false
        val updated = _categoriasGasto.value + clean
        guardarCategoriasGasto(updated)
        _palabrasClaveGasto.value = cargarTodasPalabrasGasto(updated)
        return true
    }

    fun agregarCategoriaIngreso(nombre: String): Boolean {
        val clean = nombre.trim()
        if (clean.isEmpty() || _categoriasIngreso.value.any { it.equals(clean, ignoreCase = true) }) return false
        val updated = _categoriasIngreso.value + clean
        guardarCategoriasIngreso(updated)
        _palabrasClaveIngreso.value = cargarTodasPalabrasIngreso(updated)
        return true
    }

    fun modificarCategoriaGasto(antigua: String, nueva: String): Boolean {
        val clean = nueva.trim()
        if (clean.isEmpty() || clean.equals(antigua, ignoreCase = true)) return false
        val index = _categoriasGasto.value.indexOfFirst { it.equals(antigua, ignoreCase = true) }
        if (index == -1) return false
        val updated = _categoriasGasto.value.toMutableList()
        updated[index] = clean
        guardarCategoriasGasto(updated)
        val palabras = obtenerPalabrasClave(antigua, true)
        prefs.edit()
            .putString(prefKeyPalabras(clean, true), palabras.joinToString(", "))
            .remove(prefKeyPalabras(antigua, true))
            .apply()
        _palabrasClaveGasto.value = cargarTodasPalabrasGasto(updated)
        val iconoPrevio = obtenerIconoCategoria(antigua, esGasto = true)
        if (iconoPrevio != null) {
            guardarIconoCategoria(clean, esGasto = true, iconoPrevio)
            guardarIconoCategoria(antigua, esGasto = true, null)
        }
        viewModelScope.launch(Dispatchers.IO) {
            dbHelper.renameCategoria(antigua, clean)
            cargarGastos()
        }
        return true
    }

    fun modificarCategoriaIngreso(antigua: String, nueva: String): Boolean {
        val clean = nueva.trim()
        if (clean.isEmpty() || clean.equals(antigua, ignoreCase = true)) return false
        val index = _categoriasIngreso.value.indexOfFirst { it.equals(antigua, ignoreCase = true) }
        if (index == -1) return false
        val updated = _categoriasIngreso.value.toMutableList()
        updated[index] = clean
        guardarCategoriasIngreso(updated)
        val palabras = obtenerPalabrasClave(antigua, false)
        prefs.edit()
            .putString(prefKeyPalabras(clean, false), palabras.joinToString(", "))
            .remove(prefKeyPalabras(antigua, false))
            .apply()
        _palabrasClaveIngreso.value = cargarTodasPalabrasIngreso(updated)
        val iconoPrevio = obtenerIconoCategoria(antigua, esGasto = false)
        if (iconoPrevio != null) {
            guardarIconoCategoria(clean, esGasto = false, iconoPrevio)
            guardarIconoCategoria(antigua, esGasto = false, null)
        }
        viewModelScope.launch(Dispatchers.IO) {
            dbHelper.renameCategoria(antigua, clean)
            cargarGastos()
        }
        return true
    }

    fun eliminarCategoriaGasto(categoria: String): Boolean {
        if (_categoriasGasto.value.size <= 1) return false
        val updated = _categoriasGasto.value.filterNot { it.equals(categoria, ignoreCase = true) }
        guardarCategoriasGasto(updated)
        prefs.edit().remove(prefKeyPalabras(categoria, true)).apply()
        _palabrasClaveGasto.value = cargarTodasPalabrasGasto(updated)
        guardarIconoCategoria(categoria, esGasto = true, null)
        return true
    }

    fun eliminarCategoriaIngreso(categoria: String): Boolean {
        if (_categoriasIngreso.value.size <= 1) return false
        val updated = _categoriasIngreso.value.filterNot { it.equals(categoria, ignoreCase = true) }
        guardarCategoriasIngreso(updated)
        prefs.edit().remove(prefKeyPalabras(categoria, false)).apply()
        _palabrasClaveIngreso.value = cargarTodasPalabrasIngreso(updated)
        guardarIconoCategoria(categoria, esGasto = false, null)
        return true
    }

    fun restaurarCategoriasPorDefecto() {
        val editor = prefs.edit()
        prefs.all.keys.filter { it.startsWith("pref_palabras_") || it.startsWith("pref_icono_") }.forEach { editor.remove(it) }
        editor.apply()
        guardarCategoriasGasto(DEFAULT_CATEGORIAS_GASTO)
        guardarCategoriasIngreso(DEFAULT_CATEGORIAS_INGRESO)
        _palabrasClaveGasto.value = cargarTodasPalabrasGasto(DEFAULT_CATEGORIAS_GASTO)
        _palabrasClaveIngreso.value = cargarTodasPalabrasIngreso(DEFAULT_CATEGORIAS_INGRESO)
        _iconosCategoriasGasto.value = emptyMap()
        _iconosCategoriasIngreso.value = emptyMap()
    }

    private val _gastosOriginales = MutableStateFlow<List<Gasto>>(emptyList())
    val gastos: StateFlow<List<Gasto>> = combine(_gastosOriginales, _enmascarar, _factorEnmascaramiento) { list, activo, factor ->
        if (!activo || factor == null || factor <= 1) {
            list
        } else {
            list.map { gasto ->
                val montoEnmascarado = BigDecimal.valueOf(gasto.monto / factor)
                    .setScale(2, RoundingMode.HALF_UP)
                    .toDouble()
                gasto.copy(monto = montoEnmascarado)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _validationResult = MutableStateFlow<CsvValidationResult?>(null)
    val validationResult: StateFlow<CsvValidationResult?> = _validationResult.asStateFlow()

    private val _isValidating = MutableStateFlow(false)
    val isValidating: StateFlow<Boolean> = _isValidating.asStateFlow()

    private val _mensajeConfirmacion = MutableStateFlow<String?>(null)
    val mensajeConfirmacion: StateFlow<String?> = _mensajeConfirmacion.asStateFlow()

    val totalGastado: StateFlow<Double> = gastos.map { list ->
        list.filter { !it.esIngreso }.sumOf { it.monto }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalIngresos: StateFlow<Double> = gastos.map { list ->
        list.filter { it.esIngreso }.sumOf { it.monto }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalNominas: StateFlow<Double> = gastos.map { list ->
        list.filter { it.esNomina }.sumOf { it.monto }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cantidadNominas: StateFlow<Int> = gastos.map { list ->
        list.count { it.esNomina }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalAhorro: StateFlow<Double> = gastos.map { list ->
        list.filter { !it.esIngreso && it.esAhorro }.sumOf { it.monto }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalIngresosNoNomina: StateFlow<Double> = gastos.map { list ->
        list.filter { it.esIngreso && !it.esNomina }.sumOf { it.monto }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalGastoNeto: StateFlow<Double> = gastos.map { list ->
        val gastosSinAhorro = list.filter { !it.esIngreso && !it.esAhorro }.sumOf { it.monto }
        val ingresosNoNomina = list.filter { it.esIngreso && !it.esNomina }.sumOf { it.monto }
        gastosSinAhorro - ingresosNoNomina
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val resumenPorMeses: StateFlow<List<ResumenMes>> = gastos.map { list ->
        list.groupBy { it.mesKey }
            .map { (key, items) ->
                val display = items.first().mesDisplay
                val gastos = items.filter { !it.esIngreso }.sumOf { it.monto }
                val ahorro = items.filter { !it.esIngreso && it.esAhorro }.sumOf { it.monto }
                val ingresos = items.filter { it.esIngreso }.sumOf { it.monto }
                val nominas = items.filter { it.esNomina }.sumOf { it.monto }
                val ingresosNoNomina = items.filter { it.esIngreso && !it.esNomina }.sumOf { it.monto }
                val gastoNeto = (gastos - ahorro) - ingresosNoNomina
                ResumenMes(
                    mesKey = key,
                    mesDisplay = display,
                    totalGastos = gastos,
                    totalIngresos = ingresos,
                    totalNominas = nominas,
                    cantidadMovimientos = items.size,
                    totalAhorro = ahorro,
                    gastoNeto = gastoNeto
                )
            }
            .sortedByDescending { it.mesKey }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        _palabrasClaveGasto.value = cargarTodasPalabrasGasto(_categoriasGasto.value)
        _palabrasClaveIngreso.value = cargarTodasPalabrasIngreso(_categoriasIngreso.value)
        _iconosCategoriasGasto.value = cargarTodosIconosGasto(_categoriasGasto.value)
        _iconosCategoriasIngreso.value = cargarTodosIconosIngreso(_categoriasIngreso.value)
        cargarGastos()
    }

    fun validarCsv(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _isValidating.value = true
            val existentes = dbHelper.getAllGastos()
            val result = CsvValidator.validateCsv(
                context = getApplication(),
                uri = uri,
                existingGastos = existentes,
                palabrasClaveGasto = _palabrasClaveGasto.value,
                palabrasClaveIngreso = _palabrasClaveIngreso.value
            )
            _validationResult.value = result
            _isValidating.value = false
        }
    }

    fun guardarGastosImportados(gastos: List<Gasto>, totalOmitidos: Int = 0) {
        viewModelScope.launch(Dispatchers.IO) {
            val resultadoBatch = dbHelper.insertGastosDeduplicados(gastos)
            cargarGastos()
            _validationResult.value = null
            val insertados = resultadoBatch.insertados
            val duplicados = resultadoBatch.duplicados + totalOmitidos

            _mensajeConfirmacion.value = when {
                insertados > 0 && duplicados > 0 ->
                    "Se han añadido $insertados movimientos nuevos ($duplicados omitidos por estar ya registrados)."
                insertados > 0 ->
                    "Se han guardado $insertados movimientos nuevos en la base de datos."
                else ->
                    "No se añadieron movimientos: los datos ya existían previamente en la base de datos."
            }
        }
    }

    fun limpiarResultadoValidacion() {
        _validationResult.value = null
    }

    fun limpiarMensajeConfirmacion() {
        _mensajeConfirmacion.value = null
    }

    fun cargarGastos() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = dbHelper.getAllGastos()
            _gastosOriginales.value = list
        }
    }

    fun agregarGasto(
        concepto: String,
        monto: Double,
        categoria: String,
        tipo: TipoTransaccion = TipoTransaccion.GASTO,
        descripcion: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val nuevo = Gasto(
                concepto = concepto.trim(),
                monto = monto,
                categoria = categoria.trim(),
                fecha = System.currentTimeMillis(),
                tipo = tipo,
                descripcion = descripcion?.trim()?.ifEmpty { null }
            )
            dbHelper.insertGasto(nuevo)
            cargarGastos()
        }
    }

    fun eliminarGasto(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dbHelper.deleteGasto(id)
            cargarGastos()
        }
    }

    fun actualizarCategoriaGasto(id: Long, nuevaCategoria: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dbHelper.updateCategoriaGasto(id, nuevaCategoria.trim())
            cargarGastos()
        }
    }

    fun actualizarDescripcionGasto(id: Long, nuevaDescripcion: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            dbHelper.setDescripcionGasto(id, nuevaDescripcion?.trim()?.ifEmpty { null })
            cargarGastos()
        }
    }

    fun actualizarGasto(
        id: Long,
        nuevaCategoria: String,
        nuevaDescripcion: String?,
        bizumsEnlazados: Set<Long> = emptySet(),
        nuevaNota: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            dbHelper.updateGasto(
                id,
                nuevaCategoria.trim(),
                nuevaDescripcion?.trim()?.ifEmpty { null },
                nuevaNota?.trim()?.ifEmpty { null }
            )
            dbHelper.setBizumsEnlazados(id, bizumsEnlazados)
            cargarGastos()
        }
    }

    fun setBizumsEnlazados(gastoId: Long, bizumsEnlazados: Set<Long>) {
        viewModelScope.launch(Dispatchers.IO) {
            dbHelper.setBizumsEnlazados(gastoId, bizumsEnlazados)
            cargarGastos()
        }
    }

    fun borrarTodosLosGastos() {
        viewModelScope.launch(Dispatchers.IO) {
            dbHelper.deleteAllGastos()
            cargarGastos()
            _mensajeConfirmacion.value = "Se han borrado todos los registros de la base de datos."
        }
    }
}
