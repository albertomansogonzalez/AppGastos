package com.example.appgastos.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.appgastos.data.model.Gasto
import com.example.appgastos.data.model.TipoTransaccion

class GastosDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "gastos.db"
        private const val DATABASE_VERSION = 7

        const val TABLE_GASTOS = "gastos"
        const val COLUMN_ID = "id"
        const val COLUMN_CONCEPTO = "concepto"
        const val COLUMN_MONTO = "monto"
        const val COLUMN_CATEGORIA = "categoria"
        const val COLUMN_FECHA = "fecha"
        const val COLUMN_IBAN = "iban"
        const val COLUMN_TIPO = "tipo"
        const val COLUMN_NOTA = "nota"

        const val TABLE_DESCRIPCIONES = "descripciones"
        const val COLUMN_DESC_ID = "id"
        const val COLUMN_DESC_GASTO_ID = "gasto_id"
        const val COLUMN_DESC_TEXTO = "descripcion"

        const val TABLE_BIZUMS_ENLAZADOS = "gastos_bizums_enlazados"
        const val COLUMN_ENLACE_ID = "id"
        const val COLUMN_ENLACE_GASTO_ID = "gasto_id"
        const val COLUMN_ENLACE_BIZUM_ID = "bizum_id"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createGastosTable = """
            CREATE TABLE $TABLE_GASTOS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CONCEPTO TEXT NOT NULL,
                $COLUMN_MONTO REAL NOT NULL,
                $COLUMN_CATEGORIA TEXT NOT NULL,
                $COLUMN_FECHA INTEGER NOT NULL,
                $COLUMN_IBAN TEXT,
                $COLUMN_TIPO TEXT NOT NULL DEFAULT 'GASTO',
                $COLUMN_NOTA TEXT
            )
        """.trimIndent()
        db.execSQL(createGastosTable)

        val createDescripcionesTable = """
            CREATE TABLE $TABLE_DESCRIPCIONES (
                $COLUMN_DESC_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_DESC_GASTO_ID INTEGER UNIQUE NOT NULL,
                $COLUMN_DESC_TEXTO TEXT NOT NULL,
                FOREIGN KEY ($COLUMN_DESC_GASTO_ID) REFERENCES $TABLE_GASTOS($COLUMN_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(createDescripcionesTable)

        val createBizumsEnlazadosTable = """
            CREATE TABLE $TABLE_BIZUMS_ENLAZADOS (
                $COLUMN_ENLACE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ENLACE_GASTO_ID INTEGER NOT NULL,
                $COLUMN_ENLACE_BIZUM_ID INTEGER NOT NULL,
                UNIQUE($COLUMN_ENLACE_GASTO_ID, $COLUMN_ENLACE_BIZUM_ID),
                FOREIGN KEY ($COLUMN_ENLACE_GASTO_ID) REFERENCES $TABLE_GASTOS($COLUMN_ID) ON DELETE CASCADE,
                FOREIGN KEY ($COLUMN_ENLACE_BIZUM_ID) REFERENCES $TABLE_GASTOS($COLUMN_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(createBizumsEnlazadosTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE $TABLE_GASTOS ADD COLUMN $COLUMN_IBAN TEXT")
            } catch (_: Exception) {}
        }
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE $TABLE_GASTOS ADD COLUMN $COLUMN_TIPO TEXT NOT NULL DEFAULT 'GASTO'")
            } catch (_: Exception) {}
        }
        if (oldVersion < 5) {
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS $TABLE_DESCRIPCIONES (
                        $COLUMN_DESC_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                        $COLUMN_DESC_GASTO_ID INTEGER UNIQUE NOT NULL,
                        $COLUMN_DESC_TEXTO TEXT NOT NULL,
                        FOREIGN KEY ($COLUMN_DESC_GASTO_ID) REFERENCES $TABLE_GASTOS($COLUMN_ID) ON DELETE CASCADE
                    )
                """.trimIndent())
            } catch (_: Exception) {}
        }
        if (oldVersion < 6) {
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS $TABLE_BIZUMS_ENLAZADOS (
                        $COLUMN_ENLACE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                        $COLUMN_ENLACE_GASTO_ID INTEGER NOT NULL,
                        $COLUMN_ENLACE_BIZUM_ID INTEGER NOT NULL,
                        UNIQUE($COLUMN_ENLACE_GASTO_ID, $COLUMN_ENLACE_BIZUM_ID),
                        FOREIGN KEY ($COLUMN_ENLACE_GASTO_ID) REFERENCES $TABLE_GASTOS($COLUMN_ID) ON DELETE CASCADE,
                        FOREIGN KEY ($COLUMN_ENLACE_BIZUM_ID) REFERENCES $TABLE_GASTOS($COLUMN_ID) ON DELETE CASCADE
                    )
                """.trimIndent())
            } catch (_: Exception) {}
        }
        if (oldVersion < 7) {
            try {
                db.execSQL("ALTER TABLE $TABLE_GASTOS ADD COLUMN $COLUMN_NOTA TEXT")
            } catch (_: Exception) {}
        }
    }

    fun insertGasto(gasto: Gasto): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CONCEPTO, gasto.concepto)
            put(COLUMN_MONTO, gasto.monto)
            put(COLUMN_CATEGORIA, gasto.categoria)
            put(COLUMN_FECHA, gasto.fecha)
            put(COLUMN_IBAN, gasto.iban)
            put(COLUMN_TIPO, gasto.tipo.name)
            put(COLUMN_NOTA, gasto.nota?.trim()?.ifEmpty { null })
        }
        val id = db.insert(TABLE_GASTOS, null, values)
        if (id != -1L && !gasto.descripcion.isNullOrBlank()) {
            setDescripcionGasto(id, gasto.descripcion)
        }
        return id
    }

    data class BatchResult(val insertados: Int, val duplicados: Int)

    /**
     * Inserta en lote únicamente aquellos movimientos que no se encuentren ya registrados
     * en la base de datos (según concepto, fecha natural, importe, tipo e IBAN).
     */
    fun insertGastosDeduplicados(gastos: List<Gasto>): BatchResult {
        val existentes = getAllGastos()
        val (nuevos, duplicados) = Gasto.filterNewGastos(gastos, existentes)
        val insertados = insertGastosBatch(nuevos)
        return BatchResult(insertados = insertados, duplicados = duplicados.size)
    }

    fun insertGastosBatch(gastos: List<Gasto>): Int {
        val db = writableDatabase
        db.beginTransaction()
        var insertedCount = 0
        try {
            for (gasto in gastos) {
                val values = ContentValues().apply {
                    put(COLUMN_CONCEPTO, gasto.concepto)
                    put(COLUMN_MONTO, gasto.monto)
                    put(COLUMN_CATEGORIA, gasto.categoria)
                    put(COLUMN_FECHA, gasto.fecha)
                    put(COLUMN_IBAN, gasto.iban)
                    put(COLUMN_TIPO, gasto.tipo.name)
                    put(COLUMN_NOTA, gasto.nota?.trim()?.ifEmpty { null })
                }
                val id = db.insert(TABLE_GASTOS, null, values)
                if (id != -1L) {
                    insertedCount++
                    if (!gasto.descripcion.isNullOrBlank()) {
                        val descValues = ContentValues().apply {
                            put(COLUMN_DESC_GASTO_ID, id)
                            put(COLUMN_DESC_TEXTO, gasto.descripcion.trim())
                        }
                        db.insertWithOnConflict(TABLE_DESCRIPCIONES, null, descValues, SQLiteDatabase.CONFLICT_REPLACE)
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return insertedCount
    }

    fun getAllGastos(): List<Gasto> {
        val list = mutableListOf<Gasto>()
        val db = readableDatabase
        val bizumsMap = getAllBizumsEnlazadosMap()
        val query = """
            SELECT 
                g.$COLUMN_ID,
                g.$COLUMN_CONCEPTO,
                g.$COLUMN_MONTO,
                g.$COLUMN_CATEGORIA,
                g.$COLUMN_FECHA,
                g.$COLUMN_IBAN,
                g.$COLUMN_TIPO,
                d.$COLUMN_DESC_TEXTO,
                g.$COLUMN_NOTA
            FROM $TABLE_GASTOS g
            LEFT JOIN $TABLE_DESCRIPCIONES d ON g.$COLUMN_ID = d.$COLUMN_DESC_GASTO_ID
            ORDER BY g.$COLUMN_FECHA DESC
        """.trimIndent()

        val cursor = try {
            db.rawQuery(query, null)
        } catch (_: Exception) {
            try {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS $TABLE_DESCRIPCIONES (
                        $COLUMN_DESC_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                        $COLUMN_DESC_GASTO_ID INTEGER UNIQUE NOT NULL,
                        $COLUMN_DESC_TEXTO TEXT NOT NULL,
                        FOREIGN KEY ($COLUMN_DESC_GASTO_ID) REFERENCES $TABLE_GASTOS($COLUMN_ID) ON DELETE CASCADE
                    )
                """.trimIndent())
                db.rawQuery(query, null)
            } catch (_: Exception) {
                db.query(TABLE_GASTOS, null, null, null, null, null, "$COLUMN_FECHA DESC")
            }
        }

        cursor.use {
            if (it.moveToFirst()) {
                val idIdx = it.getColumnIndexOrThrow(COLUMN_ID)
                val conceptoIdx = it.getColumnIndexOrThrow(COLUMN_CONCEPTO)
                val montoIdx = it.getColumnIndexOrThrow(COLUMN_MONTO)
                val categoriaIdx = it.getColumnIndexOrThrow(COLUMN_CATEGORIA)
                val fechaIdx = it.getColumnIndexOrThrow(COLUMN_FECHA)
                val ibanIdx = it.getColumnIndex(COLUMN_IBAN)
                val tipoIdx = it.getColumnIndex(COLUMN_TIPO)
                val descIdx = it.getColumnIndex(COLUMN_DESC_TEXTO)
                val notaIdx = it.getColumnIndex(COLUMN_NOTA)

                do {
                    val idVal = it.getLong(idIdx)
                    val tipoStr = if (tipoIdx != -1 && !it.isNull(tipoIdx)) it.getString(tipoIdx) else "GASTO"
                    val tipo = if (tipoStr == "INGRESO") TipoTransaccion.INGRESO else TipoTransaccion.GASTO
                    val desc = if (descIdx != -1 && !it.isNull(descIdx)) it.getString(descIdx) else null
                    val notaVal = if (notaIdx != -1 && !it.isNull(notaIdx)) it.getString(notaIdx) else null

                    list.add(
                        Gasto(
                            id = idVal,
                            concepto = it.getString(conceptoIdx),
                            monto = it.getDouble(montoIdx),
                            categoria = it.getString(categoriaIdx),
                            fecha = it.getLong(fechaIdx),
                            iban = if (ibanIdx != -1 && !it.isNull(ibanIdx)) it.getString(ibanIdx) else null,
                            tipo = tipo,
                            descripcion = desc,
                            bizumsEnlazados = bizumsMap[idVal] ?: emptyList(),
                            nota = notaVal
                        )
                    )
                } while (it.moveToNext())
            }
        }
        return list
    }

    fun setDescripcionGasto(gastoId: Long, descripcion: String?): Boolean {
        val db = writableDatabase
        val textoLimpio = descripcion?.trim()
        return if (textoLimpio.isNullOrEmpty()) {
            db.delete(TABLE_DESCRIPCIONES, "$COLUMN_DESC_GASTO_ID = ?", arrayOf(gastoId.toString())) >= 0
        } else {
            val values = ContentValues().apply {
                put(COLUMN_DESC_GASTO_ID, gastoId)
                put(COLUMN_DESC_TEXTO, textoLimpio)
            }
            val rowId = db.insertWithOnConflict(TABLE_DESCRIPCIONES, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            rowId != -1L
        }
    }

    fun getDescripcionGasto(gastoId: Long): String? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_DESCRIPCIONES,
            arrayOf(COLUMN_DESC_TEXTO),
            "$COLUMN_DESC_GASTO_ID = ?",
            arrayOf(gastoId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return it.getString(0)
            }
        }
        return null
    }

    fun updateGasto(id: Long, nuevaCategoria: String, nuevaDescripcion: String?, nuevaNota: String? = null): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CATEGORIA, nuevaCategoria)
            put(COLUMN_NOTA, nuevaNota?.trim()?.ifEmpty { null })
        }
        val rows = db.update(TABLE_GASTOS, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        setDescripcionGasto(id, nuevaDescripcion)
        return rows > 0
    }

    fun renameCategoria(oldName: String, newName: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CATEGORIA, newName)
        }
        return db.update(TABLE_GASTOS, values, "$COLUMN_CATEGORIA = ?", arrayOf(oldName))
    }

    fun updateCategoriaGasto(id: Long, nuevaCategoria: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CATEGORIA, nuevaCategoria)
        }
        return db.update(TABLE_GASTOS, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun updateCategoriasBatch(updates: List<Pair<Long, String>>): Int {
        if (updates.isEmpty()) return 0
        val db = writableDatabase
        db.beginTransaction()
        var updatedCount = 0
        try {
            for ((id, nuevaCat) in updates) {
                val values = ContentValues().apply {
                    put(COLUMN_CATEGORIA, nuevaCat)
                }
                val rows = db.update(TABLE_GASTOS, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
                if (rows > 0) updatedCount++
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return updatedCount
    }

    private fun ensureBizumsEnlazadosTableExists(db: SQLiteDatabase) {
        try {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS $TABLE_BIZUMS_ENLAZADOS (
                    $COLUMN_ENLACE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_ENLACE_GASTO_ID INTEGER NOT NULL,
                    $COLUMN_ENLACE_BIZUM_ID INTEGER NOT NULL,
                    UNIQUE($COLUMN_ENLACE_GASTO_ID, $COLUMN_ENLACE_BIZUM_ID),
                    FOREIGN KEY ($COLUMN_ENLACE_GASTO_ID) REFERENCES $TABLE_GASTOS($COLUMN_ID) ON DELETE CASCADE,
                    FOREIGN KEY ($COLUMN_ENLACE_BIZUM_ID) REFERENCES $TABLE_GASTOS($COLUMN_ID) ON DELETE CASCADE
                )
            """.trimIndent())
        } catch (_: Exception) {}
    }

    fun setBizumsEnlazados(gastoId: Long, bizumIds: Set<Long>) {
        val db = writableDatabase
        ensureBizumsEnlazadosTableExists(db)
        db.beginTransaction()
        try {
            db.delete(TABLE_BIZUMS_ENLAZADOS, "$COLUMN_ENLACE_GASTO_ID = ?", arrayOf(gastoId.toString()))
            for (bizumId in bizumIds) {
                val cv = ContentValues().apply {
                    put(COLUMN_ENLACE_GASTO_ID, gastoId)
                    put(COLUMN_ENLACE_BIZUM_ID, bizumId)
                }
                db.insertWithOnConflict(TABLE_BIZUMS_ENLAZADOS, null, cv, SQLiteDatabase.CONFLICT_IGNORE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getBizumsEnlazados(gastoId: Long): List<Long> {
        val db = readableDatabase
        ensureBizumsEnlazadosTableExists(db)
        val list = mutableListOf<Long>()
        try {
            val cursor = db.query(
                TABLE_BIZUMS_ENLAZADOS,
                arrayOf(COLUMN_ENLACE_BIZUM_ID),
                "$COLUMN_ENLACE_GASTO_ID = ?",
                arrayOf(gastoId.toString()),
                null,
                null,
                null
            )
            cursor.use {
                if (it.moveToFirst()) {
                    do {
                        list.add(it.getLong(0))
                    } while (it.moveToNext())
                }
            }
        } catch (_: Exception) {}
        return list
    }

    fun getAllBizumsEnlazadosMap(): Map<Long, List<Long>> {
        val db = readableDatabase
        ensureBizumsEnlazadosTableExists(db)
        val map = mutableMapOf<Long, MutableList<Long>>()
        try {
            val cursor = db.query(
                TABLE_BIZUMS_ENLAZADOS,
                arrayOf(COLUMN_ENLACE_GASTO_ID, COLUMN_ENLACE_BIZUM_ID),
                null,
                null,
                null,
                null,
                null
            )
            cursor.use {
                if (it.moveToFirst()) {
                    do {
                        val gId = it.getLong(0)
                        val bId = it.getLong(1)
                        map.getOrPut(gId) { mutableListOf() }.add(bId)
                    } while (it.moveToNext())
                }
            }
        } catch (_: Exception) {}
        return map
    }

    fun deleteGasto(id: Long): Int {
        val db = writableDatabase
        ensureBizumsEnlazadosTableExists(db)
        db.delete(TABLE_BIZUMS_ENLAZADOS, "$COLUMN_ENLACE_GASTO_ID = ? OR $COLUMN_ENLACE_BIZUM_ID = ?", arrayOf(id.toString(), id.toString()))
        db.delete(TABLE_DESCRIPCIONES, "$COLUMN_DESC_GASTO_ID = ?", arrayOf(id.toString()))
        return db.delete(TABLE_GASTOS, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun deleteAllGastos(): Int {
        val db = writableDatabase
        ensureBizumsEnlazadosTableExists(db)
        db.delete(TABLE_BIZUMS_ENLAZADOS, null, null)
        db.delete(TABLE_DESCRIPCIONES, null, null)
        return db.delete(TABLE_GASTOS, null, null)
    }
}
