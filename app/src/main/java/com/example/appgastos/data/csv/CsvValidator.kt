package com.example.appgastos.data.csv

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion
import java.math.BigDecimal
import java.math.RoundingMode
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

data class CsvValidationResult(
    val fileName: String,
    val isValid: Boolean,
    val iban: String?,
    val saldoDisponible: String?,
    val periodo: String?,
    val delimiter: Char,
    val accountHeaders: List<String>,
    val transactionHeaders: List<String>,
    val totalTransactions: Int,
    val validTransactions: Int,
    val previewTransactions: List<TransactionPreview>,
    val parsedGastos: List<Gasto>,
    val newGastos: List<Gasto> = emptyList(),
    val duplicateGastos: List<Gasto> = emptyList(),
    val errors: List<String>,
    val warnings: List<String>
)

data class TransactionPreview(
    val lineNumber: Int,
    val concepto: String,
    val fecha: String,
    val importe: String,
    val importeOriginal: String? = null,
    val saldo: String?,
    val esIngreso: Boolean,
    val yaExiste: Boolean = false
)

object CsvValidator {

    private val DATE_FORMATS = listOf(
        "dd/MM/yyyy",
        "d/M/yyyy",
        "dd-MM-yyyy",
        "d-M-yyyy",
        "yyyy-MM-dd",
        "dd.MM.yyyy",
        "dd/MM/yy",
        "d/M/yy"
    )

