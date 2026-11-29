package com.example.appgastos.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

enum class TipoTransaccion {
    INGRESO,
    GASTO
}

data class ResumenMes(
    val mesKey: String,
    val mesDisplay: String,
    val totalGastos: Double,
    val totalIngresos: Double,
    val totalNominas: Double,
    val cantidadMovimientos: Int,
    val totalAhorro: Double = 0.0,
    val gastoNeto: Double = totalGastos - totalAhorro - (totalIngresos - totalNominas).coerceAtLeast(0.0)
)

data class Gasto(
    val id: Long = 0,
    val concepto: String,
    val monto: Double,
    val categoria: String,
    val fecha: Long = System.currentTimeMillis(),
    val iban: String? = null,
    val tipo: TipoTransaccion = TipoTransaccion.GASTO,
    val descripcion: String? = null,
    val bizumsEnlazados: List<Long> = emptyList(),
    val nota: String? = null
) {
    val esIngreso: Boolean get() = tipo == TipoTransaccion.INGRESO

    val esBizum: Boolean get() = esIngreso && (
        categoria.equals("Bizum", ignoreCase = true) ||
        concepto.contains("bizum", ignoreCase = true) ||
        (descripcion ?: "").contains("bizum", ignoreCase = true)
    )

    val esNomina: Boolean get() {
        val cat = categoria.lowercase().trim()
        val con = concepto.lowercase().trim()
        val desc = (descripcion ?: "").lowercase().trim()
        return cat.contains("nomina") || cat.contains("nómina") || cat.contains("salario") || cat.contains("sueldo") ||
               con.contains("nomina") || con.contains("nómina") || con.contains("salario") || con.contains("sueldo") ||
               desc.contains("nomina") || desc.contains("nómina") || desc.contains("salario") || desc.contains("sueldo")
    }

    val esAhorro: Boolean get() {
        val cat = categoria.lowercase().trim()
        val con = concepto.lowercase().trim()
        val desc = (descripcion ?: "").lowercase().trim()
        return cat.contains("ahorro") || cat.contains("hucha") ||
               con.contains("ahorro") || con.contains("hucha") ||
               desc.contains("ahorro") || desc.contains("hucha")
    }

    val mesKey: String get() = SimpleDateFormat("yyyy-MM", Locale.ROOT).format(Date(fecha))

    val mesDisplay: String get() = SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("es-ES")).format(Date(fecha)).replaceFirstChar { it.uppercase() }

    /**
     * Comprueba si este movimiento coincide con otro (para detección de duplicados).
     * Compara:
     * - Tipo: INGRESO o GASTO.
     * - Fecha: mismo día natural (formato yyyyMMdd).
     * - Importe: redondeado a céntimos (para evitar diferencias de coma flotante).
     * - Concepto: normalizado (sin espacios extra al inicio/fin, en minúsculas).
     * - IBAN: si ambos tienen IBAN definido, deben coincidir. Si uno o ambos no tienen IBAN, se considera coincidente.
     */
    fun matches(other: Gasto): Boolean {
        // 1. Tipo
        if (tipo != other.tipo) return false

        // 2. Importe en céntimos
        val cents1 = (monto * 100).roundToLong()
        val cents2 = (other.monto * 100).roundToLong()
        if (cents1 != cents2) return false

        // 3. Concepto normalizado
        if (concepto.trim().lowercase() != other.concepto.trim().lowercase()) return false

        // 4. Mismo día natural
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.ROOT)
        if (sdf.format(Date(fecha)) != sdf.format(Date(other.fecha))) return false

        // 5. IBAN (solo si ambos lo tienen definido)
        val iban1 = iban?.trim()?.uppercase()?.replace(" ", "") ?: ""
        val iban2 = other.iban?.trim()?.uppercase()?.replace(" ", "") ?: ""
        if (iban1.isNotEmpty() && iban2.isNotEmpty() && iban1 != iban2) {
            return false
        }

        return true
    }

    companion object {
        /**
         * Separa una lista de transacciones candidatas en nuevas vs ya existentes en la base de datos,
         * respetando la multiplicidad (si en el extracto hay dos transacciones idénticas el mismo día,
         * solo se ignoran las que ya existan en igual cantidad en la base de datos).
         */
        fun filterNewGastos(candidates: List<Gasto>, existing: List<Gasto>): Pair<List<Gasto>, List<Gasto>> {
            val remainingExisting = existing.toMutableList()
            val newItems = mutableListOf<Gasto>()
            val duplicateItems = mutableListOf<Gasto>()

            for (candidate in candidates) {
                val matchIndex = remainingExisting.indexOfFirst { candidate.matches(it) }
                if (matchIndex != -1) {
                    remainingExisting.removeAt(matchIndex)
                    duplicateItems.add(candidate)
                } else {
                    newItems.add(candidate)
                }
            }
            return Pair(newItems, duplicateItems)
        }

        /**
         * Filtra los gastos (excluyendo ingresos y ahorros) descartando aquellos que tengan
         * a continuación (o inmediatamente adyacente) un ingreso con el mismo valor exacto (reembolso o compensación).
         */
        fun filtrarGastosSinIngresoAContinuacion(movimientos: List<Gasto>): List<Gasto> {
            val ingresosConsumidos = mutableSetOf<Int>()
            val gastosCancelados = mutableSetOf<Int>()

            // 1. Primera pasada: buscar gastos que tengan inmediatamente a continuación (i + 1) un ingreso con el mismo valor
            for (i in movimientos.indices) {
                val gasto = movimientos[i]
                if (!gasto.esIngreso && !gasto.esAhorro) {
                    val sigIndex = i + 1
                    if (sigIndex < movimientos.size && sigIndex !in ingresosConsumidos) {
                        val siguiente = movimientos[sigIndex]
                        if (siguiente.esIngreso && kotlin.math.abs(siguiente.monto - gasto.monto) < 0.001) {
                            gastosCancelados.add(i)
                            ingresosConsumidos.add(sigIndex)
                        }
                    }
                }
            }

            // 2. Segunda pasada: por si el orden cronológico o de lista sitúa el ingreso adyacente anterior (i - 1)
            for (i in movimientos.indices) {
                if (i in gastosCancelados) continue
                val gasto = movimientos[i]
                if (!gasto.esIngreso && !gasto.esAhorro) {
                    val antIndex = i - 1
                    if (antIndex >= 0 && antIndex !in ingresosConsumidos) {
                        val anterior = movimientos[antIndex]
                        if (anterior.esIngreso && kotlin.math.abs(anterior.monto - gasto.monto) < 0.001) {
                            gastosCancelados.add(i)
                            ingresosConsumidos.add(antIndex)
                        }
                    }
                }
            }

            return movimientos.filterIndexed { index, gasto ->
                !gasto.esIngreso && !gasto.esAhorro && index !in gastosCancelados
            }
        }

        /**
         * Busca los ingresos de tipo Bizum que se encuentren en un rango de fecha respecto al movimiento
         * especificado (por defecto, entre 10 días antes y 30 días después: -10, +30 días).
         * Por defecto, solo incluye Bizums que no estén enlazados a ningún otro gasto distinto de [movimiento]
         * y cuyo monto no supere el monto del gasto en más de un 5% ([toleranciaPorcentaje] = 0.05).
         */
        fun buscarBizumsEnRango(
            movimiento: Gasto,
            movimientos: List<Gasto>,
            diasAntes: Int = 10,
            diasDespues: Int = 30,
            soloSinEnlaceAOtro: Boolean = true,
            soloMontoMenorOIgual: Boolean = true,
            toleranciaPorcentaje: Double = 0.05
        ): List<Gasto> {
            val cal = Calendar.getInstance()
            cal.timeInMillis = movimiento.fecha
            cal.add(Calendar.DAY_OF_YEAR, -diasAntes)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val fechaDesde = cal.timeInMillis

            cal.timeInMillis = movimiento.fecha
            cal.add(Calendar.DAY_OF_YEAR, diasDespues)
            cal.set(Calendar.HOUR_OF_DAY, 23)
            cal.set(Calendar.MINUTE, 59)
            cal.set(Calendar.SECOND, 59)
            cal.set(Calendar.MILLISECOND, 999)
            val fechaHasta = cal.timeInMillis

            val enlazadosAOtro = if (soloSinEnlaceAOtro) {
                movimientos
                    .filter { !it.esIngreso && it.id != movimiento.id }
                    .flatMap { it.bizumsEnlazados }
                    .toSet()
            } else {
                emptySet()
            }

            val montoMaximoPermitido = movimiento.monto * (1.0 + toleranciaPorcentaje.coerceAtLeast(0.0)) + 0.001

            return movimientos.filter { item ->
                item.id != movimiento.id &&
                item.esBizum &&
                item.fecha in fechaDesde..fechaHasta &&
                item.id !in enlazadosAOtro &&
                (!soloMontoMenorOIgual || item.monto <= montoMaximoPermitido)
            }.sortedWith(
                compareBy<Gasto> { abs(calcularDiferenciaDias(movimiento.fecha, it.fecha)) }
                    .thenBy { abs(it.fecha - movimiento.fecha) }
                    .thenByDescending { it.fecha }
            )
        }

        /**
         * Obtiene la lista de ingresos Bizum del periodo que no se encuentran enlazados
         * a ningún gasto de [todosLosMovimientos].
         */
        fun buscarBizumsNoEnlazados(
            movimientosDelPeriodo: List<Gasto>,
            todosLosMovimientos: List<Gasto>
        ): List<Gasto> {
            val bizumsEnlazadosIds = todosLosMovimientos
                .filter { !it.esIngreso }
                .flatMap { it.bizumsEnlazados }
                .toSet()
            return movimientosDelPeriodo.filter { it.esBizum && it.id !in bizumsEnlazadosIds }
        }

        /**
         * Calcula la suma total en euros de los ingresos Bizum del periodo no enlazados a ningún gasto.
         */
        fun calcularSumaBizumsNoEnlazados(
            movimientosDelPeriodo: List<Gasto>,
            todosLosMovimientos: List<Gasto>
        ): Double {
            return buscarBizumsNoEnlazados(movimientosDelPeriodo, todosLosMovimientos).sumOf { it.monto }
        }

        /**
         * Calcula la diferencia en días naturales entre dos fechas (fechaRef y fechaTarget).
         * Positivo si fechaTarget es posterior a fechaRef, negativo si es anterior, 0 si es el mismo día.
         */
        fun calcularDiferenciaDias(fechaRef: Long, fechaTarget: Long): Int {
            val calRef = Calendar.getInstance().apply {
                timeInMillis = fechaRef
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            val calTarget = Calendar.getInstance().apply {
                timeInMillis = fechaTarget
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            return ((calTarget.timeInMillis - calRef.timeInMillis) / (24L * 60L * 60L * 1000L)).toInt()
        }

        /**
         * Calcula el importe neto de un gasto restando la suma de todos los Bizums enlazados.
         * Si el movimiento es ingreso o no tiene Bizums enlazados, devuelve el monto original.
         */
        fun calcularGastoNetoConBizums(gasto: Gasto, todosLosMovimientos: List<Gasto>): Double {
            if (gasto.esIngreso || gasto.bizumsEnlazados.isEmpty()) return gasto.monto
            val sumaBizums = todosLosMovimientos.filter { it.id in gasto.bizumsEnlazados }.sumOf { it.monto }
            return gasto.monto - sumaBizums
        }

        /**
         * Para un movimiento de tipo ingreso (Bizum), busca todos los gastos que tengan este
         * ingreso enlazado en su lista [bizumsEnlazados].
         */
        fun buscarGastosEnlazados(ingreso: Gasto, todosLosMovimientos: List<Gasto>): List<Gasto> {
            if (!ingreso.esIngreso) return emptyList()
            return todosLosMovimientos.filter { !it.esIngreso && ingreso.id in it.bizumsEnlazados }
        }
    }
}
