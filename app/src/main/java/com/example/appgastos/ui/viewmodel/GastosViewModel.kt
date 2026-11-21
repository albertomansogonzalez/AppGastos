package com.example.appgastos.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appgastos.data.csv.CsvValidationResult
import com.example.appgastos.data.csv.CsvValidator
import com.example.appgastos.data.db.GastosDatabaseHelper
import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.ResumenMes
import com.example.appgastos.data.model.TipoTransaccion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GastosViewModel(application: Application) : AndroidViewModel(application) {

    private val dbHelper = GastosDatabaseHelper(application)

    private val _gastos = MutableStateFlow<List<Gasto>>(emptyList())
    val gastos: StateFlow<List<Gasto>> = _gastos.asStateFlow()

    private val _validationResult = MutableStateFlow<CsvValidationResult?>(null)
    val validationResult: StateFlow<CsvValidationResult?> = _validationResult.asStateFlow()

    private val _isValidating = MutableStateFlow(false)
    val isValidating: StateFlow<Boolean> = _isValidating.asStateFlow()

    private val _mensajeConfirmacion = MutableStateFlow<String?>(null)
    val mensajeConfirmacion: StateFlow<String?> = _mensajeConfirmacion.asStateFlow()

    val totalGastado: StateFlow<Double> = _gastos.map { list ->
        list.filter { !it.esIngreso }.sumOf { it.monto }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalIngresos: StateFlow<Double> = _gastos.map { list ->
        list.filter { it.esIngreso }.sumOf { it.monto }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalNominas: StateFlow<Double> = _gastos.map { list ->
        list.filter { it.esNomina }.sumOf { it.monto }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cantidadNominas: StateFlow<Int> = _gastos.map { list ->
        list.count { it.esNomina }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalAhorro: StateFlow<Double> = _gastos.map { list ->
        list.filter { !it.esIngreso && it.esAhorro }.sumOf { it.monto }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalIngresosNoNomina: StateFlow<Double> = _gastos.map { list ->
        list.filter { it.esIngreso && !it.esNomina }.sumOf { it.monto }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalGastoNeto: StateFlow<Double> = _gastos.map { list ->
        val gastosSinAhorro = list.filter { !it.esIngreso && !it.esAhorro }.sumOf { it.monto }
        val ingresosNoNomina = list.filter { it.esIngreso && !it.esNomina }.sumOf { it.monto }
        gastosSinAhorro - ingresosNoNomina
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val resumenPorMeses: StateFlow<List<ResumenMes>> = _gastos.map { list ->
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
        cargarGastos()
    }

    fun validarCsv(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _isValidating.value = true
            val existentes = dbHelper.getAllGastos()
            val result = CsvValidator.validateCsv(getApplication(), uri, existentes)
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
                    "Se han añadido $insertados movimientos nuevos (divididos entre 2) ($duplicados omitidos por estar ya registrados)."
                insertados > 0 ->
                    "Se han guardado $insertados movimientos nuevos (divididos entre 2) en la base de datos."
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
            _gastos.value = list
        }
    }

    fun agregarGasto(concepto: String, monto: Double, categoria: String, tipo: TipoTransaccion = TipoTransaccion.GASTO) {
        viewModelScope.launch(Dispatchers.IO) {
            val nuevo = Gasto(
                concepto = concepto.trim(),
                monto = monto,
                categoria = categoria.trim(),
                fecha = System.currentTimeMillis(),
                tipo = tipo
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

    fun borrarTodosLosGastos() {
        viewModelScope.launch(Dispatchers.IO) {
            dbHelper.deleteAllGastos()
            cargarGastos()
            _mensajeConfirmacion.value = "Se han borrado todos los registros de la base de datos."
        }
    }
}
