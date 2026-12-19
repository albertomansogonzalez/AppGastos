package com.example.appgastos.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.SendToMobile
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.appgastos.data.csv.CsvValidationResult
import com.example.appgastos.data.model.FiltroMesAnioHelper
import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.ResumenMes
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.viewmodel.GastosViewModel
import java.text.Normalizer
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

enum class CriterioOrden {
    FECHA,
    CANTIDAD,
    CATEGORIA
}

fun obtenerCategoriasParaFiltro(
    filtroTipo: String,
    categoriasGasto: List<String>,
    movimientos: List<Gasto>
): List<String> {
    if (filtroTipo != "GASTOS") return emptyList()
    val base = categoriasGasto + movimientos.filter { !it.esIngreso }.map { it.categoria }
    return base
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }
}

fun filtrarPorCategoria(
    movimientos: List<Gasto>,
    categoriaSeleccionada: String?
): List<Gasto> {
    if (categoriaSeleccionada.isNullOrBlank()) return movimientos
    return movimientos.filter { it.categoria.equals(categoriaSeleccionada, ignoreCase = true) }
}

private fun normalizarParaBusqueda(texto: String): String {
    val decomposed = Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
    return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
}

fun filtrarPorTexto(
    movimientos: List<Gasto>,
    textoBusqueda: String
): List<Gasto> {
    val query = textoBusqueda.trim()
    if (query.isEmpty()) return movimientos
    val normalizado = normalizarParaBusqueda(query)
    return movimientos.filter { gasto ->
        normalizarParaBusqueda(gasto.concepto).contains(normalizado) ||
            normalizarParaBusqueda(gasto.categoria).contains(normalizado) ||
            (gasto.descripcion != null && normalizarParaBusqueda(gasto.descripcion).contains(normalizado)) ||
            (gasto.nota != null && normalizarParaBusqueda(gasto.nota).contains(normalizado))
    }
}

data class PuntoAhorroMensual(
    val mesKey: String,
    val etiquetaCorta: String,
    val etiquetaLarga: String,
    val ahorroMes: Double,
    val ahorroAcumulado: Double,
    val cantidadMovimientos: Int
)

fun calcularEvolucionAhorroMensual(todosLosMovimientos: List<Gasto>): List<PuntoAhorroMensual> =
    calcularEvolucionMensualFiltrada(todosLosMovimientos) { !it.esIngreso && it.esAhorro }

fun calcularEvolucionNominasMensual(todosLosMovimientos: List<Gasto>): List<PuntoAhorroMensual> =
    calcularEvolucionMensualFiltrada(todosLosMovimientos) { it.esNomina }

/**
 * Calcula la evolución temporal mensual de gastos:
 * - Sin filtros activos: usa el cálculo de "Gasto Neto" del Resumen principal:
 *   (Gastos Totales - Ahorro apartado) - Otros ingresos (no nóminas).
 * - Con filtro de categoría o búsqueda por texto activos: suma únicamente los gastos
 *   que coinciden con esos filtros en cada mes (descontando los Bizums enlazados a ellos).
 */
fun calcularEvolucionGastosMensual(
    todosLosMovimientos: List<Gasto>,
    categoriaFiltro: String? = null,
    textoBusqueda: String = ""
): List<PuntoAhorroMensual> {
    val hayFiltros = !categoriaFiltro.isNullOrBlank() || textoBusqueda.isNotBlank()
    val movimientosPorMes = todosLosMovimientos.groupBy { it.mesKey }

    if (hayFiltros) {
        val gastosFiltradosPorMes = movimientosPorMes.mapValues { (_, movs) ->
            val gastosMes = Gasto.filtrarGastosSinIngresoAContinuacion(movs)
            val porCategoria = filtrarPorCategoria(gastosMes, categoriaFiltro)
            filtrarPorTexto(porCategoria, textoBusqueda)
        }.filterValues { it.isNotEmpty() }
        if (gastosFiltradosPorMes.isEmpty()) return emptyList()

        val limites = FiltroMesAnioHelper.obtenerLimites(gastosFiltradosPorMes.keys.toList()) ?: return emptyList()
        val (minYear, minMonth) = limites.first
        val (maxYear, maxMonth) = limites.second

        val resultado = mutableListOf<PuntoAhorroMensual>()
        var acumulado = 0.0
        var y = minYear
        var m = minMonth
        while (y < maxYear || (y == maxYear && m <= maxMonth)) {
            val mesKey = FiltroMesAnioHelper.formatoMesKey(y, m)
            val gastosMes = gastosFiltradosPorMes[mesKey].orEmpty()
            val sumaMes = gastosMes.sumOf { maxOf(0.0, Gasto.calcularGastoNetoConBizums(it, todosLosMovimientos)) }
            acumulado += sumaMes
            val nombreMes = FiltroMesAnioHelper.nombreMes(m)
            val abrev = nombreMes.take(3)
            val anioCorto = (y % 100).toString().padStart(2, '0')
            resultado.add(
                PuntoAhorroMensual(
                    mesKey = mesKey,
                    etiquetaCorta = "$abrev $anioCorto",
                    etiquetaLarga = "$nombreMes $y",
                    ahorroMes = sumaMes,
                    ahorroAcumulado = acumulado,
                    cantidadMovimientos = gastosMes.size
                )
            )
            m++
            if (m > 12) {
                m = 1
                y++
            }
        }
        return resultado
    }

    val mesesConActividadGasto = movimientosPorMes.filterValues { movs ->
        movs.any { (!it.esIngreso && !it.esAhorro) || (it.esIngreso && !it.esNomina) }
    }
    if (mesesConActividadGasto.isEmpty()) return emptyList()

    val limites = FiltroMesAnioHelper.obtenerLimites(mesesConActividadGasto.keys.toList()) ?: return emptyList()
    val (minYear, minMonth) = limites.first
    val (maxYear, maxMonth) = limites.second

    val resultado = mutableListOf<PuntoAhorroMensual>()
    var acumulado = 0.0
    var y = minYear
    var m = minMonth
    while (y < maxYear || (y == maxYear && m <= maxMonth)) {
        val mesKey = FiltroMesAnioHelper.formatoMesKey(y, m)
        val movsMes = movimientosPorMes[mesKey].orEmpty()
        val gastosTotalesMes = movsMes.filter { !it.esIngreso }.sumOf { it.monto }
        val ahorroMesTotal = movsMes.filter { !it.esIngreso && it.esAhorro }.sumOf { it.monto }
        val ingresosNoNominaMes = movsMes.filter { it.esIngreso && !it.esNomina }.sumOf { it.monto }
        val gastoNetoMes = (gastosTotalesMes - ahorroMesTotal) - ingresosNoNominaMes
        val cantidadGastosMes = Gasto.filtrarGastosSinIngresoAContinuacion(movsMes).size
        acumulado += gastoNetoMes
        val nombreMes = FiltroMesAnioHelper.nombreMes(m)
        val abrev = nombreMes.take(3)
        val anioCorto = (y % 100).toString().padStart(2, '0')
        resultado.add(
            PuntoAhorroMensual(
                mesKey = mesKey,
                etiquetaCorta = "$abrev $anioCorto",
                etiquetaLarga = "$nombreMes $y",
                ahorroMes = gastoNetoMes,
                ahorroAcumulado = acumulado,
                cantidadMovimientos = cantidadGastosMes
            )
        )
        m++
        if (m > 12) {
            m = 1
            y++
        }
    }
    return resultado
}

private fun calcularEvolucionMensualFiltrada(
    todosLosMovimientos: List<Gasto>,
    predicado: (Gasto) -> Boolean
): List<PuntoAhorroMensual> {
    val movimientosFiltrados = todosLosMovimientos.filter(predicado)
    if (movimientosFiltrados.isEmpty()) return emptyList()

    val porMes = movimientosFiltrados.groupBy { it.mesKey }
    val limites = FiltroMesAnioHelper.obtenerLimites(porMes.keys.toList()) ?: return emptyList()
    val (minYear, minMonth) = limites.first
    val (maxYear, maxMonth) = limites.second

    val resultado = mutableListOf<PuntoAhorroMensual>()
    var acumulado = 0.0
    var y = minYear
    var m = minMonth
    while (y < maxYear || (y == maxYear && m <= maxMonth)) {
        val mesKey = FiltroMesAnioHelper.formatoMesKey(y, m)
        val movsMes = porMes[mesKey].orEmpty()
        val sumaMes = movsMes.sumOf { it.monto }
        acumulado += sumaMes
        val nombreMes = FiltroMesAnioHelper.nombreMes(m)
        val abrev = nombreMes.take(3)
        val anioCorto = (y % 100).toString().padStart(2, '0')
        resultado.add(
            PuntoAhorroMensual(
                mesKey = mesKey,
                etiquetaCorta = "$abrev $anioCorto",
                etiquetaLarga = "$nombreMes $y",
                ahorroMes = sumaMes,
                ahorroAcumulado = acumulado,
                cantidadMovimientos = movsMes.size
            )
        )
        m++
        if (m > 12) {
            m = 1
            y++
        }
    }
    return resultado
}

fun calcularZoomHorizontalAhorro(
    zoomActual: Float,
    factorPinza: Float,
    minZoom: Float,
    maxZoom: Float
): Float {
    if (!factorPinza.isFinite() || factorPinza <= 0f) return zoomActual.coerceIn(minZoom, maxZoom)
    return (zoomActual * factorPinza).coerceIn(minZoom, maxZoom)
}

fun calcularScrollTrasZoomHorizontal(
    scrollActual: Float,
    centroideX: Float,
    zoomAnterior: Float,
    zoomNuevo: Float
): Int {
    if (zoomAnterior <= 0f || !zoomAnterior.isFinite() || !zoomNuevo.isFinite()) {
        return scrollActual.roundToInt().coerceAtLeast(0)
    }
    val ratio = zoomNuevo / zoomAnterior
    return ((scrollActual + centroideX) * ratio - centroideX)
        .roundToInt()
        .coerceAtLeast(0)
}

enum class ModoEscalaEjeX {
    MESES_CON_ANIO, // >= 44dp por mes: "Ene 26", "Feb 26"...
    MESES_CORTOS,   // 34dp..44dp por mes: "Ene", "Feb", "Mar"...
    SOLO_ANIOS      // < 34dp por mes (zoom alejado): "2024", "2025", "2026"
}

data class BloqueAnioEjeX(
    val anio: String,
    val indiceInicio: Int,
    val cantidadMeses: Int
)

fun determinarModoEscalaEjeX(anchoPorMesDp: Float): ModoEscalaEjeX = when {
    anchoPorMesDp < 34f -> ModoEscalaEjeX.SOLO_ANIOS
    anchoPorMesDp < 44f -> ModoEscalaEjeX.MESES_CORTOS
    else -> ModoEscalaEjeX.MESES_CON_ANIO
}

fun agruparBloquesAnioEjeX(puntos: List<PuntoAhorroMensual>): List<BloqueAnioEjeX> {
    if (puntos.isEmpty()) return emptyList()
    val bloques = mutableListOf<BloqueAnioEjeX>()
    var anioActual = puntos.first().mesKey.substringBefore("-")
    var inicioActual = 0
    var conteoActual = 1
    for (i in 1 until puntos.size) {
        val anio = puntos[i].mesKey.substringBefore("-")
        if (anio == anioActual) {
            conteoActual++
        } else {
            bloques.add(BloqueAnioEjeX(anioActual, inicioActual, conteoActual))
            anioActual = anio
            inicioActual = i
            conteoActual = 1
        }
    }
    bloques.add(BloqueAnioEjeX(anioActual, inicioActual, conteoActual))
    return bloques
}

private fun percentilLineal(ordenados: List<Double>, p: Double): Double {
    if (ordenados.isEmpty()) return 0.0
    if (ordenados.size == 1) return ordenados.first()
    val pos = p * (ordenados.size - 1)
    val lo = pos.toInt().coerceIn(0, ordenados.lastIndex)
    val hi = (lo + 1).coerceIn(0, ordenados.lastIndex)
    val frac = pos - lo
    return ordenados[lo] + (ordenados[hi] - ordenados[lo]) * frac
}

/**
 * Calcula un tope robusto para el eje Y ignorando valores atípicos (outliers) muy altos,
 * para que la mayoría de los meses se visualicen con buena precisión vertical.
 */
fun calcularTopeEjeYRobusto(valores: List<Double>): Double {
    val positivos = valores.filter { it > 0.0 }.sorted()
    if (positivos.isEmpty()) return 1.0
    val maxReal = positivos.last()
    if (positivos.size < 4) return maxReal

    val q1 = percentilLineal(positivos, 0.25)
    val q3 = percentilLineal(positivos, 0.75)
    val iqr = q3 - q1
    val limiteOutlier = if (iqr > 0.0) q3 + 1.5 * iqr else q3 * 1.5

    if (maxReal > limiteOutlier * 1.15) {
        val maxNormal = positivos.filter { it <= limiteOutlier }.maxOrNull() ?: q3
        val topeAjustado = maxNormal * 1.15
        if (topeAjustado in 1.0..maxReal * 0.95) {
            return topeAjustado
        }
    }
    return maxReal
}

/**
 * Calcula el tope dinámico del eje Y teniendo en cuenta únicamente los meses actualmente
 * visibles en el área desplazable del gráfico (según scroll horizontal y zoom).
 */
