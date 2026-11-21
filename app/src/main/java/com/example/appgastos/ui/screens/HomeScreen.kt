package com.example.appgastos.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.appgastos.data.csv.CsvValidationResult
import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.ResumenMes
import com.example.appgastos.data.model.TipoTransaccion
import com.example.appgastos.ui.viewmodel.GastosViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val categoriasDisponibles = listOf("Alimentación", "Transporte", "Ocio", "Hogar", "Ahorro", "Otros")
val categoriasIngreso = listOf("Nómina", "Bizum", "Transferencia", "Devolución", "Ahorro", "Otros")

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

    val validationResult by viewModel.validationResult.collectAsState()
    val isValidating by viewModel.isValidating.collectAsState()
    val mensajeConfirmacion by viewModel.mensajeConfirmacion.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showResumenMesesDialog by remember { mutableStateOf(false) }
    var mesSeleccionado by remember { mutableStateOf("TODOS") } // "TODOS" o "yyyy-MM" (ej. "2026-11")
    var filtroTipo by remember { mutableStateOf("TODOS") } // "TODOS", "INGRESOS", "GASTOS", "NOMINAS", "AHORRO"

    // 1. Filtrar primero por el mes seleccionado
    val gastosDelMes = remember(gastos, mesSeleccionado) {
        if (mesSeleccionado == "TODOS") {
            gastos
        } else {
            gastos.filter { it.mesKey == mesSeleccionado }
        }
    }

    // 2. Filtrar a continuación por el tipo de transacción (Todos, Ingresos, Gastos, Nóminas, Ahorro)
    val gastosFiltrados = remember(gastosDelMes, filtroTipo) {
        when (filtroTipo) {
            "INGRESOS" -> gastosDelMes.filter { it.esIngreso }
            "GASTOS" -> gastosDelMes.filter { !it.esIngreso }
            "NOMINAS" -> gastosDelMes.filter { it.esNomina }
            "AHORRO" -> gastosDelMes.filter { it.esAhorro }
            else -> gastosDelMes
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
    val tituloPeriodo = remember(mesSeleccionado, resumenPorMeses) {
        if (mesSeleccionado == "TODOS") "Resumen General (Todos los meses)"
        else {
            val mes = resumenPorMeses.firstOrNull { it.mesKey == mesSeleccionado }
            "Resumen ${mes?.mesDisplay ?: mesSeleccionado}"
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
            TopAppBar(
                title = {
                    Text(
                        text = "App Gastos e Ingresos",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                actions = {
                    // Botón para vaciar / reiniciar base de datos si hay datos antiguos
                    if (gastos.isNotEmpty()) {
                        IconButton(
                            onClick = { showDeleteAllDialog = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Borrar todos los movimientos",
                                tint = MaterialTheme.colorScheme.onPrimary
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
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = "Importar CSV",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Importar CSV",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tarjeta de Resumen Financiero con Ingresos, Gastos y Nóminas del periodo seleccionado
            ResumenFinancieroCard(
                titulo = tituloPeriodo,
                totalIngresos = ingresosParaResumen,
                totalGastado = gastosParaResumen,
                totalNominas = nominasParaResumen,
                cantidadNominas = cantidadNominasParaResumen,
                totalAhorro = ahorroParaResumen,
                gastoNeto = gastoNetoParaResumen,
                ingresosNoNomina = ingresosNoNominaParaResumen
            )

            // Selector interactivo por Mes y acceso al Desglose Mensual
            if (gastos.isNotEmpty()) {
                val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Filtrar por Mes:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TextButton(
                        onClick = { showResumenMesesDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Ver meses (${resumenPorMeses.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Tira horizontal de selección de meses con el gasto acumulado en cada mes
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = mesSeleccionado == "TODOS",
                        onClick = { mesSeleccionado = "TODOS" },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Todos los meses", fontSize = 12.sp) }
                    )

                    resumenPorMeses.forEach { resumen ->
                        FilterChip(
                            selected = mesSeleccionado == resumen.mesKey,
                            onClick = { mesSeleccionado = resumen.mesKey },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = if (mesSeleccionado == resumen.mesKey) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "${resumen.mesDisplay}: -${currencyFormat.format(resumen.totalGastos)}",
                                    fontSize = 12.sp,
                                    fontWeight = if (mesSeleccionado == resumen.mesKey) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }

            // Cabecera de la sección de movimientos
            Text(
                text = "Historial de Movimientos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Filtros rápidos por Tipo (Todos / Ingresos / Gastos / Nóminas / Ahorro)
            if (gastosDelMes.isNotEmpty()) {
                val numIngresos = remember(gastosDelMes) { gastosDelMes.count { it.esIngreso } }
                val numGastos = remember(gastosDelMes) { gastosDelMes.count { !it.esIngreso } }
                val numNominas = remember(gastosDelMes) { gastosDelMes.count { it.esNomina } }
                val numAhorro = remember(gastosDelMes) { gastosDelMes.count { it.esAhorro } }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                        selected = filtroTipo == "GASTOS",
                        onClick = { filtroTipo = "GASTOS" },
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

            // Vista vacía o Contenido
            if (gastos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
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
            } else if (gastosFiltrados.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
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
                            text = if (filtroTipo == "NOMINAS") "No hay ninguna nómina para este periodo" else "No hay movimientos para este filtro",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            } else {
                // VISUALIZACIÓN EN TARJETAS (formato único)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(gastosFiltrados, key = { it.id }) { gasto ->
                        GastoItemCard(
                            gasto = gasto,
                            onDelete = { viewModel.eliminarGasto(gasto.id) }
                        )
                    }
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
            onDismiss = { showDialog = false },
            onGuardar = { concepto, monto, categoria, tipo ->
                viewModel.agregarGasto(concepto, monto, categoria, tipo)
                showDialog = false
            }
        )
    }

    // Diálogo de desglose de gastos por cada mes
    if (showResumenMesesDialog) {
        ResumenMesesDialog(
            resumenes = resumenPorMeses,
            mesSeleccionado = mesSeleccionado,
            onSeleccionarMes = { mesKey -> mesSeleccionado = mesKey },
            onDismiss = { showResumenMesesDialog = false }
        )
    }
}

/**
 * Tarjeta de Resumen Financiero con Ingresos, Gastos, Gasto Neto y Total Nóminas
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
    ingresosNoNomina: Double = 0.0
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
            // Título del periodo / mes
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))

            // Fila 1: Total Ingresos y Total Gastos
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricaResumenItem(
                    label = "Ingresos",
                    valor = "+${currencyFormat.format(totalIngresos)}",
                    icono = Icons.AutoMirrored.Filled.TrendingUp,
                    colorIcono = Color(0xFF047857),
                    fondoIcono = Color(0xFF10B981).copy(alpha = 0.2f),
                    colorValor = Color(0xFF047857),
                    modifier = Modifier.weight(1f)
                )

                MetricaResumenItem(
                    label = "Gastos",
                    valor = "-${currencyFormat.format(totalGastado)}",
                    icono = Icons.AutoMirrored.Filled.TrendingDown,
                    colorIcono = MaterialTheme.colorScheme.error,
                    fondoIcono = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                    colorValor = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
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
                    modifier = Modifier.weight(1f)
                )

                MetricaResumenItem(
                    label = "Gasto Neto",
                    valor = if (gastoNeto >= 0) "-${currencyFormat.format(gastoNeto)}" else "+${currencyFormat.format(kotlin.math.abs(gastoNeto))}",
                    icono = Icons.AutoMirrored.Filled.ReceiptLong,
                    colorIcono = if (gastoNeto >= 0) MaterialTheme.colorScheme.error else Color(0xFF047857),
                    fondoIcono = if (gastoNeto >= 0) MaterialTheme.colorScheme.error.copy(alpha = 0.15f) else Color(0xFF10B981).copy(alpha = 0.2f),
                    colorValor = if (gastoNeto >= 0) MaterialTheme.colorScheme.error else Color(0xFF047857),
                    modifier = Modifier.weight(1f),
                    onInfoClick = { showCalculoGastoNeto = !showCalculoGastoNeto }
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
    onInfoClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier,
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

fun colorCategoria(categoria: String, esIngreso: Boolean = false): Color {
    if (esIngreso && categoria.lowercase() != "ahorro") return Color(0xFF047857)
    return when (categoria.lowercase()) {
        "ahorro" -> Color(0xFF0D9488) // Teal / Verde azulado característico de Ahorro
        "alimentación", "comida" -> Color(0xFF10B981)
        "transporte" -> Color(0xFF0284C7)
        "ocio" -> Color(0xFF8B5CF6)
        "hogar" -> Color(0xFFF59E0B)
        else -> Color(0xFF6B7280)
    }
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

                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "⚖️ Importación al 50%: todos los importes se dividen entre 2",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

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
                                    if (item.importeOriginal != null) {
                                        Text(
                                            text = "orig. ${item.importeOriginal} (÷2)",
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
                    Text("Guardar (${resultado.newGastos.size}) nuevos en BD (÷2)")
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
fun GastoItemCard(gasto: Gasto, onDelete: () -> Unit) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val icono = iconoCategoria(gasto.categoria, gasto.esIngreso)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (gasto.esIngreso) Color(0xFFD1FAE5)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = gasto.categoria,
                        tint = if (gasto.esIngreso) Color(0xFF047857) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = gasto.concepto,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${if (gasto.esIngreso) "Ingreso" else "Gasto"} • ${gasto.categoria} • ${dateFormat.format(Date(gasto.fecha))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = (if (gasto.esIngreso) "+" else "-") + currencyFormat.format(gasto.monto),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (gasto.esIngreso) Color(0xFF047857) else MaterialTheme.colorScheme.error
                )

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

fun iconoCategoria(categoria: String, esIngreso: Boolean = false): ImageVector {
    val cat = categoria.lowercase()
    if (cat.contains("ahorro") || cat.contains("hucha")) {
        return Icons.Default.Savings
    }
    if (cat.contains("nomina") || cat.contains("nómina") || cat.contains("salario") || cat.contains("sueldo")) {
        return Icons.Default.Payments
    }
    if (esIngreso) return Icons.AutoMirrored.Filled.TrendingUp
    return when {
        cat.contains("aliment") || cat.contains("comida") -> Icons.Default.ShoppingBag
        cat.contains("transporte") -> Icons.Default.DirectionsCar
        cat.contains("ocio") -> Icons.Default.Movie
        cat.contains("hogar") -> Icons.Default.Home
        else -> Icons.Default.MoreHoriz
    }
}

@Composable
fun NuevoGastoDialog(
    onDismiss: () -> Unit,
    onGuardar: (concepto: String, monto: Double, categoria: String, tipo: TipoTransaccion) -> Unit
) {
    var concepto by remember { mutableStateOf("") }
    var montoTexto by remember { mutableStateOf("") }
    var esIngresoSeleccionado by remember { mutableStateOf(false) }
    var categoriaSeleccionada by remember { mutableStateOf(categoriasDisponibles.first()) }
    var errorTexto by remember { mutableStateOf<String?>(null) }

    val categoriasActuales = if (esIngresoSeleccionado) categoriasIngreso else categoriasDisponibles

    LaunchedEffect(esIngresoSeleccionado) {
        categoriaSeleccionada = categoriasActuales.first()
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
                        onGuardar(concepto, monto, categoriaSeleccionada, tipo)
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
 * Diálogo interactivo con desglose de gastos, ingresos y nóminas por cada mes
 */
@Composable
fun ResumenMesesDialog(
    resumenes: List<ResumenMes>,
    mesSeleccionado: String,
    onSeleccionarMes: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Gastos por cada Mes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            if (resumenes.isEmpty()) {
                Text("No hay movimientos registrados para agrupar por mes.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(resumenes, key = { it.mesKey }) { resumen ->
                        val isSelected = mesSeleccionado == resumen.mesKey

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = resumen.mesDisplay,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "${resumen.cantidadMovimientos} mov.",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Gastos:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                        Text(
                                            text = "-${currencyFormat.format(resumen.totalGastos)}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Column {
                                        Text("Gasto Neto:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                        Text(
                                            text = if (resumen.gastoNeto >= 0) "-${currencyFormat.format(resumen.gastoNeto)}" else "+${currencyFormat.format(kotlin.math.abs(resumen.gastoNeto))}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (resumen.gastoNeto >= 0) MaterialTheme.colorScheme.error else Color(0xFF047857)
                                        )
                                    }
                                    Column {
                                        Text("Ingresos:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                        Text(
                                            text = "+${currencyFormat.format(resumen.totalIngresos)}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF047857)
                                        )
                                    }
                                    if (resumen.totalNominas > 0) {
                                        Column {
                                            Text("Nóminas:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                            Text(
                                                text = "+${currencyFormat.format(resumen.totalNominas)}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF047857)
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        onSeleccionarMes(resumen.mesKey)
                                        onDismiss()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Text(if (isSelected) "Mes actualmente seleccionado" else "Ver movimientos de ${resumen.mesDisplay}")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