    fun validateCsv(
        context: Context,
        uri: Uri,
        existingGastos: List<Gasto> = emptyList(),
        palabrasClaveGasto: Map<String, List<String>>? = null,
        palabrasClaveIngreso: Map<String, List<String>>? = null
    ): CsvValidationResult {
        val fileName = getFileName(context, uri)
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val preview = mutableListOf<TransactionPreview>()
        val parsedGastosList = mutableListOf<Gasto>()
        val remainingForPreview = existingGastos.toMutableList()

        // 1. Leer los bytes del fichero
        val bytes = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (e: Exception) {
            return errorResult(fileName, "No se pudo leer el archivo: ${e.localizedMessage}")
        }

        if (bytes == null || bytes.isEmpty()) {
            return errorResult(fileName, "El archivo está vacío o no contiene datos")
        }

        // 2. Decodificar texto (detectar UTF-8 o ISO-8859-1 / Windows-1252)
        val text = decodeBytes(bytes)

        // 3. Separar en líneas no vacías
        val rawLines = text.lines()
            .map { it.trim().removePrefix("\uFEFF") } // Quita posible BOM
            .filter { it.isNotBlank() }

        if (rawLines.isEmpty()) {
            return errorResult(fileName, "El archivo no contiene texto legible")
        }

        // 4. Detectar delimitador (punto y coma ';' o coma ',')
        val sampleLine = rawLines.firstOrNull { it.contains(";") || it.contains(",") } ?: rawLines.first()
        val delimiter = if (sampleLine.count { it == ';' } >= sampleLine.count { it == ',' }) ';' else ','

        // 5. Búsqueda DINÁMICA de la cabecera de cuenta (con IBAN)
        val accountHeaderIndex = rawLines.indexOfFirst { line ->
            val norm = normalize(line)
            norm.contains("iban")
        }

        var detectedIban: String? = null
        var detectedSaldo: String? = null
        var detectedPeriodo: String? = null
        var accountHeaders: List<String> = emptyList()

        if (accountHeaderIndex != -1) {
            accountHeaders = parseCsvLine(rawLines[accountHeaderIndex], delimiter)
            val normalizedAccHeaders = accountHeaders.map { normalize(it) }

            // Datos de la cuenta (fila inmediatamente siguiente a la cabecera de cuenta)
            val dataIndex = accountHeaderIndex + 1
            if (dataIndex < rawLines.size) {
                val accountDataCols = parseCsvLine(rawLines[dataIndex], delimiter)
                val ibanIdx = normalizedAccHeaders.indexOfFirst { it.contains("iban") }
                val saldoIdx = normalizedAccHeaders.indexOfFirst { it.contains("saldo") }
                val periodoIdx = normalizedAccHeaders.indexOfFirst { it.contains("periodo") }

                if (ibanIdx in accountDataCols.indices) detectedIban = accountDataCols[ibanIdx]
                if (saldoIdx in accountDataCols.indices) detectedSaldo = accountDataCols[saldoIdx]
                if (periodoIdx in accountDataCols.indices) detectedPeriodo = accountDataCols[periodoIdx]
            }
        } else {
            errors.add("No se encontró la cabecera de cuenta con la columna 'IBAN'.")
        }

        // 6. Búsqueda DINÁMICA de la cabecera de movimientos (Concepto y [Importe o Monto])
        val transHeaderIndex = rawLines.indexOfFirst { line ->
            val norm = normalize(line)
            norm.contains("concepto") && (norm.contains("importe") || norm.contains("monto"))
        }

        if (transHeaderIndex == -1) {
            errors.add("No se encontró la cabecera de movimientos con las columnas obligatorias 'Concepto' e 'Importe'.")
            return CsvValidationResult(
                fileName = fileName,
                isValid = false,
                iban = detectedIban,
                saldoDisponible = detectedSaldo,
                periodo = detectedPeriodo,
                delimiter = delimiter,
                accountHeaders = accountHeaders,
                transactionHeaders = emptyList(),
                totalTransactions = 0,
                validTransactions = 0,
                previewTransactions = emptyList(),
                parsedGastos = emptyList(),
                errors = errors,
                warnings = warnings
            )
        }

        val transHeaderCols = parseCsvLine(rawLines[transHeaderIndex], delimiter)
        val normalizedTransHeaders = transHeaderCols.map { normalize(it) }

        val conceptoColIndex = normalizedTransHeaders.indexOfFirst { it.contains("concepto") || it.contains("descripcion") }
        val fechaColIndex = normalizedTransHeaders.indexOfFirst { it.contains("fecha") }
        val importeColIndex = normalizedTransHeaders.indexOfFirst { it.contains("importe") || it.contains("monto") }
        val saldoTransColIndex = normalizedTransHeaders.indexOfFirst { it.contains("saldo") }

        if (conceptoColIndex == -1) {
            errors.add("Falta la columna 'Concepto' en la cabecera de movimientos.")
        }
        if (fechaColIndex == -1) {
            errors.add("Falta la columna 'Fecha' en la cabecera de movimientos.")
        }
        if (importeColIndex == -1) {
            errors.add("Falta la columna 'Importe' en la cabecera de movimientos.")
        }

        // 7. Procesar las filas de transacciones (todo lo que viene después de la cabecera de movimientos)
        val transactionLines = rawLines.drop(transHeaderIndex + 1)
        var validTransactionsCount = 0

        if (transactionLines.isEmpty()) {
            errors.add("El archivo no contiene filas de movimientos después de la cabecera.")
        }

        for ((idx, line) in transactionLines.withIndex()) {
            val lineNumber = transHeaderIndex + 2 + idx
            val cols = parseCsvLine(line, delimiter)

            // Validar Concepto
            val concepto = if (conceptoColIndex in cols.indices) cols[conceptoColIndex] else ""
            if (concepto.isBlank()) {
                warnings.add("Línea $lineNumber omitida: Concepto vacío.")
                continue
            }

            // Validar Fecha
            val fecha = if (fechaColIndex in cols.indices) cols[fechaColIndex] else ""
            if (!isValidDate(fecha)) {
                warnings.add("Línea $lineNumber omitida: Formato de fecha no reconocido ('$fecha').")
                continue
            }

            // Validar Importe
            val importeStr = if (importeColIndex in cols.indices) cols[importeColIndex] else ""
            val parsedImporte = parseMonto(importeStr)
            if (parsedImporte == null) {
                warnings.add("Línea $lineNumber omitida: Importe no numérico ('$importeStr').")
                continue
            }

            val saldoStr = if (saldoTransColIndex in cols.indices) cols[saldoTransColIndex] else null

            // Movimiento válido
            validTransactionsCount++
            val fechaMillis = parseDateToMillis(fecha)
            val esIngreso = parsedImporte > 0
            val tipo = if (esIngreso) TipoTransaccion.INGRESO else TipoTransaccion.GASTO
            val montoPositivo = Math.abs(parsedImporte)
            val montoFinal = BigDecimal.valueOf(montoPositivo)
                .setScale(2, RoundingMode.HALF_UP)
                .toDouble()
            val categoriaFinal = if (esIngreso) {
                inferirCategoriaIngreso(concepto, palabrasClaveIngreso)
            } else {
                inferirCategoria(concepto, palabrasClaveGasto)
            }

            val nuevoGasto = Gasto(
                concepto = concepto,
                monto = montoFinal,
                categoria = categoriaFinal,
                fecha = fechaMillis,
                iban = detectedIban,
                tipo = tipo
            )
            parsedGastosList.add(nuevoGasto)

            val matchIndex = remainingForPreview.indexOfFirst { nuevoGasto.matches(it) }
            val yaExiste = matchIndex != -1
            if (yaExiste) {
                remainingForPreview.removeAt(matchIndex)
            }

            // Guardar para previsualización (hasta 12)
            if (preview.size < 12) {
                val currencyFormat = NumberFormat.getCurrencyInstance(Locale.getDefault())
                val importeStrPreview = (if (esIngreso) "+" else "-") + currencyFormat.format(montoFinal)
                preview.add(
                    TransactionPreview(
                        lineNumber = lineNumber,
                        concepto = concepto,
                        fecha = fecha,
                        importe = importeStrPreview,
                        importeOriginal = importeStr,
                        saldo = saldoStr,
                        esIngreso = esIngreso,
                        yaExiste = yaExiste
                    )
                )
            }
        }

        val (newGastosList, duplicateGastosList) = Gasto.filterNewGastos(parsedGastosList, existingGastos)

        if (duplicateGastosList.isNotEmpty()) {
            warnings.add("${duplicateGastosList.size} de los ${parsedGastosList.size} movimientos ya existen en la base de datos y se omitirán.")
        }

        if (validTransactionsCount == 0 && transactionLines.isNotEmpty()) {
            errors.add("No se pudo interpretar ninguna fila como movimiento válido.")
        }

        val isValid = errors.isEmpty() && validTransactionsCount > 0

        return CsvValidationResult(
            fileName = fileName,
            isValid = isValid,
            iban = detectedIban,
            saldoDisponible = detectedSaldo,
            periodo = detectedPeriodo,
            delimiter = delimiter,
            accountHeaders = accountHeaders,
            transactionHeaders = transHeaderCols,
            totalTransactions = transactionLines.size,
            validTransactions = validTransactionsCount,
            previewTransactions = preview,
            parsedGastos = parsedGastosList,
            newGastos = newGastosList,
            duplicateGastos = duplicateGastosList,
            errors = errors,
            warnings = warnings
        )
    }