fun calcularTopeEjeYVisible(
    valores: List<Double>,
    scrollPx: Float,
    viewportWidthPx: Float,
    totalWidthPx: Float
): Double {
    if (valores.isEmpty()) return 1.0
    if (valores.size == 1 || totalWidthPx <= 0f || viewportWidthPx <= 0f) {
        return (valores.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
    }
    val anchoItemPx = totalWidthPx / valores.size.toFloat()
    val inicioVisible = scrollPx.coerceAtLeast(0f)
    val finVisible = (inicioVisible + viewportWidthPx).coerceAtMost(totalWidthPx)
    val margenPx = anchoItemPx * 0.15f
    val primerIndice = ((inicioVisible + margenPx) / anchoItemPx).toInt().coerceIn(0, valores.lastIndex)
    val ultimoIndice = ((finVisible - margenPx) / anchoItemPx).toInt().coerceIn(primerIndice, valores.lastIndex)

    var maxVisible = 0.0
    for (i in primerIndice..ultimoIndice) {
        if (valores[i] > maxVisible) {
            maxVisible = valores[i]
        }
    }
    if (maxVisible <= 0.0) {
        return (valores.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
    }
    return maxVisible
}

/**
 * Suaviza una serie temporal mensual mediante una media móvil centrada de 3 meses
 * (cada valor promediado con el mes anterior y el siguiente; los extremos se promedian con su vecino).
 */
fun calcularSuavizadoMensual(valores: List<Double>): List<Double> {
    if (valores.size <= 1) return valores
    return valores.indices.map { i ->
        when (i) {
            0 -> (valores[0] + valores[1]) / 2.0
            valores.lastIndex -> (valores[i - 1] + valores[i]) / 2.0
            else -> (valores[i - 1] + valores[i] + valores[i + 1]) / 3.0
        }
    }
}

data class PuntoAhorroAnual(
    val anio: String,
    val ahorroAnual: Double,
    val mediaMensualAnio: Double,
    val cantidadMovimientos: Int,
    val mesesCubiertos: Int
)

fun calcularEvolucionAhorroAnual(puntosMensuales: List<PuntoAhorroMensual>): List<PuntoAhorroAnual> {
    if (puntosMensuales.isEmpty()) return emptyList()
    val agrupados = linkedMapOf<String, MutableList<PuntoAhorroMensual>>()
    puntosMensuales.forEach { punto ->
        val anio = punto.mesKey.substringBefore("-")
        agrupados.getOrPut(anio) { mutableListOf() }.add(punto)
    }
    return agrupados.map { (anio, meses) ->
        val suma = meses.sumOf { it.ahorroMes }
        val numMovs = meses.sumOf { it.cantidadMovimientos }
        val mesesCubiertos = meses.size.coerceAtLeast(1)
        PuntoAhorroAnual(
            anio = anio,
            ahorroAnual = suma,
            mediaMensualAnio = suma / mesesCubiertos,
            cantidadMovimientos = numMovs,
            mesesCubiertos = mesesCubiertos
        )
    }
}

/**
 * Calcula el porcentaje de ahorro respecto a las nóminas (totalAhorro / totalNominas * 100).
 * Devuelve null si no hay nóminas (> 0) en el periodo para evitar división por cero.
 */
fun calcularPorcentajeAhorroSobreNominas(totalAhorro: Double, totalNominas: Double): Double? {
    if (totalNominas <= 0.0) return null
    return (totalAhorro / totalNominas) * 100.0
}

enum class ModoGraficoEvolucion {
    MENSUAL,
    ANUAL,
    ACUMULADO
}

val categoriasDisponibles = listOf("Alimentación", "Transporte", "Gasolina", "Restaurante", "Hogar", "Internet", "Ocio", "Ropa", "Regalo", "Donaciones", "Ahorro", "Otros")
val categoriasIngresoDefault = listOf("Nómina", "Bizum", "Transferencia", "Devolución", "Otros")

// Tipos MIME exclusivos para ficheros CSV
val csvMimeTypes = arrayOf(
    "text/csv",
    "text/comma-separated-values",
    "application/csv",
    "application/vnd.ms-excel"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: GastosViewModel) {
    val gastos by viewModel.gastos.collectAsState()
    val totalGastado by viewModel.totalGastado.collectAsState()
    val totalIngresos by viewModel.totalIngresos.collectAsState()
    val totalNominas by viewModel.totalNominas.collectAsState()
    val cantidadNominas by viewModel.cantidadNominas.collectAsState()
    val resumenPorMeses by viewModel.resumenPorMeses.collectAsState()
    val categoriasGasto by viewModel.categoriasGasto.collectAsState()
    val categoriasIngreso by viewModel.categoriasIngreso.collectAsState()
    val iconosGasto by viewModel.iconosCategoriasGasto.collectAsState()
    val iconosIngreso by viewModel.iconosCategoriasIngreso.collectAsState()
    val enmascararActivado by viewModel.enmascarar.collectAsState()
    val factorEnmascaramiento by viewModel.factorEnmascaramiento.collectAsState()

    val validationResult by viewModel.validationResult.collectAsState()
    val isValidating by viewModel.isValidating.collectAsState()
    val mensajeConfirmacion by viewModel.mensajeConfirmacion.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showConfigCategoriasDialog by remember { mutableStateOf(false) }
    var showSeleccionarMesDialog by remember { mutableStateOf(false) }
    var showDiagramaCategoriasDialog by remember { mutableStateOf(false) }
    var showGraficoGastosMensualesDialog by remember { mutableStateOf(false) }
    var graficoGastosMensualesFiltrado by remember { mutableStateOf(false) }
    var showGraficoAhorroDialog by remember { mutableStateOf(false) }
    var showGraficoNominasDialog by remember { mutableStateOf(false) }
    var showSumaGastosDialog by remember { mutableStateOf(false) }
    var gastoParaModificarCategoria by remember { mutableStateOf<Gasto?>(null) }
    var mesSeleccionado by remember { mutableStateOf("TODOS") } // "TODOS" o "yyyy-MM" (ej. "2026-11")
    var inicializadoAlMasReciente by remember { mutableStateOf(false) }

    // Inicializar al mes más reciente cuando se disponga de datos por primera vez
    LaunchedEffect(resumenPorMeses) {
        if (!inicializadoAlMasReciente && resumenPorMeses.isNotEmpty()) {
            mesSeleccionado = resumenPorMeses.first().mesKey
            inicializadoAlMasReciente = true
        }
    }

    var filtroTipo by remember { mutableStateOf("GASTOS") } // "GASTOS", "TODOS", "INGRESOS", "NOMINAS", "AHORRO"
    var filtroCategoria by remember { mutableStateOf<String?>(null) } // null = Todas las categorías
    var expandedFiltroCategoria by remember { mutableStateOf(false) }
    var mostrarBuscador by remember { mutableStateOf(false) }
    var textoBusqueda by remember { mutableStateOf("") }
    val buscadorFocusRequester = remember { FocusRequester() }
    var criterioOrden by remember { mutableStateOf(CriterioOrden.FECHA) } // CriterioOrden.FECHA por defecto
    var ordenDescendente by remember { mutableStateOf(true) }

    LaunchedEffect(mostrarBuscador) {
        if (mostrarBuscador) {
            buscadorFocusRequester.requestFocus()
        }
    }

    // 1. Filtrar primero por el mes seleccionado
    val gastosDelMes = remember(gastos, mesSeleccionado) {
        if (mesSeleccionado == "TODOS") {
            gastos
        } else {
            gastos.filter { it.mesKey == mesSeleccionado }
        }
    }

    // 2. Filtrar a continuación por el tipo de transacción (Todos, Ingresos, Gastos, Nóminas, Ahorro)
    val gastosFiltradosPorTipo = remember(gastosDelMes, filtroTipo) {
        when (filtroTipo) {
            "INGRESOS" -> gastosDelMes.filter { it.esIngreso }
            "GASTOS" -> Gasto.filtrarGastosSinIngresoAContinuacion(gastosDelMes)
            "NOMINAS" -> gastosDelMes.filter { it.esNomina }
            "AHORRO" -> gastosDelMes.filter { it.esAhorro }
            else -> gastosDelMes
        }
    }

    // Categorías de gasto disponibles para el filtro desplegable (solo activo cuando filtroTipo == "GASTOS")
    val categoriasParaFiltro = remember(filtroTipo, categoriasGasto, gastosFiltradosPorTipo) {
        obtenerCategoriasParaFiltro(filtroTipo, categoriasGasto, gastosFiltradosPorTipo)
    }

    // Si se sale de "GASTOS" o la categoría activa ya no pertenece a gastos, limpiar el filtro y cerrar menú
    LaunchedEffect(filtroTipo, categoriasParaFiltro) {
        if (filtroTipo != "GASTOS") {
            filtroCategoria = null
            expandedFiltroCategoria = false
        } else if (filtroCategoria != null && categoriasParaFiltro.none { it.equals(filtroCategoria, ignoreCase = true) }) {
            filtroCategoria = null
        }
    }

    // 2b. Filtrar por categoría seleccionada (solo aplica cuando filtroTipo == "GASTOS")
    val gastosFiltradosPorTipoYCategoria = remember(gastosFiltradosPorTipo, filtroTipo, filtroCategoria) {
        if (filtroTipo == "GASTOS") {
            filtrarPorCategoria(gastosFiltradosPorTipo, filtroCategoria)
        } else {
            gastosFiltradosPorTipo
        }
    }

    // 2c. Filtrar por texto buscado (concepto, descripción o categoría)
    val gastosFiltradosPorTexto = remember(gastosFiltradosPorTipoYCategoria, textoBusqueda) {
        filtrarPorTexto(gastosFiltradosPorTipoYCategoria, textoBusqueda)
    }

    // 3. Ordenar según el criterio seleccionado (Fecha, Cantidad o Categoría)
    val gastosFiltrados = remember(gastosFiltradosPorTexto, criterioOrden, ordenDescendente) {
        when (criterioOrden) {
            CriterioOrden.FECHA -> {
                if (ordenDescendente) {
                    gastosFiltradosPorTexto.sortedWith(compareByDescending<Gasto> { it.fecha }.thenByDescending { it.id })
                } else {
                    gastosFiltradosPorTexto.sortedWith(compareBy<Gasto> { it.fecha }.thenBy { it.id })
                }
            }
            CriterioOrden.CANTIDAD -> {
                if (ordenDescendente) {
                    gastosFiltradosPorTexto.sortedWith(compareByDescending<Gasto> { it.monto }.thenByDescending { it.fecha })
                } else {
                    gastosFiltradosPorTexto.sortedWith(compareBy<Gasto> { it.monto }.thenByDescending { it.fecha })
                }
            }
            CriterioOrden.CATEGORIA -> {
                if (ordenDescendente) {
                    gastosFiltradosPorTexto.sortedWith(compareByDescending<Gasto> { it.categoria.lowercase() }.thenByDescending { it.fecha })
                } else {
                    gastosFiltradosPorTexto.sortedWith(compareBy<Gasto> { it.categoria.lowercase() }.thenByDescending { it.fecha })
                }
            }
        }
    }

    // Totales calculados según el mes activo para la tarjeta superior
    val ingresosParaResumen = remember(gastosDelMes, mesSeleccionado, totalIngresos) {
        if (mesSeleccionado == "TODOS") totalIngresos else gastosDelMes.filter { it.esIngreso }.sumOf { it.monto }
    }
    val gastosParaResumen = remember(gastosDelMes, mesSeleccionado, totalGastado) {
        if (mesSeleccionado == "TODOS") totalGastado else gastosDelMes.filter { !it.esIngreso }.sumOf { it.monto }
    }
    val nominasParaResumen = remember(gastosDelMes, mesSeleccionado, totalNominas) {
        if (mesSeleccionado == "TODOS") totalNominas else gastosDelMes.filter { it.esNomina }.sumOf { it.monto }
    }
    val cantidadNominasParaResumen = remember(gastosDelMes, mesSeleccionado, cantidadNominas) {
        if (mesSeleccionado == "TODOS") cantidadNominas else gastosDelMes.count { it.esNomina }
    }
    val ahorroParaResumen = remember(gastosDelMes) {
        gastosDelMes.filter { !it.esIngreso && it.esAhorro }.sumOf { it.monto }
    }
    val ingresosNoNominaParaResumen = remember(gastosDelMes) {
        gastosDelMes.filter { it.esIngreso && !it.esNomina }.sumOf { it.monto }
    }
    val gastoNetoParaResumen = remember(gastosParaResumen, ahorroParaResumen, ingresosNoNominaParaResumen) {
        (gastosParaResumen - ahorroParaResumen) - ingresosNoNominaParaResumen
    }
    val textoPeriodoFecha = remember(mesSeleccionado, resumenPorMeses) {
        if (mesSeleccionado == "TODOS") {
            "Todos los meses"
        } else {
            val mes = resumenPorMeses.firstOrNull { it.mesKey == mesSeleccionado }
            if (mes != null) {
                mes.mesDisplay
            } else if (mesSeleccionado.contains("-")) {
                val parts = mesSeleccionado.split("-")
                val y = parts.getOrNull(0)?.toIntOrNull()
                val m = parts.getOrNull(1)?.toIntOrNull()
                if (y != null && m != null) {
                    "${FiltroMesAnioHelper.nombreMes(m)} $y"
                } else {
                    mesSeleccionado
                }
            } else {
                mesSeleccionado
            }
        }
    }

    val limites = remember(resumenPorMeses) {
        FiltroMesAnioHelper.obtenerLimites(resumenPorMeses.map { it.mesKey })
    }
    val minYear = limites?.first?.first ?: 2024
    val minMonth = limites?.first?.second ?: 1
    val maxYear = limites?.second?.first ?: 2026
    val maxMonth = limites?.second?.second ?: 12

    val isTodos = mesSeleccionado == "TODOS"
    val (currentYear, currentMonth) = remember(mesSeleccionado, maxYear, maxMonth) {
        if (!isTodos && mesSeleccionado.contains("-")) {
            val parts = mesSeleccionado.split("-")
            val y = parts.getOrNull(0)?.toIntOrNull() ?: maxYear
            val m = parts.getOrNull(1)?.toIntOrNull() ?: maxMonth
            Pair(y, m)
        } else {
            Pair(maxYear, maxMonth)
        }
    }

    val canDecMonth = if (isTodos) {
        limites != null
    } else {
        FiltroMesAnioHelper.puedeRetrocederMes(currentYear, currentMonth, minYear, minMonth)
    }

    val canIncMonth = if (isTodos) {
        false
    } else {
        FiltroMesAnioHelper.puedeAvanzarMes(currentYear, currentMonth, maxYear, maxMonth)
    }

    val onAnterior = {
        if (isTodos) {
            mesSeleccionado = FiltroMesAnioHelper.formatoMesKey(maxYear, maxMonth)
        } else {
            val (y, m) = FiltroMesAnioHelper.anteriorMes(currentYear, currentMonth, minYear, minMonth)
            mesSeleccionado = FiltroMesAnioHelper.formatoMesKey(y, m)
        }
    }

    val onSiguiente = {
        if (!isTodos) {
            val (y, m) = FiltroMesAnioHelper.siguienteMes(currentYear, currentMonth, maxYear, maxMonth)
            mesSeleccionado = FiltroMesAnioHelper.formatoMesKey(y, m)
        }
    }

    LaunchedEffect(mensajeConfirmacion) {
        mensajeConfirmacion?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.limpiarMensajeConfirmacion()
        }
    }

    // Selector de archivos del sistema para importar CSV
    val csvPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.validarCsv(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(48.dp)
                        .padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "App Gastos",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    // Botón de configuración
                    IconButton(
                        onClick = { showConfigCategoriasDialog = true },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configuración",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Botón para vaciar / reiniciar base de datos si hay datos antiguos
                    if (gastos.isNotEmpty()) {
                        IconButton(
                            onClick = { showDeleteAllDialog = true },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Borrar todos los movimientos",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            csvPickerLauncher.launch(csvMimeTypes)
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .padding(end = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = "Importar CSV",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Importar CSV",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Añadir movimiento")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 10.dp, end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Banner informativo cuando el modo enmascarar está activo
            if (enmascararActivado && factorEnmascaramiento != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Modo enmascarado activo",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            TextButton(
                                onClick = { viewModel.toggleEnmascarar(false) },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text("Desactivar", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Tarjeta de Resumen Financiero con filtro integrado de mes/año y navegación
            item {
                ResumenFinancieroCard(
                    titulo = textoPeriodoFecha,
                    totalIngresos = ingresosParaResumen,
                    totalGastado = gastosParaResumen,
                    totalNominas = nominasParaResumen,
                    cantidadNominas = cantidadNominasParaResumen,
                    totalAhorro = ahorroParaResumen,
                    gastoNeto = gastoNetoParaResumen,
                    ingresosNoNomina = ingresosNoNominaParaResumen,
                    canDecrement = canDecMonth,
                    canIncrement = canIncMonth,
                    onAnterior = onAnterior,
                    onSiguiente = onSiguiente,
                    onFechaClick = { showSeleccionarMesDialog = true },
                    onAhorroClick = { showGraficoAhorroDialog = true },
                    onNominasClick = { showGraficoNominasDialog = true },
                    onGastoNetoClick = {
                        graficoGastosMensualesFiltrado = false
                        showGraficoGastosMensualesDialog = true
                    }
                )
            }

            // Cabecera de la sección de movimientos
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Movimientos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        val tieneAhorros = remember(gastos) { gastos.any { !it.esIngreso && it.esAhorro } }
                        val tieneNominas = remember(gastos) { gastos.any { it.esNomina } }
                        val tieneGastos = remember(gastos) { Gasto.filtrarGastosSinIngresoAContinuacion(gastos).isNotEmpty() }
                        if (gastosDelMes.isNotEmpty() || (filtroTipo == "AHORRO" && tieneAhorros) || (filtroTipo == "NOMINAS" && tieneNominas) || (filtroTipo == "GASTOS" && tieneGastos)) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Pastilla con el valor de la suma de gastos mostrados (solo si hay búsqueda o filtro activo)
                                if (filtroTipo == "GASTOS" && gastosDelMes.isNotEmpty() && (filtroCategoria != null || textoBusqueda.isNotBlank())) {
                                    val currencyFormatSuma = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }
                                    val resumenSumaVisible = remember(gastosFiltrados, gastos) {
                                        calcularSumaGastos(gastosFiltrados, gastos)
                                    }
                                    val valorSumaVisible = if (resumenSumaVisible.totalDescuentoBizums > 0.0) {
                                        resumenSumaVisible.totalNeto
                                    } else {
                                        resumenSumaVisible.totalGastos
                                    }
                                    Surface(
                                        onClick = { showSumaGastosDialog = true },
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 9.dp)
                                        ) {
                                            Text(
                                                text = currencyFormatSuma.format(valorSumaVisible),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.error,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                // Botón pequeño de lupa para buscar por texto
                                if (gastosDelMes.isNotEmpty()) {
                                    val busquedaActiva = mostrarBuscador || textoBusqueda.isNotBlank()
                                    Surface(
                                        onClick = {
                                            if (mostrarBuscador) {
                                                mostrarBuscador = false
                                                textoBusqueda = ""
                                            } else {
                                                mostrarBuscador = true
                                            }
                                        },
                                        shape = CircleShape,
                                        color = if (busquedaActiva) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.secondaryContainer,
                                        border = if (busquedaActiva) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = "Buscar movimientos",
                                                tint = if (busquedaActiva) MaterialTheme.colorScheme.primary
                                                       else MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    }
                                }

                                // Botón de gráfico temporal en la pestaña de Nóminas (junto a la lupa)
                                if (filtroTipo == "NOMINAS" && tieneNominas) {
                                    FilledTonalButton(
                                        onClick = { showGraficoNominasDialog = true },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = Color(0xFF10B981).copy(alpha = 0.16f),
                                            contentColor = Color(0xFF047857)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ShowChart,
                                            contentDescription = "Gráfico temporal de nóminas",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Gráfico",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                // Botón de gráfico temporal en la pestaña de Ahorro (junto a la lupa)
                                if (filtroTipo == "AHORRO" && tieneAhorros) {
                                    FilledTonalButton(
                                        onClick = { showGraficoAhorroDialog = true },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = Color(0xFF0D9488).copy(alpha = 0.16f),
                                            contentColor = Color(0xFF0F766E)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ShowChart,
                                            contentDescription = "Gráfico temporal de ahorro",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Gráfico",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                if (filtroTipo == "GASTOS" && gastosDelMes.isNotEmpty()) {
                                    val conteoPorCategoria = remember(gastosFiltradosPorTipo) {
                                        gastosFiltradosPorTipo.groupingBy { it.categoria.lowercase() }.eachCount()
                                    }
                                    // Botón pequeño de filtro por categoría de gasto (a la izquierda de "Gráfico")
                                    Box {
                                        val catActiva = filtroCategoria
                                        val iconoActivoId = catActiva?.let { iconosGasto[it] }
                                        val colorActivo = catActiva?.let { colorCategoria(it, esIngreso = false) }

                                        Surface(
                                            onClick = { expandedFiltroCategoria = true },
                                            shape = CircleShape,
                                            color = if (colorActivo != null) colorActivo.copy(alpha = 0.16f)
                                                    else MaterialTheme.colorScheme.secondaryContainer,
                                            border = if (colorActivo != null) BorderStroke(1.5.dp, colorActivo) else null,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (catActiva != null && colorActivo != null) {
                                                    Icon(
                                                        imageVector = iconoCategoria(catActiva, esIngreso = false, iconoPersonalizadoId = iconoActivoId),
                                                        contentDescription = "Filtro categoría: $catActiva",
                                                        tint = colorActivo,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Default.FilterList,
                                                        contentDescription = "Filtrar por categoría",
                                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = expandedFiltroCategoria,
                                            onDismissRequest = { expandedFiltroCategoria = false },
                                            modifier = Modifier
                                                .widthIn(min = 280.dp)
                                                .heightIn(max = 560.dp)
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = "Todas las categorías (${gastosFiltradosPorTipo.size})",
                                                        fontSize = 16.sp,
                                                        fontWeight = if (filtroCategoria == null) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.FilterList,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                },
                                                trailingIcon = if (filtroCategoria == null) {
                                                    {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                } else null,
                                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                                onClick = {
                                                    filtroCategoria = null
                                                    expandedFiltroCategoria = false
                                                }
                                            )
                                            HorizontalDivider()
                                            categoriasParaFiltro.forEach { cat ->
                                                val count = conteoPorCategoria[cat.lowercase()] ?: 0
                                                val iconoId = iconosGasto[cat]
                                                val isSelected = filtroCategoria?.equals(cat, ignoreCase = true) == true

                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = "$cat ($count)",
                                                            fontSize = 16.sp,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                        )
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = iconoCategoria(cat, esIngreso = false, iconoPersonalizadoId = iconoId),
                                                            contentDescription = null,
                                                            tint = colorCategoria(cat, esIngreso = false),
                                                            modifier = Modifier.size(24.dp)
                                                        )
                                                    },
                                                    trailingIcon = if (isSelected) {
                                                        {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    } else null,
                                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                                    onClick = {
                                                        filtroCategoria = cat
                                                        expandedFiltroCategoria = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                if (filtroTipo == "GASTOS" && tieneGastos) {
                                    // Botón circular para abrir el diagrama de barras temporal de "Gastos por Mes"
                                    val hayFiltroOBusquedaGastos = filtroCategoria != null || textoBusqueda.isNotBlank()
                                    val colorBotonBarras = filtroCategoria?.let { colorCategoria(it, esIngreso = false) }
                                    Surface(
                                        onClick = {
                                            graficoGastosMensualesFiltrado = hayFiltroOBusquedaGastos
                                            showGraficoGastosMensualesDialog = true
                                        },
                                        shape = CircleShape,
                                        color = colorBotonBarras?.copy(alpha = 0.16f)
                                            ?: MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                                        border = if (hayFiltroOBusquedaGastos) {
                                            BorderStroke(1.2.dp, colorBotonBarras ?: MaterialTheme.colorScheme.error)
                                        } else null,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.BarChart,
                                                contentDescription = "Gastos por mes",
                                                tint = colorBotonBarras ?: MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    FilledTonalButton(
                                        onClick = { showDiagramaCategoriasDialog = true },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PieChart,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Gráfico",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Campo de búsqueda desplegable al pulsar la lupa
                    AnimatedVisibility(
                        visible = mostrarBuscador,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        OutlinedTextField(
                            value = textoBusqueda,
                            onValueChange = { textoBusqueda = it },
                            placeholder = {
                                Text(
                                    text = "Buscar por concepto, descripción o categoría...",
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        if (textoBusqueda.isNotEmpty()) {
                                            textoBusqueda = ""
                                        } else {
                                            mostrarBuscador = false
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = if (textoBusqueda.isNotEmpty()) "Limpiar búsqueda" else "Cerrar buscador",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(buscadorFocusRequester)
                        )
                    }
                }
            }

            // Filtros rápidos por Tipo (Gastos / Todos / Ingresos / Nóminas / Ahorro)
            if (gastosDelMes.isNotEmpty()) {
                item {
                    val numIngresos = remember(gastosDelMes) { gastosDelMes.count { it.esIngreso } }
                    val numGastos = remember(gastosDelMes) { Gasto.filtrarGastosSinIngresoAContinuacion(gastosDelMes).size }
                    val numNominas = remember(gastosDelMes) { gastosDelMes.count { it.esNomina } }
                    val numAhorro = remember(gastosDelMes) { gastosDelMes.count { it.esAhorro } }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filtroTipo == "GASTOS",
                            onClick = {
                                if (filtroTipo == "GASTOS") {
                                    showSumaGastosDialog = true
                                } else {
                                    filtroTipo = "GASTOS"
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Gastos ($numGastos)", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = filtroTipo == "TODOS",
                            onClick = { filtroTipo = "TODOS" },
                            label = { Text("Todos (${gastosDelMes.size})", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = filtroTipo == "INGRESOS",
                            onClick = { filtroTipo = "INGRESOS" },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Ingresos ($numIngresos)", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = filtroTipo == "NOMINAS",
                            onClick = { filtroTipo = "NOMINAS" },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = Color(0xFF047857),
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF10B981).copy(alpha = 0.2f),
                                selectedLabelColor = Color(0xFF047857)
                            ),
                            label = { Text("Nóminas ($numNominas)", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = filtroTipo == "AHORRO",
                            onClick = { filtroTipo = "AHORRO" },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Savings,
                                    contentDescription = null,
                                    tint = Color(0xFF0D9488),
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF0D9488).copy(alpha = 0.2f),
                                selectedLabelColor = Color(0xFF0F766E)
                            ),
                            label = { Text("Ahorro ($numAhorro)", fontSize = 12.sp) }
                        )
                    }
                }

                // Opciones de ordenación (Fecha [por defecto], Cantidad, Categoría)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ordenar por:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FilterChip(
                            selected = criterioOrden == CriterioOrden.FECHA,
                            onClick = {
                                if (criterioOrden == CriterioOrden.FECHA) {
                                    ordenDescendente = !ordenDescendente
                                } else {
                                    criterioOrden = CriterioOrden.FECHA
                                    ordenDescendente = true
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            trailingIcon = if (criterioOrden == CriterioOrden.FECHA) {
                                {
                                    Icon(
                                        imageVector = if (ordenDescendente) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else null,
                            label = { Text("Fecha", fontSize = 12.sp) }
                        )

                        FilterChip(
                            selected = criterioOrden == CriterioOrden.CANTIDAD,
                            onClick = {
                                if (criterioOrden == CriterioOrden.CANTIDAD) {
                                    ordenDescendente = !ordenDescendente
                                } else {
                                    criterioOrden = CriterioOrden.CANTIDAD
                                    ordenDescendente = true
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            trailingIcon = if (criterioOrden == CriterioOrden.CANTIDAD) {
                                {
                                    Icon(
                                        imageVector = if (ordenDescendente) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else null,
                            label = { Text("Cantidad", fontSize = 12.sp) }
                        )

                        FilterChip(
                            selected = criterioOrden == CriterioOrden.CATEGORIA,
                            onClick = {
                                if (criterioOrden == CriterioOrden.CATEGORIA) {
                                    ordenDescendente = !ordenDescendente
                                } else {
                                    criterioOrden = CriterioOrden.CATEGORIA
                                    ordenDescendente = false
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Category,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            trailingIcon = if (criterioOrden == CriterioOrden.CATEGORIA) {
                                {
                                    Icon(
                                        imageVector = if (ordenDescendente) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else null,
                            label = { Text("Categoría", fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Vista vacía o Contenido
            if (gastos.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = "No hay movimientos registrados",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = "Pulsa 'Importar CSV' para cargar tu extracto bancario",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            } else if (gastosFiltrados.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (filtroTipo == "NOMINAS") Icons.Default.Payments else Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = when {
                                    textoBusqueda.isNotBlank() -> "No hay movimientos que coincidan con \"${textoBusqueda.trim()}\""
                                    filtroCategoria != null -> "No hay movimientos en \"$filtroCategoria\" para este periodo"
                                    filtroTipo == "NOMINAS" -> "No hay ninguna nómina para este periodo"
                                    else -> "No hay movimientos para este filtro"
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.outline,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (textoBusqueda.isNotBlank()) {
                                    TextButton(onClick = { textoBusqueda = "" }) {
                                        Text("Limpiar búsqueda")
                                    }
                                }
                                if (filtroCategoria != null) {
                                    TextButton(onClick = { filtroCategoria = null }) {
                                        Text("Todas las categorías")
                                    }
                                }
                                if (filtroTipo != "TODOS") {
                                    TextButton(onClick = { filtroTipo = "TODOS" }) {
                                        Text("Ver todos los tipos")
                                    }
                                }
                                if (mesSeleccionado != "TODOS") {
                                    TextButton(onClick = { mesSeleccionado = "TODOS" }) {
                                        Text("Ver todos los meses")
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                items(gastosFiltrados, key = { it.id }) { gasto ->
                    GastoItemCard(
                        gasto = gasto,
                        todosLosMovimientos = gastos,
                        iconoPersonalizadoId = if (gasto.esIngreso) iconosIngreso[gasto.categoria] else iconosGasto[gasto.categoria],
                        onClick = { gastoParaModificarCategoria = gasto }
                    )
                }
            }
        }
    }

    // Diálogo para confirmar borrado de toda la BD
    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Vaciar Base de Datos") },
            text = { Text("¿Deseas eliminar todos los movimientos guardados para volver a importar el archivo CSV limpio?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.borrarTodosLosGastos()
                        showDeleteAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Borrar Todo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo de carga mientras se analiza el archivo CSV
    if (isValidating) {
        Dialog(onDismissRequest = {}) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    Text("Comprobando extracto bancario CSV...")
                }
            }
        }
    }

    // Diálogo de resultado y guardado de CSV
    validationResult?.let { resultado ->
        ValidacionCsvDialog(
            resultado = resultado,
            onDismiss = { viewModel.limpiarResultadoValidacion() },
            onGuardar = { gastosParaGuardar, omitidos ->
                viewModel.guardarGastosImportados(gastosParaGuardar, omitidos)
            }
        )
    }

    // Diálogo para nuevo movimiento manual (Gasto o Ingreso)
    if (showDialog) {
        NuevoGastoDialog(
            categoriasGasto = categoriasGasto,
            categoriasIngreso = categoriasIngreso,
            onDismiss = { showDialog = false },
            onGuardar = { concepto, monto, categoria, tipo, descripcion ->
                viewModel.agregarGasto(concepto, monto, categoria, tipo, descripcion)
                showDialog = false
            }
        )
    }

    // Diálogo de configuración de categorías
    if (showConfigCategoriasDialog) {
        ConfiguracionCategoriasDialog(
            viewModel = viewModel,
            onDismiss = { showConfigCategoriasDialog = false }
        )
    }

    // Diálogo para modificar la categoría, descripción o eliminar un movimiento al hacer clic sobre él
    gastoParaModificarCategoria?.let { gastoAModificar ->
        ModificarCategoriaDialog(
            gasto = gastoAModificar,
            categorias = if (gastoAModificar.esIngreso) categoriasIngreso else categoriasGasto,
            todosLosMovimientos = gastos,
            iconosMap = if (gastoAModificar.esIngreso) iconosIngreso else iconosGasto,
            onGuardar = { nuevaCategoria, nuevaDescripcion, nuevaNota, nuevosBizums ->
                viewModel.actualizarGasto(gastoAModificar.id, nuevaCategoria, nuevaDescripcion, nuevosBizums, nuevaNota)
                gastoParaModificarCategoria = null
            },
            onDelete = {
                viewModel.eliminarGasto(gastoAModificar.id)
                gastoParaModificarCategoria = null
            },
            onDismiss = { gastoParaModificarCategoria = null }
        )
    }

    // Diálogo para seleccionar mes o quitar filtro de periodo
    if (showSeleccionarMesDialog) {
        SeleccionarMesDialog(
            mesSeleccionado = mesSeleccionado,
            resumenPorMeses = resumenPorMeses,
            onSeleccionarMes = { nuevoMes ->
                mesSeleccionado = nuevoMes
            },
            onDismiss = { showSeleccionarMesDialog = false }
        )
    }

    // Diálogo para mostrar diagrama desglosando gastos agrupados por categorías
    if (showDiagramaCategoriasDialog) {
        DiagramaCategoriasDialog(
            gastos = gastosFiltradosPorTipo,
            todosLosMovimientos = gastos,
            movimientosDelPeriodo = gastosDelMes,
            periodoTexto = textoPeriodoFecha,
            mesSeleccionadoInicial = mesSeleccionado,
            resumenPorMeses = resumenPorMeses,
            iconosMap = iconosGasto,
            onSeleccionarMes = { nuevoMes -> mesSeleccionado = nuevoMes },
            onFechaClick = { showSeleccionarMesDialog = true },
            canDecrement = canDecMonth,
            canIncrement = canIncMonth,
            onAnterior = onAnterior,
            onSiguiente = onSiguiente,
            onCategoriaClick = { categoriaSeleccionada, mesKeySeleccionado ->
                mesSeleccionado = mesKeySeleccionado
                filtroTipo = "GASTOS"
                filtroCategoria = categoriaSeleccionada
                textoBusqueda = ""
                mostrarBuscador = false
                showDiagramaCategoriasDialog = false
            },
            onDismiss = { showDiagramaCategoriasDialog = false }
        )
    }

    // Diálogo independiente para el diagrama de barras temporal de "Gastos por Mes"
    if (showGraficoGastosMensualesDialog) {
        GraficoBarrasGastosMensualesDialog(
            todosLosMovimientos = gastos,
            mesInicialKey = mesSeleccionado,
            categoriaFiltro = if (graficoGastosMensualesFiltrado) filtroCategoria else null,
            textoBusqueda = if (graficoGastosMensualesFiltrado) textoBusqueda.trim() else "",
            onVerCategoriasMes = { mesKeyElegido ->
                mesSeleccionado = mesKeyElegido
                showGraficoGastosMensualesDialog = false
                showDiagramaCategoriasDialog = true
            },
            onDismiss = { showGraficoGastosMensualesDialog = false }
        )
    }

    // Diálogo para mostrar gráfico temporal con la evolución del ahorro
    if (showGraficoAhorroDialog) {
        GraficoTemporalAhorroDialog(
            todosLosMovimientos = gastos,
            onDismiss = { showGraficoAhorroDialog = false }
        )
    }

    // Diálogo para mostrar gráfico temporal con la evolución de las nóminas
    if (showGraficoNominasDialog) {
        GraficoTemporalNominasDialog(
            todosLosMovimientos = gastos,
            onDismiss = { showGraficoNominasDialog = false }
        )
    }

    // Diálogo emergente con la suma de los gastos mostrados (tras aplicar filtros y búsqueda)
    if (showSumaGastosDialog) {
        SumaGastosDialog(
            gastos = gastosFiltrados,
            todosLosMovimientos = gastos,
            movimientosDelPeriodo = gastosDelMes,
            periodoTexto = textoPeriodoFecha,
            categoriaFiltro = filtroCategoria,
            textoBusqueda = textoBusqueda.trim(),
            onDismiss = { showSumaGastosDialog = false }
        )
    }
}

/**
 * Tarjeta de Resumen Financiero con Ingresos, Ahorro, Total Nóminas y Gasto Neto
 */
@Composable
fun ResumenFinancieroCard(
    titulo: String = "Resumen General",
    totalIngresos: Double,
    totalGastado: Double,
    totalNominas: Double = 0.0,
    cantidadNominas: Int = 0,
    totalAhorro: Double = 0.0,
    gastoNeto: Double = totalGastado,
    ingresosNoNomina: Double = 0.0,
    canDecrement: Boolean = false,
    canIncrement: Boolean = false,
    onAnterior: () -> Unit = {},
    onSiguiente: () -> Unit = {},
    onFechaClick: () -> Unit = {},
    onAhorroClick: (() -> Unit)? = null,
    onNominasClick: (() -> Unit)? = null,
    onGastoNetoClick: (() -> Unit)? = null
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }
    var showCalculoGastoNeto by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Cabecera interactiva con filtro de fecha: botón anterior, selector y botón siguiente
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onAnterior,
                    enabled = canDecrement,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = if (canDecrement) 0.7f else 0.25f),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = if (canDecrement) 0.12f else 0.05f)
                    ),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Periodo anterior",
                            tint = if (canDecrement) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        onClick = onFechaClick,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = titulo,
                                style = MaterialTheme.typography.titleSmall,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.15.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Cambiar mes o ver todos",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Surface(
                    onClick = onSiguiente,
                    enabled = canIncrement,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = if (canIncrement) 0.7f else 0.25f),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = if (canIncrement) 0.12f else 0.05f)
                    ),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Periodo siguiente",
                            tint = if (canIncrement) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))

            // Fila 1: Porcentaje de Ahorro (Ahorro / Nóminas) y Total Ahorro
            val porcentajeAhorro = remember(totalAhorro, totalNominas) {
                calcularPorcentajeAhorroSobreNominas(totalAhorro, totalNominas)
            }
            val textoPorcentajeAhorro = remember(porcentajeAhorro) {
                porcentajeAhorro?.let { String.format(Locale.getDefault(), "%.1f%%", it) } ?: "—"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricaResumenItem(
                    label = "% Ahorro",
                    valor = textoPorcentajeAhorro,
                    icono = Icons.Default.Percent,
                    colorIcono = Color(0xFF0D9488),
                    fondoIcono = Color(0xFF0D9488).copy(alpha = 0.18f),
                    colorValor = if (porcentajeAhorro != null) Color(0xFF0D9488) else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.weight(1f)
                )

                MetricaResumenItem(
                    label = "Ahorro",
                    valor = "+${currencyFormat.format(totalAhorro)}",
                    icono = Icons.Default.Savings,
                    colorIcono = Color(0xFF0D9488),
                    fondoIcono = Color(0xFF0D9488).copy(alpha = 0.18f),
                    colorValor = Color(0xFF0D9488),
                    modifier = Modifier.weight(1f),
                    onClick = onAhorroClick
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))

            // Fila 2: Total Nóminas y Gasto Neto (con el mismo formato que Ingresos y Gastos)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricaResumenItem(
                    label = "Total Nóminas",
                    valor = "+${currencyFormat.format(totalNominas)}",
                    icono = Icons.Default.Payments,
                    colorIcono = Color(0xFF047857),
                    fondoIcono = Color(0xFF10B981).copy(alpha = 0.2f),
                    colorValor = Color(0xFF047857),
                    modifier = Modifier.weight(1f),
                    onClick = onNominasClick
                )

                MetricaResumenItem(
                    label = "Gasto Neto",
                    valor = if (gastoNeto >= 0) "-${currencyFormat.format(gastoNeto)}" else "+${currencyFormat.format(kotlin.math.abs(gastoNeto))}",
                    icono = Icons.AutoMirrored.Filled.ReceiptLong,
                    colorIcono = if (gastoNeto >= 0) MaterialTheme.colorScheme.error else Color(0xFF047857),
                    fondoIcono = if (gastoNeto >= 0) MaterialTheme.colorScheme.error.copy(alpha = 0.15f) else Color(0xFF10B981).copy(alpha = 0.2f),
                    colorValor = if (gastoNeto >= 0) MaterialTheme.colorScheme.error else Color(0xFF047857),
                    modifier = Modifier.weight(1f),
                    onInfoClick = { showCalculoGastoNeto = !showCalculoGastoNeto },
                    onClick = onGastoNetoClick
                )
            }

            AnimatedVisibility(
                visible = showCalculoGastoNeto,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Cálculo del Gasto Neto",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable { showCalculoGastoNeto = false },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        FilaCalculo(
                            concepto = "Gastos Totales",
                            monto = currencyFormat.format(totalGastado),
                            colorMonto = MaterialTheme.colorScheme.error
                        )

                        FilaCalculo(
                            concepto = "(-) Ahorro apartado",
                            monto = "-${currencyFormat.format(totalAhorro)}",
                            colorMonto = Color(0xFF0D9488)
                        )

                        FilaCalculo(
                            concepto = "(-) Otros ingresos (no nóminas)",
                            monto = "-${currencyFormat.format(ingresosNoNomina)}",
                            colorMonto = Color(0xFF047857)
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        FilaCalculo(
                            concepto = "(=) Gasto Neto",
                            monto = if (gastoNeto >= 0) currencyFormat.format(gastoNeto) else "+${currencyFormat.format(kotlin.math.abs(gastoNeto))} (a favor)",
                            colorMonto = if (gastoNeto >= 0) MaterialTheme.colorScheme.error else Color(0xFF047857),
                            esNegrita = true
                        )

                        Text(
                            text = "Nota: Las nóminas (+${currencyFormat.format(totalNominas)}) no se restan del gasto neto. Se descuentan únicamente el ahorro y los ingresos secundarios (bizums, devoluciones) para reflejar el consumo real.",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 14.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaCalculo(
    concepto: String,
    monto: String,
    colorMonto: Color,
    esNegrita: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = concepto,
            style = if (esNegrita) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
            fontWeight = if (esNegrita) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = monto,
            style = if (esNegrita) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
            fontWeight = if (esNegrita) FontWeight.Bold else FontWeight.Normal,
            color = colorMonto
        )
    }
}

@Composable
private fun MetricaResumenItem(
    label: String,
    valor: String,
    icono: ImageVector,
    colorIcono: Color,
    fondoIcono: Color,
    colorValor: Color,
    modifier: Modifier = Modifier,
    onInfoClick: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(fondoIcono),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = label,
                tint = colorIcono,
                modifier = Modifier.size(20.dp)
            )
        }
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (onInfoClick != null) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .clickable { onInfoClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Información del cálculo de $label",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Text(
                text = valor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorValor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Diálogo para seleccionar un mes concreto o quitar el filtro y ver todos los meses.
 */
@Composable
fun SeleccionarMesDialog(
    mesSeleccionado: String,
    resumenPorMeses: List<ResumenMes>,
    onSeleccionarMes: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }
    val limites = remember(resumenPorMeses) {
        FiltroMesAnioHelper.obtenerLimites(resumenPorMeses.map { it.mesKey })
    }

    val minYear = limites?.first?.first ?: 2024
    val minMonth = limites?.first?.second ?: 1
    val maxYear = limites?.second?.first ?: 2026
    val maxMonth = limites?.second?.second ?: 12

    val isTodos = mesSeleccionado == "TODOS"
    val yearInicial = remember(mesSeleccionado, maxYear) {
        if (!isTodos && mesSeleccionado.contains("-")) {
            mesSeleccionado.split("-")[0].toIntOrNull()?.coerceIn(minYear, maxYear) ?: maxYear
        } else {
            maxYear
        }
    }
    var dialogYear by remember { mutableStateOf(yearInicial) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Seleccionar Periodo",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Opción para quitar el filtro y dejar todos los meses
                Surface(
                    onClick = {
                        onSeleccionarMes("TODOS")
                        onDismiss()
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isTodos) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        if (isTodos) 1.5.dp else 1.dp,
                        if (isTodos) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = if (isTodos) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Todos los meses",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isTodos) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (isTodos) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Seleccionado",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Selector de año con flechas anterior / siguiente
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val canDecYear = dialogYear > minYear
                    val canIncYear = dialogYear < maxYear

                    IconButton(
                        onClick = { if (canDecYear) dialogYear-- },
                        enabled = canDecYear,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Año anterior",
                            tint = if (canDecYear) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "$dialogYear",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    IconButton(
                        onClick = { if (canIncYear) dialogYear++ },
                        enabled = canIncYear,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Año siguiente",
                            tint = if (canIncYear) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gasto neto por mes:",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                // Cuadrícula interactiva de los 12 meses
                val mesesValidos = FiltroMesAnioHelper.rangoMesesParaAno(dialogYear, minYear, minMonth, maxYear, maxMonth)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (fila in 0..3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (col in 0..2) {
                                val m = fila * 3 + col + 1 // 1..12
                                val mesKey = FiltroMesAnioHelper.formatoMesKey(dialogYear, m)
                                val isValido = m in mesesValidos
                                val isSelected = !isTodos && mesSeleccionado == mesKey
                                val resumen = resumenPorMeses.firstOrNull { it.mesKey == mesKey }

                                Surface(
                                    onClick = {
                                        if (isValido) {
                                            onSeleccionarMes(mesKey)
                                            onDismiss()
                                        }
                                    },
                                    enabled = isValido,
                                    shape = RoundedCornerShape(8.dp),
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isValido -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                                    },
                                    border = BorderStroke(
                                        if (isSelected) 1.5.dp else 0.5.dp,
                                        when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isValido -> MaterialTheme.colorScheme.outlineVariant
                                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                        }
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = FiltroMesAnioHelper.nombreMes(m),
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                isValido -> MaterialTheme.colorScheme.onSurface
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (resumen != null) {
                                            val neto = resumen.gastoNeto
                                            val textoNeto = if (neto >= 0) "-${currencyFormat.format(neto)}" else "+${currencyFormat.format(kotlin.math.abs(neto))}"
                                            val colorNeto = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                                neto >= 0 -> MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
                                                else -> Color(0xFF047857)
                                            }
                                            Text(
                                                text = textoNeto,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colorNeto,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        } else if (isValido) {
                                            Text(
                                                text = "0 €",
                                                fontSize = 9.5.sp,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                                maxLines = 1
                                            )
                                        } else {
                                            Text(
                                                text = "—",
                                                fontSize = 9.5.sp,
                                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}

fun colorCategoria(categoria: String, esIngreso: Boolean = false): Color {
    val cat = categoria.lowercase()
    if (cat.contains("ahorro") || cat.contains("hucha")) return Color(0xFF0D9488) // Teal / Verde azulado característico de Ahorro
    if (cat.contains("gasolin") || cat.contains("combustible") || cat.contains("diesel") || cat.contains("gasoil")) return Color(0xFFEA580C)
    if (cat.contains("restauran") || cat.contains("bar") || cat.contains("cafeter") || cat.contains("cenas") || cat.contains("comidas fuera")) return Color(0xFFE11D48)
    if (cat.contains("internet") || cat.contains("fibra") || cat.contains("wifi")) return Color(0xFF2563EB)
    if (cat.contains("regalo")) return Color(0xFFEC4899)
    if (cat.contains("ropa") || cat.contains("vestir") || cat.contains("moda") || cat.contains("calzado") || cat.contains("zapato")) return Color(0xFFC026D3)
    if (cat.contains("donacion") || cat.contains("donación") || cat.contains("donativo") || cat.contains("ong")) return Color(0xFF14B8A6)
    if (cat.contains("aliment") || cat.contains("comida") || cat.contains("supermerc")) return Color(0xFFE53935)
    if (cat.contains("taxi")) return Color(0xFFEAB308)
    if (cat.contains("parking") || cat.contains("aparcam")) return Color(0xFF1D4ED8)
    if (cat.contains("peluquer") || cat.contains("barber")) return Color(0xFF8B5CF6)
    if (cat.contains("bebe") || cat.contains("bebé")) return Color(0xFFF472B6)
    if (cat.contains("planta") || cat.contains("jardin")) return Color(0xFF16A34A)
    if (cat.contains("mueble")) return Color(0xFFB45309)
    if (cat.contains("interes") || cat.contains("interés")) return Color(0xFF0D9488)
    if (cat.contains("movil") || cat.contains("móvil")) return Color(0xFF3B82F6)
    if (cat.contains("transporte")) return Color(0xFF0284C7)
    if (cat.contains("ocio")) return Color(0xFF8B5CF6)
    if (cat.contains("hogar")) return Color(0xFFF59E0B)
    if (esIngreso) return Color(0xFF047857)
    return Color(0xFF6B7280)
}

@Composable
fun ValidacionCsvDialog(
    resultado: CsvValidationResult,
    onDismiss: () -> Unit,
    onGuardar: (List<Gasto>, Int) -> Unit
) {
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (resultado.isValid) Icons.Default.CheckCircle else Icons.Default.Error,
                    contentDescription = null,
                    tint = if (resultado.isValid) Color(0xFF10B981) else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = if (resultado.isValid) "Formato Válido" else "Formato Incorrecto",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Info del archivo y cuenta
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Archivo: ${resultado.fileName}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        if (resultado.iban != null) {
                            Text(
                                text = "IBAN: ${resultado.iban}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (resultado.saldoDisponible != null) {
                            Text(
                                text = "Saldo extracto: ${resultado.saldoDisponible}",
                                fontSize = 12.sp
                            )
                        }
                        if (resultado.periodo != null) {
                            Text(
                                text = "Periodo: ${resultado.periodo}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                        val ingresosDetectados = resultado.parsedGastos.count { it.esIngreso }
                        val gastosDetectados = resultado.parsedGastos.count { !it.esIngreso }
                        Text(
                            text = "Total en archivo: ${resultado.totalTransactions} ($ingresosDetectados ingresos, $gastosDetectados gastos)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )

                        // Desglose de nuevos vs duplicados
                        if (resultado.isValid) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = Color(0xFF10B981).copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "🟢 ${resultado.newGastos.size} nuevos",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF047857),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (resultado.duplicateGastos.isNotEmpty()) {
                                    Surface(
                                        color = Color(0xFFF59E0B).copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "🟡 ${resultado.duplicateGastos.size} ya existen",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFB45309),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Verificación de cabeceras
                Text(
                    text = "Comprobación de Cabeceras:",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val header1Ok = resultado.accountHeaders.any { it.contains("iban", ignoreCase = true) }
                        Icon(
                            imageVector = if (header1Ok) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (header1Ok) Color(0xFF10B981) else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Cabecera Cuenta: [${resultado.accountHeaders.joinToString(";")}]",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val header2Ok = resultado.transactionHeaders.any { it.contains("concepto", ignoreCase = true) } &&
                                        resultado.transactionHeaders.any { it.contains("fecha", ignoreCase = true) } &&
                                        resultado.transactionHeaders.any { it.contains("importe", ignoreCase = true) }
                        Icon(
                            imageVector = if (header2Ok) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (header2Ok) Color(0xFF10B981) else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Columnas Movimientos: [${resultado.transactionHeaders.joinToString(";")}]",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Errores
                if (resultado.errors.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Errores de formato (${resultado.errors.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            resultado.errors.forEach { err ->
                                Text(
                                    text = "• $err",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                // Advertencias
                if (resultado.warnings.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFEF3C7)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Advertencias (${resultado.warnings.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFFB45309)
                                )
                            }
                            resultado.warnings.forEach { warn ->
                                Text(
                                    text = "• $warn",
                                    fontSize = 11.sp,
                                    color = Color(0xFF92400E)
                                )
                            }
                        }
                    }
                }

                // Muestra de transacciones parseadas con indicador de Ingreso / Gasto y Nuevo / Ya en BD
                if (resultado.previewTransactions.isNotEmpty()) {
                    Text(
                        text = "Muestra de movimientos (${resultado.previewTransactions.size}):",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        resultado.previewTransactions.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.concepto,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Fila ${item.lineNumber} • ${item.fecha} • ${if (item.esIngreso) "🟢 Ingreso" else "🔴 Gasto"}",
                                            fontSize = 10.sp,
                                            color = if (item.esIngreso) Color(0xFF047857) else MaterialTheme.colorScheme.outline
                                        )
                                        if (item.yaExiste) {
                                            Surface(
                                                color = Color(0xFFF59E0B).copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "Ya en BD",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFB45309),
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        } else {
                                            Surface(
                                                color = Color(0xFF10B981).copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "Nuevo",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF047857),
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = item.importe,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.esIngreso) Color(0xFF047857) else MaterialTheme.colorScheme.error
                                    )
                                    if (item.importeOriginal != null && item.importeOriginal != item.importe) {
                                        Text(
                                            text = "orig. ${item.importeOriginal}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }

                // Aviso de guardado
                if (resultado.isValid) {
                    if (resultado.newGastos.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (resultado.duplicateGastos.isNotEmpty()) {
                                        "Se añadirán ${resultado.newGastos.size} movimientos nuevos (con importes divididos entre 2). ${resultado.duplicateGastos.size} movimientos ya existen previamente en la base de datos y se omitirán para no duplicar."
                                    } else {
                                        "El extracto es válido. Se guardarán los ${resultado.newGastos.size} movimientos nuevos (con importes divididos entre 2) en tu base de datos local."
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFEF3C7)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Todos los movimientos (${resultado.duplicateGastos.size}) ya existen en la base de datos. No hay datos nuevos para añadir.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF92400E),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (resultado.isValid && resultado.newGastos.isNotEmpty()) {
                Button(
                    onClick = {
                        onGuardar(resultado.newGastos, resultado.duplicateGastos.size)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Guardar (${resultado.newGastos.size}) nuevos en BD")
                }
            } else {
                Button(onClick = onDismiss) {
                    Text(if (resultado.isValid && resultado.newGastos.isEmpty()) "Cerrar (0 nuevos)" else "Cerrar")
                }
            }
        },
        dismissButton = {
            if (resultado.isValid && resultado.newGastos.isNotEmpty()) {
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}

@Composable
fun GastoItemCard(
    gasto: Gasto,
    todosLosMovimientos: List<Gasto> = emptyList(),
    iconoPersonalizadoId: String? = null,
    onClick: () -> Unit = {}
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val icono = iconoCategoria(gasto.categoria, gasto.esIngreso, iconoPersonalizadoId)
    val colorCat = colorCategoria(gasto.categoria, gasto.esIngreso)

    val tieneBizums = !gasto.esIngreso && gasto.bizumsEnlazados.isNotEmpty()
    val sumaBizums = remember(gasto.bizumsEnlazados, todosLosMovimientos) {
        if (tieneBizums) {
            todosLosMovimientos.filter { it.id in gasto.bizumsEnlazados }.sumOf { it.monto }
        } else {
            0.0
        }
    }
    val gastosEnlazados = remember(gasto.id, gasto.esIngreso, todosLosMovimientos) {
        Gasto.buscarGastosEnlazados(gasto, todosLosMovimientos)
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(colorCat.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = gasto.categoria,
                        tint = colorCat,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    val textoAMostrar = if (!gasto.descripcion.isNullOrBlank()) gasto.descripcion else gasto.concepto
                    Text(
                        text = textoAMostrar,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!gasto.nota.isNullOrBlank()) {
                        Text(
                            text = gasto.nota,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${gasto.categoria} • ${dateFormat.format(Date(gasto.fecha))}",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (tieneBizums) {
                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Link,
                                        contentDescription = "Bizums enlazados",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = "${gasto.bizumsEnlazados.size}",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        if (gasto.esIngreso && gastosEnlazados.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Link,
                                        contentDescription = "Gasto enlazado",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    val textoGasto = if (gastosEnlazados.size == 1) {
                                        val primerGasto = gastosEnlazados.first()
                                        val nombre = if (!primerGasto.descripcion.isNullOrBlank()) primerGasto.descripcion else primerGasto.concepto
                                        "Gasto: $nombre"
                                    } else {
                                        "${gastosEnlazados.size} gastos"
                                    }
                                    Text(
                                        text = textoGasto,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            if (tieneBizums && sumaBizums > 0.0) {
                val montoRestante = gasto.monto - sumaBizums
                val textoRestante = when {
                    kotlin.math.abs(montoRestante) < 0.001 -> currencyFormat.format(0.0)
                    montoRestante > 0 -> "-" + currencyFormat.format(montoRestante)
                    else -> "+" + currencyFormat.format(-montoRestante)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "-" + currencyFormat.format(gasto.monto),
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.outline,
                        textDecoration = TextDecoration.LineThrough
                    )
                    Text(
                        text = textoRestante,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (montoRestante <= 0.001) Color(0xFF047857) else MaterialTheme.colorScheme.error
                    )
                }
            } else {
                Text(
                    text = (if (gasto.esIngreso) "+" else "-") + currencyFormat.format(gasto.monto),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        gasto.esAhorro -> Color(0xFF0D9488)
                        gasto.esIngreso -> Color(0xFF047857)
                        else -> MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}

val ManzanaIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Manzana",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(
            "M7.038 18.963Q5 16.925 5 14q0-2.35 1.388-4.212t3.637-2.513q-.825-.2-1.437-.712T7.6 5.325T7.075 3.75t-.05-1.725q1.025-.125 1.95.125t1.675.8t1.238 1.325t.587 1.75q.325-.775.788-1.463T14.3 3.3q.275-.275.7-.275t.7.275t.275.7t-.275.7q-.55.55-.975 1.213T14.1 7.325q2.2.7 3.55 2.538T19 14q0 2.925-2.037 4.963T12 21t-4.962-2.037"
        ).toNodes(),
        fill = SolidColor(Color.Black)
    ).build()
}

fun iconoCategoria(
    categoria: String,
    esIngreso: Boolean = false,
    iconoPersonalizadoId: String? = null
): ImageVector {
    if (iconoPersonalizadoId != null) {
        val vector = CatalogoIconos.buscarVector(iconoPersonalizadoId, esGasto = !esIngreso)
        if (vector != null) return vector
    }
    val cat = categoria.lowercase()
    if (esIngreso) {
        return when {
            cat.contains("nomina") || cat.contains("nómina") || cat.contains("salario") || cat.contains("sueldo") -> Icons.Default.Payments
            cat.contains("bizum") -> Icons.AutoMirrored.Filled.SendToMobile
            cat.contains("transferencia") || cat.contains("traspaso") -> Icons.Default.SwapHoriz
            cat.contains("devolucion") || cat.contains("devolución") || cat.contains("reembolso") -> Icons.Default.CurrencyExchange
            cat.contains("interes") || cat.contains("interés") || cat.contains("dividendo") || cat.contains("rendimiento") -> Icons.Default.Percent
            cat.contains("venta") -> Icons.Default.Sell
            cat.contains("premio") || cat.contains("bonus") || cat.contains("extra") -> Icons.Default.EmojiEvents
            cat.contains("banco") -> Icons.Default.AccountBalance
            cat.contains("otros") -> Icons.Default.MoreHoriz
            else -> Icons.AutoMirrored.Filled.TrendingUp
        }
    }
    if (cat.contains("aliment") || cat.contains("comida") || cat.contains("manzana")) {
        return ManzanaIcon
    }
    if (cat.contains("ahorro") || cat.contains("hucha")) {
        return Icons.Default.Savings
    }
    if (cat.contains("gasolin") || cat.contains("combustible") || cat.contains("diesel") || cat.contains("gasoil")) {
        return Icons.Default.LocalGasStation
    }
    if (cat.contains("regalo")) {
        return Icons.Default.CardGiftcard
    }
    if (cat.contains("ropa") || cat.contains("vestir") || cat.contains("moda") || cat.contains("calzado") || cat.contains("zapato")) {
        return Icons.Default.Checkroom
    }
    if (cat.contains("internet") || cat.contains("fibra") || cat.contains("wifi")) {
        return Icons.Default.Wifi
    }
    if (cat.contains("donacion") || cat.contains("donación") || cat.contains("donativo") || cat.contains("ong")) {
        return Icons.Default.VolunteerActivism
    }
    if (cat.contains("restauran") || cat.contains("bar") || cat.contains("cafeter") || cat.contains("cenas") || cat.contains("comidas fuera")) {
        return Icons.Default.Restaurant
    }
    if (cat.contains("parking") || cat.contains("aparcam") || cat.contains("estacionam")) {
        return Icons.Default.LocalParking
    }
    if (cat.contains("taxi") || cat.contains("uber") || cat.contains("cabify")) {
        return Icons.Default.LocalTaxi
    }
    if (cat.contains("mueble") || cat.contains("sofa") || cat.contains("silla") || cat.contains("decoracion")) {
        return Icons.Default.Chair
    }
    if (cat.contains("planta") || cat.contains("jardin") || cat.contains("flor")) {
        return Icons.Default.LocalFlorist
    }
    if (cat.contains("bebe") || cat.contains("bebé") || cat.contains("niño") || cat.contains("guarderia")) {
        return Icons.Default.ChildCare
    }
    if (cat.contains("peluquer") || cat.contains("barber")) {
        return Icons.Default.ContentCut
    }
    if (cat.contains("movil") || cat.contains("móvil") || cat.contains("telefono") || cat.contains("teléfono") || cat.contains("smartphone")) {
        return Icons.Default.Smartphone
    }
    return when {
        cat.contains("transporte") -> Icons.Default.DirectionsCar
        cat.contains("ocio") -> Icons.Default.Movie
        cat.contains("hogar") -> Icons.Default.Home
        else -> Icons.Default.MoreHoriz
    }
}

data class DesgloseCategoriaItem(
    val categoria: String,
    val totalMonto: Double,
    val cantidad: Int,
    val porcentaje: Float,
    val color: Color
)

fun agruparGastosPorCategoria(
    gastos: List<Gasto>,
    todosLosMovimientos: List<Gasto>
): List<DesgloseCategoriaItem> {
    val totalNeto = gastos.sumOf { maxOf(0.0, Gasto.calcularGastoNetoConBizums(it, todosLosMovimientos)) }
    val baseTotal = if (totalNeto > 0.0) totalNeto else gastos.sumOf { it.monto }
    if (baseTotal <= 0.0) return emptyList()

    return gastos.groupBy { it.categoria }
        .map { (cat, list) ->
            val suma = list.sumOf { maxOf(0.0, Gasto.calcularGastoNetoConBizums(it, todosLosMovimientos)) }
            val sumaFinal = if (totalNeto > 0.0) suma else list.sumOf { it.monto }
            val pct = ((sumaFinal / baseTotal) * 100.0).toFloat()
            DesgloseCategoriaItem(
                categoria = cat,
                totalMonto = sumaFinal,
                cantidad = list.size,
                porcentaje = pct,
                color = colorCategoria(cat)
            )
        }
        .filter { it.totalMonto > 0.0 }
        .sortedByDescending { it.totalMonto }
}

data class SumaGastosResumen(
    val totalGastos: Double,
    val totalDescuentoBizums: Double,
    val totalNeto: Double,
    val cantidad: Int
)

fun calcularSumaGastos(
    gastos: List<Gasto>,
    todosLosMovimientos: List<Gasto>
): SumaGastosResumen {
    val totalGastos = gastos.sumOf { it.monto }
    val totalBizums = gastos.sumOf { g ->
        if (!g.esIngreso && g.bizumsEnlazados.isNotEmpty()) {
            todosLosMovimientos.filter { it.id in g.bizumsEnlazados }.sumOf { it.monto }
        } else {
            0.0
        }
    }
    val totalNeto = maxOf(0.0, totalGastos - totalBizums)
    return SumaGastosResumen(
        totalGastos = totalGastos,
        totalDescuentoBizums = totalBizums,
        totalNeto = totalNeto,
        cantidad = gastos.size
    )
}

@Composable
fun SumaGastosDialog(
    gastos: List<Gasto>,
    todosLosMovimientos: List<Gasto>,
    movimientosDelPeriodo: List<Gasto> = todosLosMovimientos,
    periodoTexto: String,
    categoriaFiltro: String? = null,
    textoBusqueda: String = "",
    onDismiss: () -> Unit
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }
    val resumen = remember(gastos, todosLosMovimientos) {
        calcularSumaGastos(gastos, todosLosMovimientos)
    }
    val hayFiltrosAdicionales = categoriaFiltro != null || textoBusqueda.isNotBlank()
    val sumaBizumsNoEnlazados = remember(movimientosDelPeriodo, todosLosMovimientos, hayFiltrosAdicionales) {
        if (hayFiltrosAdicionales) 0.0
        else Gasto.calcularSumaBizumsNoEnlazados(movimientosDelPeriodo, todosLosMovimientos)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Functions,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = {
            Text(
                text = "Suma de Gastos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Etiqueta del periodo seleccionado y filtros activos (categoría / búsqueda)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = periodoTexto,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (hayFiltrosAdicionales) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (categoriaFiltro != null) {
                                val colorCat = colorCategoria(categoriaFiltro, esIngreso = false)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colorCat.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, colorCat.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = "Categoría: $categoriaFiltro",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorCat,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            if (textoBusqueda.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "Búsqueda: \"$textoBusqueda\"",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Recuadro con el total
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (resumen.totalDescuentoBizums > 0.0) {
                            Text(
                                text = "Gasto Neto",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = currencyFormat.format(resumen.totalNeto),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Text(
                                text = "Total Gastos",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = currencyFormat.format(resumen.totalGastos),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Desglose si hay bizums con descuento
                if (resumen.totalDescuentoBizums > 0.0) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Gastos brutos:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = currencyFormat.format(resumen.totalGastos),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Descuento Bizums:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = "-${currencyFormat.format(resumen.totalDescuentoBizums)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF047857)
                            )
                        }
                    }
                }

                // Nota si hay Bizums sin enlazar
                if (sumaBizumsNoEnlazados > 0.0) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Faltan ${currencyFormat.format(sumaBizumsNoEnlazados)} en bizums por enlazar",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                // Cantidad de movimientos
                Text(
                    text = if (resumen.cantidad == 1) "1 movimiento de gasto" else "${resumen.cantidad} movimientos de gasto",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
fun DiagramaCategoriasDialog(
    gastos: List<Gasto>,
    todosLosMovimientos: List<Gasto>,
    movimientosDelPeriodo: List<Gasto> = todosLosMovimientos,
    periodoTexto: String,
    mesSeleccionadoInicial: String = "TODOS",
    resumenPorMeses: List<ResumenMes> = emptyList(),
    iconosMap: Map<String, String> = emptyMap(),
    onSeleccionarMes: (String) -> Unit = {},
    onFechaClick: () -> Unit = {},
    canDecrement: Boolean = false,
    canIncrement: Boolean = false,
    onAnterior: () -> Unit = {},
    onSiguiente: () -> Unit = {},
    onCategoriaClick: (categoria: String, mesKey: String) -> Unit = { _, _ -> },
    onDismiss: () -> Unit
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }

    // Generar lista cronológica completa de periodos disponibles para el paginador tipo galería
    val limites = remember(resumenPorMeses) {
        FiltroMesAnioHelper.obtenerLimites(resumenPorMeses.map { it.mesKey })
    }
    val periodos = remember(resumenPorMeses, limites) {
        if (limites == null) {
            val keys = resumenPorMeses.map { it.mesKey }.filter { it != "TODOS" }.sorted()
            if (keys.isEmpty()) listOf("TODOS") else keys + listOf("TODOS")
        } else {
            val (minP, maxP) = limites
            val lista = mutableListOf<String>()
            var y = minP.first
            var m = minP.second
            val maxY = maxP.first
            val maxM = maxP.second
            while (y < maxY || (y == maxY && m <= maxM)) {
                lista.add(FiltroMesAnioHelper.formatoMesKey(y, m))
                if (m < 12) {
                    m++
                } else {
                    y++
                    m = 1
                }
            }
            lista + listOf("TODOS")
        }
    }

    val initialIndex = remember(periodos, mesSeleccionadoInicial) {
        val idx = periodos.indexOf(mesSeleccionadoInicial)
        if (idx >= 0) idx else (periodos.size - 2).coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(initialPage = initialIndex) {
        periodos.size
    }
    val coroutineScope = rememberCoroutineScope()

    // Sincronizar el mes seleccionado en la app al deslizar y asentarse en una nueva página
    LaunchedEffect(pagerState.currentPage) {
        val mesKey = periodos.getOrNull(pagerState.currentPage)
        if (mesKey != null && mesKey != mesSeleccionadoInicial) {
            onSeleccionarMes(mesKey)
        }
    }

    val currentMesKey = periodos.getOrElse(pagerState.currentPage) { "TODOS" }
    val currentPeriodoTexto = remember(currentMesKey, resumenPorMeses) {
        if (currentMesKey == "TODOS") {
            "Todos los meses"
        } else {
            val mes = resumenPorMeses.firstOrNull { it.mesKey == currentMesKey }
            if (mes != null) {
                mes.mesDisplay
            } else if (currentMesKey.contains("-")) {
                val parts = currentMesKey.split("-")
                val y = parts.getOrNull(0)?.toIntOrNull()
                val m = parts.getOrNull(1)?.toIntOrNull()
                if (y != null && m != null) {
                    "${FiltroMesAnioHelper.nombreMes(m)} $y"
                } else currentMesKey
            } else currentMesKey
        }
    }

    val canScrollPrev = pagerState.currentPage > 0
    val canScrollNext = pagerState.currentPage < periodos.size - 1

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                // Cabecera del diálogo con botones y texto de periodo navegable
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PieChart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Gastos por Categoría",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (canScrollPrev) {
                                            coroutineScope.launch {
                                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                            }
                                        }
                                    },
                                    enabled = canScrollPrev,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronLeft,
                                        contentDescription = "Mes anterior",
                                        tint = if (canScrollPrev) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                                ) {
                                    Text(
                                        text = currentPeriodoTexto,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (canScrollNext) {
                                            coroutineScope.launch {
                                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                            }
                                        }
                                    },
                                    enabled = canScrollNext,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Mes siguiente",
                                        tint = if (canScrollNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                // Indicador de puntos tipo carrusel/galería si hay múltiples periodos
                if (periodos.size in 2..12) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        periodos.forEachIndexed { index, _ ->
                            val isSelected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(if (isSelected) 7.dp else 4.5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                    )
                            )
                        }
                    }
                }

                // Pager horizontal con animación fluida 1:1 estilo galería de fotos
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIndex ->
                    val mesKey = periodos.getOrElse(pageIndex) { "TODOS" }
                    val (gastosDeEsteMes, movimientosDeEsteMes) = remember(mesKey, todosLosMovimientos) {
                        if (mesKey == "TODOS") {
                            val movsGasto = todosLosMovimientos.filter { !it.esIngreso }
                            val gFiltrados = Gasto.filtrarGastosSinIngresoAContinuacion(todosLosMovimientos)
                            Pair(gFiltrados, todosLosMovimientos)
                        } else {
                            val movsMes = todosLosMovimientos.filter { it.mesKey == mesKey }
                            val gFiltrados = Gasto.filtrarGastosSinIngresoAContinuacion(movsMes)
                            Pair(gFiltrados, movsMes)
                        }
                    }

                    val itemsDeEsteMes = remember(gastosDeEsteMes, todosLosMovimientos) {
                        agruparGastosPorCategoria(gastosDeEsteMes, todosLosMovimientos)
                    }
                    val totalGlobalDeEsteMes = remember(itemsDeEsteMes) { itemsDeEsteMes.sumOf { it.totalMonto } }
                    val cantidadTotalGastosDeEsteMes = remember(gastosDeEsteMes) { gastosDeEsteMes.size }
                    val sumaBizumsNoEnlazadosDeEsteMes = remember(movimientosDeEsteMes, todosLosMovimientos) {
                        Gasto.calcularSumaBizumsNoEnlazados(movimientosDeEsteMes, todosLosMovimientos)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Nota informativa si hay Bizums pendientes de enlazar en este periodo
                        if (sumaBizumsNoEnlazadosDeEsteMes > 0.0) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Faltan ${currencyFormat.format(sumaBizumsNoEnlazadosDeEsteMes)} en bizums por enlazar",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }

                        if (itemsDeEsteMes.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PieChart,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = "No hay gastos en este periodo",
                                        color = MaterialTheme.colorScheme.outline,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        } else {
                            // Diagrama circular (Donut Chart)
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .size(190.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(175.dp)) {
                                    val strokeWidth = 26.dp.toPx()
                                    val padding = strokeWidth / 2f
                                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                                    val topLeft = Offset(padding, padding)

                                    var startAngle = -90f
                                    itemsDeEsteMes.forEach { item ->
                                        val sweep = (item.porcentaje / 100f) * 360f
                                        if (sweep > 0f) {
                                            drawArc(
                                                color = item.color,
                                                startAngle = startAngle,
                                                sweepAngle = if (itemsDeEsteMes.size > 1) maxOf(0.5f, sweep - 1.5f) else sweep,
                                                useCenter = false,
                                                topLeft = topLeft,
                                                size = arcSize,
                                                style = Stroke(width = strokeWidth)
                                            )
                                            startAngle += sweep
                                        }
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "Total Gastos",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = currencyFormat.format(totalGlobalDeEsteMes),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "$cantidadTotalGastosDeEsteMes ${if (cantidadTotalGastosDeEsteMes == 1) "movimiento" else "movimientos"}",
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }

                            // Listado desglosado por categoría
                            Text(
                                text = "Desglose por Categoría",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )

                            itemsDeEsteMes.forEach { item ->
                                Surface(
                                    onClick = { onCategoriaClick(item.categoria, mesKey) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(7.dp),
                                                    color = item.color.copy(alpha = 0.15f),
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = iconoCategoria(item.categoria, iconoPersonalizadoId = iconosMap[item.categoria]),
                                                            contentDescription = null,
                                                            tint = item.color,
                                                            modifier = Modifier.size(17.dp)
                                                        )
                                                    }
                                                }
                                                Column {
                                                    Text(
                                                        text = item.categoria,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.5.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "${item.cantidad} ${if (item.cantidad == 1) "gasto" else "gastos"}",
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = currencyFormat.format(item.totalMonto),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = item.color.copy(alpha = 0.15f)
                                                ) {
                                                    Text(
                                                        text = String.format(Locale.getDefault(), "%.1f%%", item.porcentaje),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp,
                                                        color = item.color,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Barra horizontal coloreada proporcional al porcentaje
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth((item.porcentaje / 100f).coerceIn(0.01f, 1f))
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(item.color)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cerrar", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Diálogo independiente que muestra el diagrama de barras temporal de "Gastos por Mes".
 */
@Composable
fun GraficoBarrasGastosMensualesDialog(
    todosLosMovimientos: List<Gasto>,
    mesInicialKey: String = "TODOS",
    categoriaFiltro: String? = null,
    textoBusqueda: String = "",
    onVerCategoriasMes: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val hayFiltros = !categoriaFiltro.isNullOrBlank() || textoBusqueda.isNotBlank()
    val colorCategoriaActiva = remember(categoriaFiltro) {
        categoriaFiltro?.takeIf { it.isNotBlank() }?.let { colorCategoria(it, esIngreso = false) }
    }
    val colorGraficoPrincipal = colorCategoriaActiva ?: Color(0xFFEF4444)
    val colorGraficoOscuro = remember(colorCategoriaActiva) {
        if (colorCategoriaActiva != null) {
            Color(
                red = (colorCategoriaActiva.red * 0.78f).coerceIn(0f, 1f),
                green = (colorCategoriaActiva.green * 0.78f).coerceIn(0f, 1f),
                blue = (colorCategoriaActiva.blue * 0.78f).coerceIn(0f, 1f),
                alpha = 1f
            )
        } else {
            Color(0xFFB91C1C)
        }
    }
    val puntos = remember(todosLosMovimientos, categoriaFiltro, textoBusqueda) {
        calcularEvolucionGastosMensual(
            todosLosMovimientos = todosLosMovimientos,
            categoriaFiltro = categoriaFiltro,
            textoBusqueda = textoBusqueda
        )
    }
    val rangoTexto = remember(puntos) {
        when {
            puntos.isEmpty() -> "Sin datos"
            puntos.size == 1 -> puntos.first().etiquetaLarga
            else -> "${puntos.first().etiquetaCorta} - ${puntos.last().etiquetaCorta}"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .heightIn(max = 620.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colorCategoriaActiva?.copy(alpha = 0.16f)
                                ?: MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = null,
                                    tint = colorCategoriaActiva ?: MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Gastos por Mes",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (hayFiltros) "Gastos filtrados · $rangoTexto" else "Gasto neto · $rangoTexto",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                if (hayFiltros) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!categoriaFiltro.isNullOrBlank()) {
                            val colorCat = colorCategoria(categoriaFiltro, esIngreso = false)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colorCat.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, colorCat.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "Categoría: $categoriaFiltro",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorCat,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (textoBusqueda.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "Búsqueda: \"$textoBusqueda\"",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                GraficoBarrasTemporalGastosContent(
                    puntos = puntos,
                    mesInicialKey = mesInicialKey,
                    colorBarra = colorGraficoPrincipal,
                    colorBarraOscuro = colorGraficoOscuro,
                    mensajeVacio = if (hayFiltros) "No hay gastos que coincidan con el filtro" else "No hay gastos registrados para mostrar",
                    onVerCategoriasMes = onVerCategoriasMes,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cerrar", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Contenido del diagrama de barras temporal de gastos mensuales (con zoom horizontal por pinza,
 * eje X adaptativo a años cuando se aleja el zoom, KPIs y desglose mensual).
 */
@Composable
private fun GraficoBarrasTemporalGastosContent(
    puntos: List<PuntoAhorroMensual>,
    mesInicialKey: String,
    colorBarra: Color = Color(0xFFEF4444),
    colorBarraOscuro: Color = Color(0xFFB91C1C),
    mensajeVacio: String = "No hay gastos registrados para mostrar",
    onVerCategoriasMes: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }
    val currencyCompactFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.getDefault()).apply {
            maximumFractionDigits = 0
        }
    }

    if (puntos.isEmpty()) {
        Box(
            modifier = modifier.padding(vertical = 40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.outline
                )
                Text(
                    text = mensajeVacio,
                    color = MaterialTheme.colorScheme.outline,
                    fontSize = 14.sp
                )
            }
        }
        return
    }

    val gridLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    val indiceInicial = remember(puntos, mesInicialKey) {
        val idx = puntos.indexOfFirst { it.mesKey == mesInicialKey }
        if (idx >= 0) idx else (puntos.size - 1).coerceAtLeast(0)
    }
    var indiceSeleccionado by remember(puntos, indiceInicial) { mutableStateOf(indiceInicial) }
    var zoomHorizontal by remember(puntos) { mutableStateOf(1f) }
    var pendingScrollTarget by remember { mutableStateOf<Int?>(null) }

    val valoresMensuales = remember(puntos) { puntos.map { it.ahorroMes.coerceAtLeast(0.0) } }

    val chartScrollState = rememberScrollState()
    LaunchedEffect(puntos.size) {
        if (puntos.size > 5) {
            chartScrollState.scrollTo(chartScrollState.maxValue)
        }
    }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Detalle del mes seleccionado en el gráfico de barras
        val puntoActivo = puntos.getOrNull(indiceSeleccionado)
        if (puntoActivo != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = puntoActivo.etiquetaLarga,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${puntoActivo.cantidadMovimientos} ${if (puntoActivo.cantidadMovimientos == 1) "gasto" else "gastos"}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (puntoActivo.ahorroMes >= 0.0) {
                                currencyFormat.format(puntoActivo.ahorroMes)
                            } else {
                                "+${currencyFormat.format(abs(puntoActivo.ahorroMes))} (a favor)"
                            },
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (puntoActivo.ahorroMes >= 0.0) colorBarraOscuro else Color(0xFF047857)
                        )
                        Surface(
                            onClick = { onVerCategoriasMes(puntoActivo.mesKey) },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PieChart,
                                    contentDescription = "Ver categorías de ${puntoActivo.etiquetaLarga}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Gráfico de barras temporal con eje Y fijo, scroll horizontal y zoom por pinza
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, top = 8.dp, end = 10.dp, bottom = 10.dp)
            ) {
                if (puntos.size >= 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 2.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pellizca para hacer zoom horizontal",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                        if (abs(zoomHorizontal - 1f) > 0.03f) {
                            Surface(
                                onClick = { zoomHorizontal = 1f },
                                shape = RoundedCornerShape(6.dp),
                                color = colorBarra.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${(zoomHorizontal * 100).roundToInt()}% · Restablecer",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorBarraOscuro,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val yAxisWidthDp = 52.dp
                    val yAxisSpacerDp = 6.dp
                    val viewportWidthDp = (maxWidth - yAxisWidthDp - yAxisSpacerDp).coerceAtLeast(1.dp)
                    val baseWidthDp = maxOf(viewportWidthDp, (puntos.size * 52).dp)
                    val minZoom = (viewportWidthDp.value / baseWidthDp.value).coerceIn(0.05f, 1f)
                    val maxZoom = 4.0f
                    val anchoGraficoDp = (baseWidthDp * zoomHorizontal).coerceAtLeast(viewportWidthDp)

                    val density = LocalDensity.current
                    val viewportWidthPx = with(density) { viewportWidthDp.toPx() }
                    val totalWidthPx = with(density) { anchoGraficoDp.toPx() }

                    // Escala dinámica del eje Y según los meses actualmente visibles en pantalla
                    val maxValorObjetivo by remember(valoresMensuales, viewportWidthPx, totalWidthPx) {
                        derivedStateOf {
                            calcularTopeEjeYVisible(
                                valores = valoresMensuales,
                                scrollPx = chartScrollState.value.toFloat(),
                                viewportWidthPx = viewportWidthPx,
                                totalWidthPx = totalWidthPx
                            )
                        }
                    }
                    val maxValorAnimado by animateFloatAsState(
                        targetValue = maxValorObjetivo.toFloat(),
                        animationSpec = tween(durationMillis = 200),
                        label = "maxValorEjeYGastos"
                    )
                    val maxValorEjeY = maxValorAnimado.toDouble().coerceAtLeast(1.0)

                    LaunchedEffect(anchoGraficoDp, pendingScrollTarget) {
                        val target = pendingScrollTarget
                        if (target != null) {
                            chartScrollState.scrollTo(target.coerceIn(0, chartScrollState.maxValue))
                            pendingScrollTarget = null
                        }
                    }

                    val anchoPorMesDp = anchoGraficoDp.value / puntos.size.coerceAtLeast(1)
                    val modoEscalaEjeX = determinarModoEscalaEjeX(anchoPorMesDp)
                    val bloquesAnio = remember(puntos) { agruparBloquesAnioEjeX(puntos) }
                    val mostrarValoresEncima = anchoPorMesDp >= 44f

                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Eje Y dinámico a la izquierda (ajustado a los datos visibles)
                        Column(
                            modifier = Modifier
                                .width(yAxisWidthDp)
                                .height(180.dp)
                                .padding(top = 18.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = currencyCompactFormat.format(maxValorEjeY),
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.outline,
                                maxLines = 1
                            )
                            Text(
                                text = currencyCompactFormat.format(maxValorEjeY / 2.0),
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.outline,
                                maxLines = 1
                            )
                            Text(
                                text = currencyCompactFormat.format(0.0),
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.outline,
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.width(yAxisSpacerDp))

                        // Área del gráfico de barras con zoom por pinza (2 dedos) y scroll horizontal (1 dedo)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .pointerInput(minZoom, maxZoom, puntos.size) {
                                    if (puntos.size < 2) return@pointerInput
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                        do {
                                            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                            val pressedChanges = event.changes.filter { it.pressed }
                                            if (pressedChanges.size >= 2) {
                                                val zoomChange = event.calculateZoom()
                                                if (zoomChange != 1f && zoomChange.isFinite()) {
                                                    val oldZoom = zoomHorizontal
                                                    val newZoom = calcularZoomHorizontalAhorro(
                                                        zoomActual = oldZoom,
                                                        factorPinza = zoomChange,
                                                        minZoom = minZoom,
                                                        maxZoom = maxZoom
                                                    )
                                                    if (newZoom != oldZoom) {
                                                        val centroid = event.calculateCentroid(useCurrent = false)
                                                        val centroidX = if (centroid.isSpecified) centroid.x else size.width / 2f
                                                        pendingScrollTarget = calcularScrollTrasZoomHorizontal(
                                                            scrollActual = chartScrollState.value.toFloat(),
                                                            centroideX = centroidX,
                                                            zoomAnterior = oldZoom,
                                                            zoomNuevo = newZoom
                                                        )
                                                        zoomHorizontal = newZoom
                                                    }
                                                }
                                                pressedChanges.forEach { it.consume() }
                                            }
                                        } while (event.changes.any { it.pressed })
                                    }
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(chartScrollState)
                            ) {
                                Column(modifier = Modifier.width(anchoGraficoDp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                    ) {
                                        // Líneas horizontales de referencia (100%, 50%, 0%)
                                        Canvas(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(top = 18.dp)
                                        ) {
                                            listOf(0f, 0.5f, 1f).forEach { frac ->
                                                val y = size.height * frac
                                                drawLine(
                                                    color = gridLineColor,
                                                    start = Offset(0f, y),
                                                    end = Offset(size.width, y),
                                                    strokeWidth = 1.dp.toPx()
                                                )
                                            }
                                        }

                                        // Barras verticales por cada mes
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            puntos.forEachIndexed { idx, punto ->
                                                val isSel = idx == indiceSeleccionado
                                                val valorBarra = punto.ahorroMes.coerceAtLeast(0.0)
                                                val ratio = (valorBarra / maxValorEjeY).toFloat().coerceIn(0f, 1f)
                                                val barHeightDp = (162f * ratio).dp.coerceAtLeast(if (valorBarra > 0.0) 4.dp else 1.dp)

                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .clickable { indiceSeleccionado = idx },
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Bottom
                                                ) {
                                                    if (mostrarValoresEncima && valorBarra > 0.0) {
                                                        Text(
                                                            text = currencyCompactFormat.format(valorBarra),
                                                            fontSize = 8.5.sp,
                                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (isSel) colorBarraOscuro else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(if (anchoPorMesDp < 18f) 0.78f else 0.62f)
                                                            .widthIn(max = 36.dp)
                                                            .height(barHeightDp)
                                                            .clip(
                                                                RoundedCornerShape(
                                                                    topStart = if (anchoPorMesDp < 16f) 2.dp else 5.dp,
                                                                    topEnd = if (anchoPorMesDp < 16f) 2.dp else 5.dp
                                                                )
                                                            )
                                                            .background(
                                                                brush = Brush.verticalGradient(
                                                                    colors = if (isSel) {
                                                                        listOf(colorBarraOscuro, colorBarra)
                                                                    } else {
                                                                        listOf(colorBarra.copy(alpha = 0.72f), colorBarra.copy(alpha = 0.38f))
                                                                    }
                                                                )
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Etiquetas del eje X: solo años cuando se quita mucho el zoom, meses al acercar
                                    Spacer(modifier = Modifier.height(4.dp))
                                    if (modoEscalaEjeX == ModoEscalaEjeX.SOLO_ANIOS) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            bloquesAnio.forEachIndexed { idxBloque, bloque ->
                                                val contieneSeleccionado = indiceSeleccionado in bloque.indiceInicio until (bloque.indiceInicio + bloque.cantidadMeses)
                                                if (idxBloque > 0) {
                                                    Box(
                                                        modifier = Modifier
                                                            .width(1.dp)
                                                            .height(12.dp)
                                                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                                                    )
                                                }
                                                val anchoBloqueDp = bloque.cantidadMeses * anchoPorMesDp
                                                val textoAnio = if (anchoBloqueDp < 28f && bloque.anio.length == 4) {
                                                    "'${bloque.anio.takeLast(2)}"
                                                } else {
                                                    bloque.anio
                                                }
                                                Text(
                                                    text = textoAnio,
                                                    fontSize = 10.sp,
                                                    fontWeight = if (contieneSeleccionado) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (contieneSeleccionado) colorBarraOscuro else MaterialTheme.colorScheme.outline,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Clip,
                                                    modifier = Modifier
                                                        .weight(bloque.cantidadMeses.toFloat())
                                                        .clickable {
                                                            indiceSeleccionado = bloque.indiceInicio + bloque.cantidadMeses - 1
                                                        }
                                                )
                                            }
                                        }
                                    } else {
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            puntos.forEachIndexed { idx, punto ->
                                                val isSel = idx == indiceSeleccionado
                                                val etiquetaEjeX = when (modoEscalaEjeX) {
                                                    ModoEscalaEjeX.MESES_CORTOS -> punto.etiquetaCorta.substringBefore(" ")
                                                    else -> punto.etiquetaCorta
                                                }
                                                Text(
                                                    text = etiquetaEjeX,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSel) colorBarraOscuro else MaterialTheme.colorScheme.outline,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable { indiceSeleccionado = idx }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Diálogo que muestra la evolución temporal del ahorro (vista mensual y acumulada).
 */
@Composable
fun GraficoTemporalAhorroDialog(
    todosLosMovimientos: List<Gasto>,
    onDismiss: () -> Unit
) {
    val puntos = remember(todosLosMovimientos) {
        calcularEvolucionAhorroMensual(todosLosMovimientos)
    }
    GraficoEvolucionTemporalDialog(
        titulo = "Evolución del Ahorro",
        icono = Icons.Default.Savings,
        colorPrincipal = Color(0xFF0D9488),
        colorOscuro = Color(0xFF0F766E),
        labelMensual = "Mensual",
        labelAnual = "Ahorro anual",
        labelAcumulado = "Acumulado",
        labelTotal = "Total ahorrado",
        mensajeVacio = "No hay movimientos de ahorro registrados",
        mostrarAcumulado = true,
        mostrarAnual = true,
        escalaYDinamicaEnMensual = true,
        permitirSuavizado = true,
        puntos = puntos,
        onDismiss = onDismiss
    )
}

/**
 * Diálogo que muestra la evolución temporal de las nóminas (solo vista mensual).
 */
@Composable
fun GraficoTemporalNominasDialog(
    todosLosMovimientos: List<Gasto>,
    onDismiss: () -> Unit
) {
    val puntos = remember(todosLosMovimientos) {
        calcularEvolucionNominasMensual(todosLosMovimientos)
    }
    GraficoEvolucionTemporalDialog(
        titulo = "Evolución de Nóminas",
        icono = Icons.Default.Payments,
        colorPrincipal = Color(0xFF10B981),
        colorOscuro = Color(0xFF047857),
        labelMensual = "Nómina mensual",
        labelAnual = "Anual",
        labelAcumulado = "Total acumulado",
        labelTotal = "Total nóminas",
        mensajeVacio = "No hay nóminas registradas",
        mostrarAcumulado = false,
        mostrarAnual = false,
        escalaYDinamicaEnMensual = false,
        permitirSuavizado = false,
        puntos = puntos,
        onDismiss = onDismiss
    )
}

@Composable
private fun GraficoEvolucionTemporalDialog(
    titulo: String,
    icono: ImageVector,
    colorPrincipal: Color,
    colorOscuro: Color,
    labelMensual: String,
    labelAnual: String = "Anual",
    labelAcumulado: String,
    labelTotal: String,
    mensajeVacio: String,
    mostrarAcumulado: Boolean = true,
    mostrarAnual: Boolean = false,
    escalaYDinamicaEnMensual: Boolean = false,
    permitirSuavizado: Boolean = false,
    puntos: List<PuntoAhorroMensual>,
    onDismiss: () -> Unit
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("es", "ES")) }
    val currencyCompactFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("es", "ES")).apply {
            maximumFractionDigits = 0
        }
    }

    var modoGrafico by remember { mutableStateOf(ModoGraficoEvolucion.MENSUAL) }
    var suavizadoActivo by remember { mutableStateOf(false) } // media móvil centrada de 3 meses
    var indiceSeleccionado by remember(puntos) { mutableStateOf((puntos.size - 1).coerceAtLeast(0)) }
    var zoomHorizontal by remember(puntos) { mutableStateOf(1f) }
    var pendingScrollTarget by remember { mutableStateOf<Int?>(null) }

    val puntosAnuales = remember(puntos) { calcularEvolucionAhorroAnual(puntos) }
    var indiceAnioSeleccionado by remember(puntosAnuales) { mutableStateOf((puntosAnuales.size - 1).coerceAtLeast(0)) }

    val colorAhorro = colorPrincipal
    val colorAhorroOscuro = colorOscuro
    val gridLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    val totalAcumulado = puntos.lastOrNull()?.ahorroAcumulado ?: 0.0
    val mediaMensual = if (puntos.isNotEmpty()) totalAcumulado / puntos.size else 0.0
    val mejorMes = remember(puntos) { puntos.maxByOrNull { it.ahorroMes } }
    val mediaAnual = if (puntosAnuales.isNotEmpty()) totalAcumulado / puntosAnuales.size else 0.0
    val mejorAnio = remember(puntosAnuales) { puntosAnuales.maxByOrNull { it.ahorroAnual } }

    val rangoTexto = remember(puntos) {
        when {
            puntos.isEmpty() -> "Sin datos"
            puntos.size == 1 -> puntos.first().etiquetaLarga
            else -> "${puntos.first().etiquetaCorta} - ${puntos.last().etiquetaCorta}"
        }
    }

    val usarAnual = mostrarAnual && modoGrafico == ModoGraficoEvolucion.ANUAL
    val usarAcumulado = mostrarAcumulado && modoGrafico == ModoGraficoEvolucion.ACUMULADO
    val usarSuavizado = permitirSuavizado && !usarAcumulado && !usarAnual && suavizadoActivo && puntos.size >= 2

    val valores = remember(puntos, usarAcumulado, usarSuavizado) {
        val base = puntos.map { if (usarAcumulado) it.ahorroAcumulado else it.ahorroMes }
        if (usarSuavizado) calcularSuavizadoMensual(base) else base
    }
    val maxValorGlobal = remember(valores) {
        (valores.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
    }
    val usarEscalaYDinamica = escalaYDinamicaEnMensual && !usarAcumulado

    val chartScrollState = rememberScrollState()
    val anualScrollState = rememberScrollState()
    LaunchedEffect(puntos.size) {
        if (puntos.size > 6) {
            chartScrollState.scrollTo(chartScrollState.maxValue)
        }
    }
    LaunchedEffect(puntosAnuales.size, usarAnual) {
        if (usarAnual && puntosAnuales.size > 5) {
            anualScrollState.scrollTo(anualScrollState.maxValue)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Cabecera
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colorAhorro.copy(alpha = 0.15f),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icono,
                                    contentDescription = null,
                                    tint = colorAhorro,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = titulo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = rangoTexto,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                if (puntos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = icono,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = mensajeVacio,
                                color = MaterialTheme.colorScheme.outline,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Selector de páginas (Mensual / Ahorro anual / Acumulado)
                        if (mostrarAcumulado || mostrarAnual) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = modoGrafico == ModoGraficoEvolucion.MENSUAL,
                                    onClick = { modoGrafico = ModoGraficoEvolucion.MENSUAL },
                                    label = { Text(labelMensual, fontSize = 12.sp, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colorAhorro.copy(alpha = 0.18f),
                                        selectedLabelColor = colorAhorroOscuro
                                    )
                                )
                                if (mostrarAnual) {
                                    FilterChip(
                                        selected = modoGrafico == ModoGraficoEvolucion.ANUAL,
                                        onClick = { modoGrafico = ModoGraficoEvolucion.ANUAL },
                                        label = { Text(labelAnual, fontSize = 12.sp, maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colorAhorro.copy(alpha = 0.18f),
                                            selectedLabelColor = colorAhorroOscuro
                                        )
                                    )
                                }
                                if (mostrarAcumulado) {
                                    FilterChip(
                                        selected = modoGrafico == ModoGraficoEvolucion.ACUMULADO,
                                        onClick = { modoGrafico = ModoGraficoEvolucion.ACUMULADO },
                                        label = { Text(labelAcumulado, fontSize = 12.sp, maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colorAhorro.copy(alpha = 0.18f),
                                            selectedLabelColor = colorAhorroOscuro
                                        )
                                    )
                                }
                            }
                        }

                        if (usarAnual) {
                            // ===========================
                            // PÁGINA: AHORRO ANUAL (GRÁFICO DE BARRAS)
                            // ===========================
                            val maxValorAnual = remember(puntosAnuales) {
                                (puntosAnuales.maxOfOrNull { it.ahorroAnual } ?: 0.0).coerceAtLeast(1.0)
                            }

                            // Resumen KPI anual (Total, Media / año, Mejor año)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = colorAhorro.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, colorAhorro.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = labelTotal,
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = currencyFormat.format(totalAcumulado),
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorAhorroOscuro
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(28.dp)
                                            .background(colorAhorro.copy(alpha = 0.25f))
                                    )
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "Media / año",
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = currencyFormat.format(mediaAnual),
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(28.dp)
                                            .background(colorAhorro.copy(alpha = 0.25f))
                                    )
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "Mejor año",
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = mejorAnio?.let { currencyCompactFormat.format(it.ahorroAnual) } ?: "-",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorAhorro
                                        )
                                        if (mejorAnio != null) {
                                            Text(
                                                text = mejorAnio.anio,
                                                fontSize = 9.5.sp,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }
                                }
                            }

                            // Detalle del año seleccionado
                            val anioActivo = puntosAnuales.getOrNull(indiceAnioSeleccionado)
                            if (anioActivo != null) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Año ${anioActivo.anio}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${anioActivo.cantidadMovimientos} ${if (anioActivo.cantidadMovimientos == 1) "movimiento" else "movimientos"} · ${anioActivo.mesesCubiertos} ${if (anioActivo.mesesCubiertos == 1) "mes" else "meses"}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = currencyFormat.format(anioActivo.ahorroAnual),
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colorAhorroOscuro
                                            )
                                            Text(
                                                text = "Media: ${currencyFormat.format(anioActivo.mediaMensualAnio)}/mes",
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // Gráfico de barras anual
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 8.dp, top = 16.dp, end = 12.dp, bottom = 12.dp)
                                ) {
                                    // Eje Y fijo a la izquierda
                                    Column(
                                        modifier = Modifier
                                            .width(54.dp)
                                            .height(180.dp)
                                            .padding(top = 18.dp),
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = currencyCompactFormat.format(maxValorAnual),
                                            fontSize = 9.5.sp,
                                            color = MaterialTheme.colorScheme.outline,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = currencyCompactFormat.format(maxValorAnual / 2.0),
                                            fontSize = 9.5.sp,
                                            color = MaterialTheme.colorScheme.outline,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = currencyCompactFormat.format(0.0),
                                            fontSize = 9.5.sp,
                                            color = MaterialTheme.colorScheme.outline,
                                            maxLines = 1
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    val barrasDesplazables = puntosAnuales.size > 5
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(if (barrasDesplazables) Modifier.horizontalScroll(anualScrollState) else Modifier)
                                    ) {
                                        val anchoBarrasModifier = if (barrasDesplazables) {
                                            Modifier.width((puntosAnuales.size * 68).dp)
                                        } else {
                                            Modifier.fillMaxWidth()
                                        }
                                        Column(modifier = anchoBarrasModifier) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp)
                                            ) {
                                                // Líneas horizontales de referencia
                                                Canvas(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(top = 18.dp)
                                                ) {
                                                    listOf(0f, 0.5f, 1f).forEach { frac ->
                                                        val y = size.height * frac
                                                        drawLine(
                                                            color = gridLineColor,
                                                            start = Offset(0f, y),
                                                            end = Offset(size.width, y),
                                                            strokeWidth = 1.dp.toPx()
                                                        )
                                                    }
                                                }

                                                // Barras verticales interactivas por año
                                                Row(
                                                    modifier = Modifier.fillMaxSize(),
                                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                                    verticalAlignment = Alignment.Bottom
                                                ) {
                                                    puntosAnuales.forEachIndexed { idx, itemAnio ->
                                                        val isSel = idx == indiceAnioSeleccionado
                                                        val ratio = (itemAnio.ahorroAnual / maxValorAnual).toFloat().coerceIn(0f, 1f)
                                                        val barHeightDp = (162f * ratio).dp.coerceAtLeast(if (itemAnio.ahorroAnual > 0.0) 6.dp else 2.dp)

                                                        Column(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .fillMaxHeight()
                                                                .clickable { indiceAnioSeleccionado = idx },
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.Bottom
                                                        ) {
                                                            Text(
                                                                text = currencyCompactFormat.format(itemAnio.ahorroAnual),
                                                                fontSize = 9.5.sp,
                                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                                color = if (isSel) colorAhorroOscuro else MaterialTheme.colorScheme.onSurfaceVariant,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Spacer(modifier = Modifier.height(3.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .widthIn(min = 24.dp, max = 44.dp)
                                                                    .fillMaxWidth(0.58f)
                                                                    .height(barHeightDp)
                                                                    .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                                                    .background(
                                                                        brush = Brush.verticalGradient(
                                                                            colors = if (isSel) {
                                                                                listOf(colorAhorroOscuro, colorAhorro)
                                                                            } else {
                                                                                listOf(colorAhorro.copy(alpha = 0.72f), colorAhorro.copy(alpha = 0.38f))
                                                                            }
                                                                        )
                                                                    )
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // Etiquetas de los años debajo de cada barra
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(modifier = Modifier.fillMaxWidth()) {
                                                puntosAnuales.forEachIndexed { idx, itemAnio ->
                                                    val isSel = idx == indiceAnioSeleccionado
                                                    Text(
                                                        text = itemAnio.anio,
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSel) colorAhorroOscuro else MaterialTheme.colorScheme.outline,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clickable { indiceAnioSeleccionado = idx }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Desglose por año (del más reciente al más antiguo)
                            Text(
                                text = "Desglose por año",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            puntosAnuales.indices.reversed().forEach { idx ->
                                val itemAnio = puntosAnuales[idx]
                                val isSel = idx == indiceAnioSeleccionado
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { indiceAnioSeleccionado = idx },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) colorAhorro.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        width = if (isSel) 1.5.dp else 1.dp,
                                        color = if (isSel) colorAhorro else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Año ${itemAnio.anio}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${itemAnio.cantidadMovimientos} ${if (itemAnio.cantidadMovimientos == 1) "movimiento" else "movimientos"} · ${itemAnio.mesesCubiertos} ${if (itemAnio.mesesCubiertos == 1) "mes" else "meses"}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "+${currencyFormat.format(itemAnio.ahorroAnual)}",
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (itemAnio.ahorroAnual > 0.0) colorAhorroOscuro else MaterialTheme.colorScheme.outline
                                            )
                                            Text(
                                                text = "Media: ${currencyFormat.format(itemAnio.mediaMensualAnio)}/mes",
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                        // Resumen KPI (Total, Media mensual, Mejor mes)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = colorAhorro.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, colorAhorro.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = labelTotal,
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = currencyFormat.format(totalAcumulado),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorAhorroOscuro
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(colorAhorro.copy(alpha = 0.25f))
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Media / mes",
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = currencyFormat.format(mediaMensual),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(colorAhorro.copy(alpha = 0.25f))
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Mejor mes",
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = mejorMes?.let { currencyCompactFormat.format(it.ahorroMes) } ?: "-",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorAhorro
                                    )
                                    if (mejorMes != null) {
                                        Text(
                                            text = mejorMes.etiquetaCorta,
                                            fontSize = 9.5.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }

                        // Detalle del mes seleccionado en el gráfico
                        val puntoActivo = puntos.getOrNull(indiceSeleccionado)
                        if (puntoActivo != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = puntoActivo.etiquetaLarga,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${puntoActivo.cantidadMovimientos} ${if (puntoActivo.cantidadMovimientos == 1) "movimiento" else "movimientos"}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        val valorPrincipalActivo = when {
                                            usarAcumulado -> puntoActivo.ahorroAcumulado
                                            usarSuavizado -> valores.getOrElse(indiceSeleccionado) { puntoActivo.ahorroMes }
                                            else -> puntoActivo.ahorroMes
                                        }
                                        Text(
                                            text = currencyFormat.format(valorPrincipalActivo),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorAhorroOscuro
                                        )
                                        if (usarSuavizado) {
                                            Text(
                                                text = "Suavizado · Real: ${currencyFormat.format(puntoActivo.ahorroMes)}",
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else if (mostrarAcumulado) {
                                            Text(
                                                text = if (usarAcumulado) {
                                                    "Mes: ${currencyFormat.format(puntoActivo.ahorroMes)}"
                                                } else {
                                                    "Acum.: ${currencyFormat.format(puntoActivo.ahorroAcumulado)}"
                                                },
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Gráfico temporal (línea + área con eje Y, scroll horizontal y zoom por pinza)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp, top = 8.dp, end = 10.dp, bottom = 10.dp)
                            ) {
                                // Barra superior discreta con botón de suavizado (en Ahorro mensual), ayuda de zoom y restablecer
                                if (puntos.size >= 2) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 4.dp, end = 2.dp, bottom = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (permitirSuavizado && !usarAcumulado) {
                                            Surface(
                                                onClick = { suavizadoActivo = !suavizadoActivo },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (suavizadoActivo) colorAhorro.copy(alpha = 0.18f)
                                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                                border = BorderStroke(
                                                    width = if (suavizadoActivo) 1.2.dp else 0.75.dp,
                                                    color = if (suavizadoActivo) colorAhorro else MaterialTheme.colorScheme.outlineVariant
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.ShowChart,
                                                        contentDescription = null,
                                                        tint = if (suavizadoActivo) colorAhorroOscuro else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = if (suavizadoActivo) "Suavizado ✓" else "Suavizar",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = if (suavizadoActivo) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (suavizadoActivo) colorAhorroOscuro else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        } else {
                                            Text(
                                                text = "Pellizca para hacer zoom horizontal",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }

                                        if (abs(zoomHorizontal - 1f) > 0.03f) {
                                            Surface(
                                                onClick = { zoomHorizontal = 1f },
                                                shape = RoundedCornerShape(6.dp),
                                                color = colorAhorro.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = "${(zoomHorizontal * 100).roundToInt()}% · Restablecer",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colorAhorroOscuro,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        } else if (permitirSuavizado && !usarAcumulado) {
                                            Text(
                                                text = "Pellizca para zoom",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }
                                }

                                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                    val yAxisWidthDp = 54.dp
                                    val yAxisSpacerDp = 6.dp
                                    val viewportWidthDp = (maxWidth - yAxisWidthDp - yAxisSpacerDp).coerceAtLeast(1.dp)
                                    val baseWidthDp = maxOf(viewportWidthDp, (puntos.size * 54).dp)
                                    val minZoom = (viewportWidthDp.value / baseWidthDp.value).coerceIn(0.05f, 1f)
                                    val maxZoom = 4.0f
                                    val anchoGraficoDp = (baseWidthDp * zoomHorizontal).coerceAtLeast(viewportWidthDp)

                                    val density = LocalDensity.current
                                    val viewportWidthPx = with(density) { viewportWidthDp.toPx() }
                                    val totalWidthPx = with(density) { anchoGraficoDp.toPx() }

                                    val maxValorObjetivo by remember(valores, usarEscalaYDinamica, maxValorGlobal, viewportWidthPx, totalWidthPx) {
                                        derivedStateOf {
                                            if (usarEscalaYDinamica) {
                                                calcularTopeEjeYVisible(
                                                    valores = valores,
                                                    scrollPx = chartScrollState.value.toFloat(),
                                                    viewportWidthPx = viewportWidthPx,
                                                    totalWidthPx = totalWidthPx
                                                )
                                            } else {
                                                maxValorGlobal
                                            }
                                        }
                                    }
                                    val maxValorAnimado by animateFloatAsState(
                                        targetValue = maxValorObjetivo.toFloat(),
                                        animationSpec = tween(durationMillis = 200),
                                        label = "maxValorEjeYEvolucion"
                                    )
                                    val maxValorEjeY = maxValorAnimado.toDouble().coerceAtLeast(1.0)

                                    LaunchedEffect(anchoGraficoDp, pendingScrollTarget) {
                                        val target = pendingScrollTarget
                                        if (target != null) {
                                            chartScrollState.scrollTo(target.coerceIn(0, chartScrollState.maxValue))
                                            pendingScrollTarget = null
                                        }
                                    }

                                    val anchoPorMesDp = anchoGraficoDp.value / puntos.size.coerceAtLeast(1)
                                    val modoEscalaEjeX = determinarModoEscalaEjeX(anchoPorMesDp)
                                    val bloquesAnio = remember(puntos) { agruparBloquesAnioEjeX(puntos) }

                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        // Eje Y a la izquierda (dinámico según los datos visibles en Ahorro mensual)
                                        Column(
                                            modifier = Modifier
                                                .width(yAxisWidthDp)
                                                .height(170.dp),
                                            verticalArrangement = Arrangement.SpaceBetween,
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text(
                                                text = currencyCompactFormat.format(maxValorEjeY),
                                                fontSize = 9.5.sp,
                                                color = MaterialTheme.colorScheme.outline,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = currencyCompactFormat.format(maxValorEjeY / 2.0),
                                                fontSize = 9.5.sp,
                                                color = MaterialTheme.colorScheme.outline,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = currencyCompactFormat.format(0.0),
                                                fontSize = 9.5.sp,
                                                color = MaterialTheme.colorScheme.outline,
                                                maxLines = 1
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(yAxisSpacerDp))

                                        // Área del gráfico con detección de pinza (2 dedos) para zoom horizontal y scroll (1 dedo)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .pointerInput(minZoom, maxZoom, puntos.size) {
                                                    if (puntos.size < 2) return@pointerInput
                                                    awaitEachGesture {
                                                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                                        do {
                                                            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                                            val pressedChanges = event.changes.filter { it.pressed }
                                                            if (pressedChanges.size >= 2) {
                                                                val zoomChange = event.calculateZoom()
                                                                if (zoomChange != 1f && zoomChange.isFinite()) {
                                                                    val oldZoom = zoomHorizontal
                                                                    val newZoom = calcularZoomHorizontalAhorro(
                                                                        zoomActual = oldZoom,
                                                                        factorPinza = zoomChange,
                                                                        minZoom = minZoom,
                                                                        maxZoom = maxZoom
                                                                    )
                                                                    if (newZoom != oldZoom) {
                                                                        val centroid = event.calculateCentroid(useCurrent = false)
                                                                        val centroidX = if (centroid.isSpecified) centroid.x else size.width / 2f
                                                                        pendingScrollTarget = calcularScrollTrasZoomHorizontal(
                                                                            scrollActual = chartScrollState.value.toFloat(),
                                                                            centroideX = centroidX,
                                                                            zoomAnterior = oldZoom,
                                                                            zoomNuevo = newZoom
                                                                        )
                                                                        zoomHorizontal = newZoom
                                                                    }
                                                                }
                                                                pressedChanges.forEach { it.consume() }
                                                            }
                                                        } while (event.changes.any { it.pressed })
                                                    }
                                                }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(chartScrollState)
                                            ) {
                                                Column(modifier = Modifier.width(anchoGraficoDp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(170.dp)
                                                    ) {
                                                        Canvas(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .clipToBounds()
                                                        ) {
                                                            val padTop = 14.dp.toPx()
                                                            val padBottom = 10.dp.toPx()
                                                            val padX = 20.dp.toPx()
                                                            val usableHeight = (size.height - padTop - padBottom).coerceAtLeast(1f)
                                                            val usableWidth = (size.width - padX * 2).coerceAtLeast(1f)

                                                            // Líneas horizontales de referencia (100%, 50%, 0%)
                                                            listOf(0f, 0.5f, 1f).forEach { frac ->
                                                                val y = padTop + usableHeight * frac
                                                                drawLine(
                                                                    color = gridLineColor,
                                                                    start = Offset(0f, y),
                                                                    end = Offset(size.width, y),
                                                                    strokeWidth = 1.dp.toPx()
                                                                )
                                                            }

                                                            val coords = valores.mapIndexed { idx, value ->
                                                                val x = if (valores.size == 1) {
                                                                    size.width / 2f
                                                                } else {
                                                                    padX + (usableWidth * idx / (valores.size - 1).toFloat())
                                                                }
                                                                val ratio = (value / maxValorEjeY).toFloat().coerceAtLeast(0f)
                                                                val y = padTop + usableHeight * (1f - ratio)
                                                                Offset(x, y)
                                                            }

                                                            val baseY = padTop + usableHeight

                                                            if (coords.size >= 2) {
                                                                // Área rellena con degradado bajo la línea
                                                                val areaPath = Path().apply {
                                                                    moveTo(coords.first().x, baseY)
                                                                    coords.forEach { pt -> lineTo(pt.x, pt.y) }
                                                                    lineTo(coords.last().x, baseY)
                                                                    close()
                                                                }
                                                                drawPath(
                                                                    path = areaPath,
                                                                    brush = Brush.verticalGradient(
                                                                        colors = listOf(
                                                                            colorAhorro.copy(alpha = 0.28f),
                                                                            colorAhorro.copy(alpha = 0.02f)
                                                                        ),
                                                                        startY = padTop,
                                                                        endY = baseY
                                                                    )
                                                                )

                                                                // Línea de evolución temporal
                                                                val linePath = Path().apply {
                                                                    moveTo(coords.first().x, coords.first().y)
                                                                    for (i in 1 until coords.size) {
                                                                        lineTo(coords[i].x, coords[i].y)
                                                                    }
                                                                }
                                                                drawPath(
                                                                    path = linePath,
                                                                    color = colorAhorro,
                                                                    style = Stroke(
                                                                        width = 2.8.dp.toPx(),
                                                                        cap = StrokeCap.Round,
                                                                        join = StrokeJoin.Round
                                                                    )
                                                                )
                                                            } else if (coords.size == 1) {
                                                                // Un solo mes: línea vertical hasta el punto
                                                                drawLine(
                                                                    color = colorAhorro.copy(alpha = 0.35f),
                                                                    start = Offset(coords[0].x, baseY),
                                                                    end = coords[0],
                                                                    strokeWidth = 6.dp.toPx(),
                                                                    cap = StrokeCap.Round
                                                                )
                                                            }

                                                            // Línea guía vertical en el mes seleccionado
                                                            coords.getOrNull(indiceSeleccionado)?.let { sel ->
                                                                drawLine(
                                                                    color = colorAhorro.copy(alpha = 0.35f),
                                                                    start = Offset(sel.x, padTop),
                                                                    end = Offset(sel.x, baseY),
                                                                    strokeWidth = 1.2.dp.toPx()
                                                                )
                                                            }

                                                            // Puntos de cada mes
                                                            coords.forEachIndexed { idx, pt ->
                                                                val isSel = idx == indiceSeleccionado
                                                                val colorPunto = if (isSel) colorAhorroOscuro else colorAhorro
                                                                if (isSel) {
                                                                    drawCircle(
                                                                        color = colorPunto.copy(alpha = 0.22f),
                                                                        radius = 9.dp.toPx(),
                                                                        center = pt
                                                                    )
                                                                }
                                                                drawCircle(
                                                                    color = surfaceColor,
                                                                    radius = if (isSel) 5.5.dp.toPx() else 4.dp.toPx(),
                                                                    center = pt
                                                                )
                                                                drawCircle(
                                                                    color = colorPunto,
                                                                    radius = if (isSel) 4.dp.toPx() else 2.8.dp.toPx(),
                                                                    center = pt
                                                                )
                                                            }
                                                        }

                                                        // Zonas pulsables transparentes sobre cada mes del gráfico
                                                        Row(modifier = Modifier.fillMaxSize()) {
                                                            puntos.forEachIndexed { idx, _ ->
                                                                Box(
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .fillMaxHeight()
                                                                        .clickable { indiceSeleccionado = idx }
                                                                )
                                                            }
                                                        }
                                                    }

                                                    // Etiquetas del eje X: solo años cuando el zoom está muy alejado, meses al acercar
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    if (modoEscalaEjeX == ModoEscalaEjeX.SOLO_ANIOS) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            bloquesAnio.forEachIndexed { idxBloque, bloque ->
                                                                val contieneSeleccionado = indiceSeleccionado in bloque.indiceInicio until (bloque.indiceInicio + bloque.cantidadMeses)
                                                                if (idxBloque > 0) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .width(1.dp)
                                                                            .height(12.dp)
                                                                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                                                                    )
                                                                }
                                                                val anchoBloqueDp = bloque.cantidadMeses * anchoPorMesDp
                                                                val textoAnio = if (anchoBloqueDp < 28f && bloque.anio.length == 4) {
                                                                    "'${bloque.anio.takeLast(2)}"
                                                                } else {
                                                                    bloque.anio
                                                                }
                                                                Text(
                                                                    text = textoAnio,
                                                                    fontSize = 10.5.sp,
                                                                    fontWeight = if (contieneSeleccionado) FontWeight.Bold else FontWeight.Medium,
                                                                    color = if (contieneSeleccionado) colorAhorroOscuro else MaterialTheme.colorScheme.outline,
                                                                    textAlign = TextAlign.Center,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    modifier = Modifier
                                                                        .weight(bloque.cantidadMeses.toFloat())
                                                                        .clickable {
                                                                            indiceSeleccionado = (bloque.indiceInicio + bloque.cantidadMeses / 2)
                                                                                .coerceIn(0, puntos.lastIndex)
                                                                        }
                                                                )
                                                            }
                                                        }
                                                    } else {
                                                        Row(modifier = Modifier.fillMaxWidth()) {
                                                            puntos.forEachIndexed { idx, punto ->
                                                                val isSel = idx == indiceSeleccionado
                                                                val textoMes = if (modoEscalaEjeX == ModoEscalaEjeX.MESES_CORTOS) {
                                                                    punto.etiquetaCorta.substringBefore(" ")
                                                                } else {
                                                                    punto.etiquetaCorta
                                                                }
                                                                Text(
                                                                    text = textoMes,
                                                                    fontSize = 9.5.sp,
                                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                                                    color = if (isSel) colorAhorroOscuro else MaterialTheme.colorScheme.outline,
                                                                    textAlign = TextAlign.Center,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .clickable { indiceSeleccionado = idx }
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Listado cronológico inverso por mes
                        Text(
                            text = "Desglose por mes",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        puntos.indices.reversed().forEach { idx ->
                            val punto = puntos[idx]
                            val isSel = idx == indiceSeleccionado
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { indiceSeleccionado = idx },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) colorAhorro.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSel) 1.5.dp else 1.dp,
                                    color = if (isSel) colorAhorro else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = punto.etiquetaLarga,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${punto.cantidadMovimientos} ${if (punto.cantidadMovimientos == 1) "movimiento" else "movimientos"}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "+${currencyFormat.format(punto.ahorroMes)}",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (punto.ahorroMes > 0.0) colorAhorroOscuro else MaterialTheme.colorScheme.outline
                                        )
                                        if (mostrarAcumulado) {
                                            Text(
                                                text = "Acum.: ${currencyFormat.format(punto.ahorroAcumulado)}",
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cerrar", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun NuevoGastoDialog(
    categoriasGasto: List<String> = categoriasDisponibles,
    categoriasIngreso: List<String> = categoriasIngresoDefault,
    onDismiss: () -> Unit,
    onGuardar: (concepto: String, monto: Double, categoria: String, tipo: TipoTransaccion, descripcion: String?) -> Unit
) {
    var concepto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var montoTexto by remember { mutableStateOf("") }
    var esIngresoSeleccionado by remember { mutableStateOf(false) }

    val categoriasActuales = if (esIngresoSeleccionado) categoriasIngreso else categoriasGasto
    var categoriaSeleccionada by remember { mutableStateOf(categoriasActuales.firstOrNull() ?: "Otros") }
    var errorTexto by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(esIngresoSeleccionado, categoriasActuales) {
        if (categoriaSeleccionada !in categoriasActuales) {
            categoriaSeleccionada = categoriasActuales.firstOrNull() ?: "Otros"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (esIngresoSeleccionado) "Nuevo Ingreso" else "Nuevo Gasto", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Selector de Tipo: Gasto o Ingreso
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !esIngresoSeleccionado,
                        onClick = { esIngresoSeleccionado = false },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Filled.TrendingDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Gasto") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = esIngresoSeleccionado,
                        onClick = { esIngresoSeleccionado = true },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Ingreso") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = concepto,
                    onValueChange = { concepto = it },
                    label = { Text("Concepto") },
                    placeholder = { Text(if (esIngresoSeleccionado) "Ej: Nómina" else "Ej: Supermercado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción (opcional)") },
                    placeholder = { Text("Añade una descripción personalizada") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = montoTexto,
                    onValueChange = { montoTexto = it },
                    label = { Text("Monto") },
                    placeholder = { Text("Ej: 24.50") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Categoría",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categoriasActuales) { cat ->
                        FilterChip(
                            selected = categoriaSeleccionada == cat,
                            onClick = { categoriaSeleccionada = cat },
                            label = { Text(cat, fontSize = 12.sp) }
                        )
                    }
                }

                if (errorTexto != null) {
                    Text(
                        text = errorTexto ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val monto = montoTexto.replace(',', '.').toDoubleOrNull()
                    if (concepto.isBlank()) {
                        errorTexto = "El concepto no puede estar vacío"
                    } else if (monto == null || monto <= 0.0) {
                        errorTexto = "Introduce un monto válido mayor que 0"
                    } else {
                        val tipo = if (esIngresoSeleccionado) TipoTransaccion.INGRESO else TipoTransaccion.GASTO
                        onGuardar(concepto, monto, categoriaSeleccionada, tipo, descripcion.trim().ifEmpty { null })
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

/**
 * Diálogo para seleccionar un icono de la lista de todos los iconos disponibles en el catálogo.
 */
@Composable
fun SelectorIconoDialog(
    categoria: String,
    esGasto: Boolean,
    iconoActualId: String?,
    onIconoSeleccionado: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    var queryBusqueda by remember { mutableStateOf("") }
    val iconosDelTipo = remember(esGasto) { CatalogoIconos.iconosParaTipo(esGasto) }
    val gruposDelTipo = remember(esGasto) { CatalogoIconos.gruposParaTipo(esGasto) }
    var grupoSeleccionado by remember(esGasto) { mutableStateOf("Todos") }

    val iconosFiltrados = remember(iconosDelTipo, queryBusqueda, grupoSeleccionado) {
        iconosDelTipo.filter { item ->
            val coincideGrupo = grupoSeleccionado == "Todos" || item.grupo.equals(grupoSeleccionado, ignoreCase = true)
            val coincideTexto = queryBusqueda.isBlank() ||
                item.nombre.contains(queryBusqueda, ignoreCase = true) ||
                item.tags.any { it.contains(queryBusqueda.trim().lowercase()) }
            coincideGrupo && coincideTexto
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .padding(horizontal = 12.dp),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Seleccionar icono",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Categoría: $categoria • Iconos de ${if (esGasto) "Gastos" else "Ingresos"}",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Buscador de iconos
                OutlinedTextField(
                    value = queryBusqueda,
                    onValueChange = { queryBusqueda = it },
                    placeholder = {
                        Text(
                            text = if (esGasto) "Buscar icono de gasto (coche, café, gym...)" else "Buscar icono de ingreso (nómina, bizum, intereses...)",
                            fontSize = 12.sp
                        )
                    },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        if (queryBusqueda.isNotEmpty()) {
                            IconButton(onClick = { queryBusqueda = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                )

                // Chips de grupos de iconos
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(gruposDelTipo) { grupo ->
                        val isSelected = grupo == grupoSeleccionado
                        FilterChip(
                            selected = isSelected,
                            onClick = { grupoSeleccionado = grupo },
                            label = { Text(grupo, fontSize = 11.sp) },
                            modifier = Modifier.height(28.dp)
                        )
                    }
                }

                // Grid con todos los iconos
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 340.dp)
                ) {
                    if (iconosFiltrados.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No se encontraron iconos para \"$queryBusqueda\"",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 58.dp),
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(iconosFiltrados, key = { it.id }) { item ->
                                val isSelected = item.id.equals(iconoActualId, ignoreCase = true)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onIconoSeleccionado(item.id) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) item.color.copy(alpha = 0.22f)
                                            else item.color.copy(alpha = 0.08f),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 0.5.dp,
                                        color = if (isSelected) item.color
                                                else item.color.copy(alpha = 0.35f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.nombre,
                                            tint = item.color,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            text = item.nombre,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = if (isSelected) item.color else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onIconoSeleccionado(null) }) {
                Text("Restablecer por defecto", fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", fontSize = 12.sp)
            }
        }
    )
}

/**
 * Diálogo de configuración para visualizar y modificar las categorías de gastos e ingresos
 */
@Composable
fun ConfiguracionCategoriasDialog(
    viewModel: GastosViewModel,
    onDismiss: () -> Unit
) {
    val categoriasGasto by viewModel.categoriasGasto.collectAsState()
    val categoriasIngreso by viewModel.categoriasIngreso.collectAsState()
    val iconosGasto by viewModel.iconosCategoriasGasto.collectAsState()
    val iconosIngreso by viewModel.iconosCategoriasIngreso.collectAsState()
    val palabrasClaveGasto by viewModel.palabrasClaveGasto.collectAsState()
    val palabrasClaveIngreso by viewModel.palabrasClaveIngreso.collectAsState()
    val enmascararActivado by viewModel.enmascarar.collectAsState()
    var pestanaSeleccionada by remember { mutableStateOf(0) } // 0 = Gastos, 1 = Ingresos
    var nuevoNombre by remember { mutableStateOf("") }
    var categoriaEnEdicion by remember { mutableStateOf<String?>(null) }
    var textoEdicion by remember { mutableStateOf("") }
    var categoriaEditandoPalabras by remember { mutableStateOf<String?>(null) }
    var textoPalabrasEdicion by remember { mutableStateOf("") }
    var categoriaParaIcono by remember { mutableStateOf<String?>(null) }
    var showSelectorIconos by remember { mutableStateOf(false) }
    var showDialogRecalcular by remember { mutableStateOf(false) }
    var categoriaParaGuardar by remember { mutableStateOf<Triple<String, Boolean, String>?>(null) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    val esGasto = pestanaSeleccionada == 0
    val listaActual = if (esGasto) categoriasGasto else categoriasIngreso
    val mapaPalabrasActual = if (esGasto) palabrasClaveGasto else palabrasClaveIngreso
    val mapaIconosActual = if (esGasto) iconosGasto else iconosIngreso

    if (showSelectorIconos && categoriaParaIcono != null) {
        val cat = categoriaParaIcono!!
        SelectorIconoDialog(
            categoria = cat,
            esGasto = esGasto,
            iconoActualId = mapaIconosActual[cat],
            onIconoSeleccionado = { iconId ->
                viewModel.guardarIconoCategoria(cat, esGasto, iconId)
                showSelectorIconos = false
                categoriaParaIcono = null
            },
            onDismiss = {
                showSelectorIconos = false
                categoriaParaIcono = null
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 12.dp),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Configuración",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Opción para enmascarar datos dividiéndolos entre un valor aleatorio (3-12)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = if (enmascararActivado) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        0.5.dp,
                        if (enmascararActivado) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (enmascararActivado) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = if (enmascararActivado) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Enmascarar",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = if (enmascararActivado) "Activo: valores reales ocultos"
                                               else "Ocultar valores reales",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                            Switch(
                                checked = enmascararActivado,
                                onCheckedChange = { viewModel.toggleEnmascarar(it) }
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Text(
                    text = "Gestión de Categorías",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Selector de pestañas: Gastos vs Ingresos
                TabRow(selectedTabIndex = pestanaSeleccionada) {
                    Tab(
                        selected = pestanaSeleccionada == 0,
                        onClick = {
                            pestanaSeleccionada = 0
                            categoriaEnEdicion = null
                            categoriaEditandoPalabras = null
                            showDialogRecalcular = false
                            categoriaParaGuardar = null
                            mensajeError = null
                        },
                        text = { Text("Gastos (${categoriasGasto.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = if (pestanaSeleccionada == 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    Tab(
                        selected = pestanaSeleccionada == 1,
                        onClick = {
                            pestanaSeleccionada = 1
                            categoriaEnEdicion = null
                            categoriaEditandoPalabras = null
                            showDialogRecalcular = false
                            categoriaParaGuardar = null
                            mensajeError = null
                        },
                        text = { Text("Ingresos (${categoriasIngreso.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = if (pestanaSeleccionada == 1) Color(0xFF047857) else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }

                // Sección para añadir nueva categoría
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nuevoNombre,
                        onValueChange = {
                            nuevoNombre = it
                            mensajeError = null
                        },
                        label = { Text("Nueva categoría", fontSize = 12.sp) },
                        placeholder = { Text(if (esGasto) "Ej: Mascotas" else "Ej: Inversión", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (nuevoNombre.isBlank()) {
                                mensajeError = "El nombre no puede estar vacío"
                                return@IconButton
                            }
                            val agregada = if (esGasto) {
                                viewModel.agregarCategoriaGasto(nuevoNombre)
                            } else {
                                viewModel.agregarCategoriaIngreso(nuevoNombre)
                            }
                            if (agregada) {
                                nuevoNombre = ""
                                mensajeError = null
                            } else {
                                mensajeError = "Esta categoría ya existe"
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Añadir categoría",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                if (mensajeError != null) {
                    Text(
                        text = mensajeError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Text(
                    text = "Categorías activas (${listaActual.size}):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Lista de categorías con opciones de visualizar, editar y eliminar
                listaActual.forEach { cat ->
                    val isEditingThis = categoriaEnEdicion == cat
                    val isEditingPalabras = categoriaEditandoPalabras == cat
                    val palabras = mapaPalabrasActual[cat] ?: emptyList()

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isEditingThis) {
                                // Modo edición del nombre de la categoría
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = textoEdicion,
                                        onValueChange = { textoEdicion = it },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            val exito = if (esGasto) {
                                                viewModel.modificarCategoriaGasto(cat, textoEdicion)
                                            } else {
                                                viewModel.modificarCategoriaIngreso(cat, textoEdicion)
                                            }
                                            if (exito) {
                                                categoriaEnEdicion = null
                                                textoEdicion = ""
                                                mensajeError = null
                                            } else {
                                                mensajeError = "Nombre no válido o duplicado"
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Guardar",
                                            tint = Color(0xFF047857),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            categoriaEnEdicion = null
                                            textoEdicion = ""
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Cancelar",
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            } else {
                                // Modo visualización del encabezado de la categoría
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(colorCategoria(cat, !esGasto).copy(alpha = 0.15f))
                                                .clickable {
                                                    categoriaParaIcono = cat
                                                    showSelectorIconos = true
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = iconoCategoria(cat, !esGasto, mapaIconosActual[cat]),
                                                contentDescription = "Cambiar icono de $cat",
                                                tint = colorCategoria(cat, !esGasto),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = cat,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        // Botón Cambiar icono
                                        IconButton(
                                            onClick = {
                                                categoriaParaIcono = cat
                                                showSelectorIconos = true
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Palette,
                                                contentDescription = "Cambiar icono de $cat",
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        // Botón Modificar / Editar nombre
                                        IconButton(
                                            onClick = {
                                                categoriaEnEdicion = cat
                                                textoEdicion = cat
                                                mensajeError = null
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Modificar $cat",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        // Botón Eliminar categoría
                                        IconButton(
                                            onClick = {
                                                if (esGasto) {
                                                    viewModel.eliminarCategoriaGasto(cat)
                                                } else {
                                                    viewModel.eliminarCategoriaIngreso(cat)
                                                }
                                            },
                                            enabled = listaActual.size > 1,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Eliminar $cat",
                                                tint = if (listaActual.size > 1) MaterialTheme.colorScheme.error.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Sección de palabras clave para auto-clasificación
                            if (isEditingPalabras) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Palabras clave para auto-clasificación (separadas por comas):",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    OutlinedTextField(
                                        value = textoPalabrasEdicion,
                                        onValueChange = { textoPalabrasEdicion = it },
                                        placeholder = { Text("ej: repsol, cepsa, gasolina", fontSize = 12.sp) },
                                        textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                        modifier = Modifier.fillMaxWidth(),
                                        maxLines = 3
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = {
                                                categoriaEditandoPalabras = null
                                                textoPalabrasEdicion = ""
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("Cancelar", fontSize = 12.sp)
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Button(
                                            onClick = {
                                                categoriaParaGuardar = Triple(cat, esGasto, textoPalabrasEdicion)
                                                showDialogRecalcular = true
                                            },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                                        ) {
                                            Text("Guardar", fontSize = 12.sp)
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Palabras clave:",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = if (palabras.isEmpty()) "(Sin palabras clave asignadas)" else palabras.joinToString(", "),
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                                color = if (palabras.isEmpty()) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontStyle = if (palabras.isEmpty()) FontStyle.Italic else FontStyle.Normal
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                categoriaEditandoPalabras = cat
                                                textoPalabrasEdicion = palabras.joinToString(", ")
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Editar palabras clave de $cat",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                TextButton(
                    onClick = {
                        viewModel.restaurarCategoriasPorDefecto()
                        categoriaEnEdicion = null
                        categoriaEditandoPalabras = null
                        showDialogRecalcular = false
                        categoriaParaGuardar = null
                        mensajeError = null
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Restablecer categorías predeterminadas", fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )

    if (showDialogRecalcular && categoriaParaGuardar != null) {
        val (catGuardar, esGastoGuardar, textoGuardar) = categoriaParaGuardar!!
        AlertDialog(
            onDismissRequest = {
                showDialogRecalcular = false
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Category,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "Aplicar a movimientos existentes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    text = "¿Deseas asignar la categoría \"$catGuardar\" a los movimientos ya guardados que contengan estas palabras clave?\n\n(A los movimientos que ya tengan esta categoría no se les quitará aunque no coincidan).",
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.guardarPalabrasClave(catGuardar, esGastoGuardar, textoGuardar)
                        viewModel.aplicarCategoriaAExistentes(catGuardar, esGastoGuardar)
                        showDialogRecalcular = false
                        categoriaParaGuardar = null
                        categoriaEditandoPalabras = null
                        textoPalabrasEdicion = ""
                    }
                ) {
                    Text("Sí, aplicar")
                }
            },
            dismissButton = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            showDialogRecalcular = false
                        }
                    ) {
                        Text("Cancelar")
                    }
                    TextButton(
                        onClick = {
                            viewModel.guardarPalabrasClave(catGuardar, esGastoGuardar, textoGuardar)
                            showDialogRecalcular = false
                            categoriaParaGuardar = null
                            categoriaEditandoPalabras = null
                            textoPalabrasEdicion = ""
                        }
                    ) {
                        Text("No")
                    }
                }
            }
        )
    }
}

/**
 * Diálogo para modificar la categoría, descripción o eliminar un movimiento existente al hacer clic sobre él
 */
@Composable
fun ModificarCategoriaDialog(
    gasto: Gasto,
    categorias: List<String>,
    todosLosMovimientos: List<Gasto> = emptyList(),
    iconosMap: Map<String, String> = emptyMap(),
    onGuardar: (nuevaCategoria: String, nuevaDescripcion: String?, nuevaNota: String?, nuevosBizums: Set<Long>) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var categoriaSeleccionada by remember(gasto) { mutableStateOf(gasto.categoria) }
    var descripcionTexto by remember(gasto) { mutableStateOf(gasto.descripcion ?: "") }
    var notaTexto by remember(gasto) { mutableStateOf(gasto.nota ?: "") }
    var showEnlazarBizumsDialog by remember { mutableStateOf(false) }
    var bizumsEnlazadosIds by remember(gasto) { mutableStateOf(gasto.bizumsEnlazados.toSet()) }
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val bizumsEnRango = remember(gasto, todosLosMovimientos) {
        if (!gasto.esIngreso) {
            Gasto.buscarBizumsEnRango(gasto, todosLosMovimientos)
        } else {
            emptyList()
        }
    }

    if (showEnlazarBizumsDialog) {
        EnlazarBizumsDialog(
            gasto = gasto,
            todosLosMovimientos = todosLosMovimientos,
            seleccionadosIniciales = bizumsEnlazadosIds,
            onConfirmar = { seleccionados ->
                bizumsEnlazadosIds = seleccionados
                showEnlazarBizumsDialog = false
            },
            onDismiss = { showEnlazarBizumsDialog = false }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Modificar Movimiento",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar movimiento",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Ficha resumen del movimiento seleccionado
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = gasto.concepto,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${if (gasto.esIngreso) "Ingreso" else "Gasto"} • ${dateFormat.format(Date(gasto.fecha))}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = (if (gasto.esIngreso) "+" else "-") + currencyFormat.format(gasto.monto),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (gasto.esIngreso) Color(0xFF047857) else MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            text = "Categoría actual: ${gasto.categoria}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Mostrar gastos enlazados si es un ingreso
                if (gasto.esIngreso) {
                    val gastosEnlazados = remember(gasto.id, todosLosMovimientos) {
                        Gasto.buscarGastosEnlazados(gasto, todosLosMovimientos)
                    }
                    if (gastosEnlazados.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Link,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (gastosEnlazados.size == 1) "Gasto enlazado:" else "Gastos enlazados (${gastosEnlazados.size}):",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                for (gastoEnlazado in gastosEnlazados) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                                val desc = if (!gastoEnlazado.descripcion.isNullOrBlank()) gastoEnlazado.descripcion else gastoEnlazado.concepto
                                                Text(
                                                    text = desc,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${gastoEnlazado.categoria} • ${dateFormat.format(Date(gastoEnlazado.fecha))}",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.outline
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "-" + currencyFormat.format(gastoEnlazado.monto),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Campo para editar o añadir título
                OutlinedTextField(
                    value = descripcionTexto,
                    onValueChange = { descripcionTexto = it },
                    label = { Text("Título") },
                    placeholder = { Text("Añadir título personalizado...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Campo extra para editar o añadir descripción detallada
                OutlinedTextField(
                    value = notaTexto,
                    onValueChange = { notaTexto = it },
                    label = { Text("Descripción") },
                    placeholder = { Text("Añadir descripción o notas...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Selecciona una nueva categoría:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Categorías en cuadrícula de 2 columnas
                categorias.chunked(2).forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        fila.forEach { cat ->
                            val isSelected = cat.equals(categoriaSeleccionada, ignoreCase = true)
                            FilterChip(
                                selected = isSelected,
                                onClick = { categoriaSeleccionada = cat },
                                leadingIcon = {
                                    Icon(
                                        imageVector = iconoCategoria(cat, gasto.esIngreso, iconosMap[cat]),
                                        contentDescription = null,
                                        tint = colorCategoria(cat, gasto.esIngreso),
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (fila.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Opción para Enlazar Bizums (solo en tipos gasto, abajo del todo)
                if (!gasto.esIngreso) {
                    OutlinedButton(
                        onClick = { showEnlazarBizumsDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (bizumsEnlazadosIds.isNotEmpty()) "Bizums enlazados (${bizumsEnlazadosIds.size})" else "Enlazar bizums",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        if (bizumsEnRango.isNotEmpty() && bizumsEnlazadosIds.isEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${bizumsEnRango.size}",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    if (bizumsEnlazadosIds.isNotEmpty()) {
                        val totalEnlazados = todosLosMovimientos.filter { it.id in bizumsEnlazadosIds }.sumOf { it.monto }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${bizumsEnlazadosIds.size} ${if (bizumsEnlazadosIds.size == 1) "Bizum enlazado" else "Bizums enlazados"}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "+${currencyFormat.format(totalEnlazados)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF047857)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onGuardar(
                        categoriaSeleccionada,
                        descripcionTexto.trim().ifEmpty { null },
                        notaTexto.trim().ifEmpty { null },
                        if (!gasto.esIngreso) bizumsEnlazadosIds else emptySet()
                    )
                },
                enabled = categoriaSeleccionada.isNotBlank()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

/**
 * Diálogo para visualizar y enlazar múltiples ingresos de tipo Bizum encontrados en un rango de -10 a +30 días respecto al movimiento seleccionado.
 */
@Composable
fun EnlazarBizumsDialog(
    gasto: Gasto,
    todosLosMovimientos: List<Gasto>,
    seleccionadosIniciales: Set<Long> = emptySet(),
    onConfirmar: (Set<Long>) -> Unit = {},
    onDismiss: () -> Unit
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val (fechaDesde, fechaHasta) = remember(gasto.fecha) {
        val cal = Calendar.getInstance()
        cal.timeInMillis = gasto.fecha
        cal.add(Calendar.DAY_OF_YEAR, -10)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val desde = cal.timeInMillis

        cal.timeInMillis = gasto.fecha
        cal.add(Calendar.DAY_OF_YEAR, 30)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val hasta = cal.timeInMillis

        desde to hasta
    }

    val bizumsEncontrados = remember(gasto, todosLosMovimientos) {
        Gasto.buscarBizumsEnRango(gasto, todosLosMovimientos)
    }

    var bizumsSeleccionadosIds by remember { mutableStateOf(seleccionadosIniciales) }
    val seleccionadosList = remember(bizumsSeleccionadosIds, bizumsEncontrados) {
        bizumsEncontrados.filter { it.id in bizumsSeleccionadosIds }
    }
    val totalMontoSeleccionado = remember(seleccionadosList) {
        seleccionadosList.sumOf { it.monto }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Enlazar Bizums",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = if (bizumsEncontrados.isNotEmpty()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${bizumsEncontrados.size}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (bizumsEncontrados.isNotEmpty()) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.outline
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Ficha del movimiento seleccionado y rango de fechas
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Movimiento seleccionado:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = gasto.concepto,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f, fill = false),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = (if (gasto.esIngreso) "+" else "-") + currencyFormat.format(gasto.monto),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (gasto.esIngreso) Color(0xFF047857) else MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            text = "Fecha: ${dateFormat.format(Date(gasto.fecha))}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "Rango (-10 a +30 días): ${dateFormat.format(Date(fechaDesde))} — ${dateFormat.format(Date(fechaHasta))}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Resumen de selección múltiple
                if (bizumsSeleccionadosIds.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${bizumsSeleccionadosIds.size} ${if (bizumsSeleccionadosIds.size == 1) "Bizum seleccionado" else "Bizums seleccionados"}:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "+" + currencyFormat.format(totalMontoSeleccionado),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF047857)
                            )
                        }
                    }
                }

                if (bizumsEncontrados.isEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Sin Bizums disponibles",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "No se encontraron ingresos Bizum disponibles (sin enlazar y con importe menor o igual al gasto) en el rango de -10 a +30 días respecto a la fecha del movimiento.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ingresos Bizum disponibles (${bizumsEncontrados.size}):",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (bizumsEncontrados.size > 1) {
                            val todosSeleccionados = bizumsSeleccionadosIds.containsAll(bizumsEncontrados.map { it.id })
                            TextButton(
                                onClick = {
                                    bizumsSeleccionadosIds = if (todosSeleccionados) {
                                        emptySet()
                                    } else {
                                        bizumsEncontrados.map { it.id }.toSet()
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = if (todosSeleccionados) "Deseleccionar todos" else "Seleccionar todos",
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }

                    bizumsEncontrados.forEach { bizum ->
                        val diffDias = Gasto.calcularDiferenciaDias(gasto.fecha, bizum.fecha)
                        val badgeTexto = when {
                            diffDias == 0 -> "Mismo día"
                            diffDias > 0 -> "+$diffDias ${if (diffDias == 1) "día" else "días"}"
                            else -> "$diffDias ${if (diffDias == -1) "día" else "días"}"
                        }
                        val isSelected = bizum.id in bizumsSeleccionadosIds

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    bizumsSeleccionadosIds = if (isSelected) {
                                        bizumsSeleccionadosIds - bizum.id
                                    } else {
                                        bizumsSeleccionadosIds + bizum.id
                                    }
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.8.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f, fill = false),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = bizum.concepto,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "+" + currencyFormat.format(bizum.monto),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF047857)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dateFormat.format(Date(bizum.fecha)),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (diffDias == 0) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                                    ) {
                                        Text(
                                            text = badgeTexto,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (diffDias == 0) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                                if (!bizum.descripcion.isNullOrBlank()) {
                                    Text(
                                        text = "Nota: ${bizum.descripcion}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirmar(bizumsSeleccionadosIds) }) {
                Text(if (bizumsSeleccionadosIds.isNotEmpty()) "Aceptar (${bizumsSeleccionadosIds.size})" else "Aceptar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