    fun inferirCategoria(concepto: String, palabrasCustom: Map<String, List<String>>? = null): String {
        val lower = concepto.lowercase()
        if (palabrasCustom != null) {
            for ((categoria, palabras) in palabrasCustom) {
                if (categoria.equals("Otros", ignoreCase = true)) continue
                if (palabras.any { palabra -> palabra.isNotBlank() && lower.contains(palabra.trim().lowercase()) }) {
                    return categoria
                }
            }
        }
        return when {
            lower.contains("ahorro") || lower.contains("hucha") -> "Ahorro"

            lower.contains("repsol") || lower.contains("cepsa") || lower.contains("bp") ||
            lower.contains("gasolin") || lower.contains("combustible") -> "Gasolina"

            lower.contains("restaurante") || lower.contains("bar") || lower.contains("cafe") ||
            lower.contains("cafeteria") || lower.contains("burger") || lower.contains("mcdonald") ||
            lower.contains("telepizza") || lower.contains("pizz") || lower.contains("dominos") ||
            lower.contains("starbucks") -> "Restaurante"

            lower.contains("internet") || lower.contains("fibra") || lower.contains("vodafone") ||
            lower.contains("orange") || lower.contains("movistar") || lower.contains("digi") ||
            lower.contains("yoigo") || lower.contains("o2") || lower.contains("masmovil") -> "Internet"

            lower.contains("regalo") -> "Regalo"

            lower.contains("donacion") || lower.contains("donación") || lower.contains("donativo") ||
            lower.contains("cruz roja") || lower.contains("unicef") || lower.contains("acnur") ||
            lower.contains("ong") -> "Donaciones"

            lower.contains("mercadona") || lower.contains("carrefour") || lower.contains("lidl") ||
            lower.contains("dia") || lower.contains("alcampo") || lower.contains("supermercado") ||
            lower.contains("alimento") || lower.contains("comida") ||
            lower.contains("panaderia") -> "Alimentación"

            lower.contains("metro") || lower.contains("renfe") || lower.contains("uber") || lower.contains("cabify") ||
            lower.contains("taxi") || lower.contains("peaje") || lower.contains("transporte") -> "Transporte"

            lower.contains("ropa") || lower.contains("moda") || lower.contains("vestir") ||
            lower.contains("zara") || lower.contains("pull") || lower.contains("stradivarius") ||
            lower.contains("bershka") || lower.contains("mango") || lower.contains("h&m") ||
            lower.contains("primark") || lower.contains("shein") || lower.contains("calzado") ||
            lower.contains("zapato") -> "Ropa"

            lower.contains("decathlon") || lower.contains("steam") ||
            lower.contains("cine") || lower.contains("netflix") || lower.contains("spotify") ||
            lower.contains("hbo") || lower.contains("ocio") || lower.contains("juego") ||
            lower.contains("guardian") -> "Ocio"

            lower.contains("luz") || lower.contains("agua") || lower.contains("gas") ||
            lower.contains("iberdrola") || lower.contains("endesa") || lower.contains("naturgy") ||
            lower.contains("alquiler") || lower.contains("comunidad") || lower.contains("leroy") ||
            lower.contains("ikea") || lower.contains("hogar") -> "Hogar"

            else -> "Otros"
        }
    }

    fun inferirCategoriaIngreso(concepto: String, palabrasCustom: Map<String, List<String>>? = null): String {
        val lower = concepto.lowercase()
        if (palabrasCustom != null) {
            for ((categoria, palabras) in palabrasCustom) {
                if (categoria.equals("Otros", ignoreCase = true)) continue
                if (palabras.any { palabra -> palabra.isNotBlank() && lower.contains(palabra.trim().lowercase()) }) {
                    return categoria
                }
            }
        }
        return when {
            lower.contains("ahorro") || lower.contains("hucha") -> "Ahorro"
            lower.contains("nomina") || lower.contains("salario") || lower.contains("sueldo") -> "Nómina"
            lower.contains("bizum") -> "Bizum"
            lower.contains("transferencia") || lower.contains("traspaso") || lower.contains("abono") -> "Transferencia"
            lower.contains("devolucion") || lower.contains("reembolso") -> "Devolución"
            lower.contains("regalo") -> "Regalo"
            lower.contains("interes") || lower.contains("dividendo") -> "Inversión"
            else -> "Otros"
        }
    }

    private fun parseDateToMillis(dateStr: String): Long {
        val clean = dateStr.trim().split(" ").first()
        for (pattern in DATE_FORMATS) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.ROOT)
                sdf.isLenient = false
                val parsed = sdf.parse(clean)
                if (parsed != null) {
                    return parsed.time
                }
            } catch (_: Exception) {
            }
        }
        return System.currentTimeMillis()
    }

    private fun normalize(str: String): String {
        return str.lowercase().trim()
            .replace("á", "a")
            .replace("é", "e")
            .replace("í", "i")
            .replace("ó", "o")
            .replace("ú", "u")
    }

    private fun isValidDate(dateStr: String): Boolean {
        val clean = dateStr.trim().split(" ").first()
        if (clean.length < 6) return false

        for (pattern in DATE_FORMATS) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.ROOT)
                sdf.isLenient = false
                val parsed = sdf.parse(clean)
                if (parsed != null) return true
            } catch (_: Exception) {
            }
        }
        return false
    }

    private fun parseMonto(raw: String): Double? {
        val clean = raw.trim()
            .replace("EUR", "", ignoreCase = true)
            .replace("€", "")
            .replace(" ", "")
            .replace("\u00A0", "") // No-break space
            .replace("\u202F", "") // Narrow no-break space
            .trim()

        if (clean.isBlank()) return null

        val isNegative = clean.startsWith("-") || (clean.startsWith("(") && clean.endsWith(")"))
        val withoutSign = clean.removePrefix("-").removePrefix("+").removePrefix("(").removeSuffix(")")

        val normalized = if (withoutSign.contains(",") && withoutSign.contains(".")) {
            if (withoutSign.lastIndexOf(',') > withoutSign.lastIndexOf('.')) {
                // Formato europeo 1.284,89
                withoutSign.replace(".", "").replace(',', '.')
            } else {
                // Formato internacional 1,284.89
                withoutSign.replace(",", "")
            }
        } else if (withoutSign.contains(",")) {
            withoutSign.replace(',', '.')
        } else {
            withoutSign
        }

        val absValue = normalized.toDoubleOrNull() ?: return null
        return if (isNegative) -absValue else absValue
    }

    private fun decodeBytes(bytes: ByteArray): String {
        return try {
            val decoder = StandardCharsets.UTF_8.newDecoder()
            decoder.decode(java.nio.ByteBuffer.wrap(bytes)).toString()
        } catch (_: Exception) {
            String(bytes, Charset.forName("ISO-8859-1"))
        }
    }

    fun parseCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false

        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == delimiter && !inQuotes -> {
                    result.add(current.toString().trim())
                    current.clear()
                }
                else -> {
                    current.append(c)
                }
            }
            i++
        }
        result.add(current.toString().trim())
        return result
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var name = "extracto.csv"
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1 && cursor.moveToFirst()) {
                    name = cursor.getString(nameIndex) ?: name
                }
            }
        } catch (_: Exception) {
            // En caso de error al consultar el ContentResolver, intentamos obtener el nombre de la URI
            uri.lastPathSegment?.let { segment ->
                val clean = segment.substringAfterLast('/')
                if (clean.isNotBlank()) name = clean
            }
        }
        return name
    }

    private fun errorResult(fileName: String, message: String): CsvValidationResult {
        return CsvValidationResult(
            fileName = fileName,
            isValid = false,
            iban = null,
            saldoDisponible = null,
            periodo = null,
            delimiter = ';',
            accountHeaders = emptyList(),
            transactionHeaders = emptyList(),
            totalTransactions = 0,
            validTransactions = 0,
            previewTransactions = emptyList(),
            parsedGastos = emptyList(),
            newGastos = emptyList(),
            duplicateGastos = emptyList(),
            errors = listOf(message),
            warnings = emptyList()
        )
    }
}
