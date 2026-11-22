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
        private const val DATABASE_VERSION = 4

        const val TABLE_GASTOS = "gastos"
        const val COLUMN_ID = "id"
        const val COLUMN_CONCEPTO = "concepto"
        const val COLUMN_MONTO = "monto"
        const val COLUMN_CATEGORIA = "categoria"
        const val COLUMN_FECHA = "fecha"
        const val COLUMN_IBAN = "iban"
        const val COLUMN_TIPO = "tipo"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_GASTOS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CONCEPTO TEXT NOT NULL,
                $COLUMN_MONTO REAL NOT NULL,
                $COLUMN_CATEGORIA TEXT NOT NULL,
                $COLUMN_FECHA INTEGER NOT NULL,
                $COLUMN_IBAN TEXT,
                $COLUMN_TIPO TEXT NOT NULL DEFAULT 'GASTO'
            )
        """.trimIndent()
        db.execSQL(createTable)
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
        }
        return db.insert(TABLE_GASTOS, null, values)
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
                }
                val id = db.insert(TABLE_GASTOS, null, values)
                if (id != -1L) {
                    insertedCount++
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
        val cursor = db.query(
            TABLE_GASTOS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_FECHA DESC"
        )

        cursor.use {
            if (it.moveToFirst()) {
                val idIdx = it.getColumnIndexOrThrow(COLUMN_ID)
                val conceptoIdx = it.getColumnIndexOrThrow(COLUMN_CONCEPTO)
                val montoIdx = it.getColumnIndexOrThrow(COLUMN_MONTO)
                val categoriaIdx = it.getColumnIndexOrThrow(COLUMN_CATEGORIA)
                val fechaIdx = it.getColumnIndexOrThrow(COLUMN_FECHA)
                val ibanIdx = it.getColumnIndex(COLUMN_IBAN)
                val tipoIdx = it.getColumnIndex(COLUMN_TIPO)

                do {
                    val tipoStr = if (tipoIdx != -1 && !it.isNull(tipoIdx)) it.getString(tipoIdx) else "GASTO"
                    val tipo = if (tipoStr == "INGRESO") TipoTransaccion.INGRESO else TipoTransaccion.GASTO

                    list.add(
                        Gasto(
                            id = it.getLong(idIdx),
                            concepto = it.getString(conceptoIdx),
                            monto = it.getDouble(montoIdx),
                            categoria = it.getString(categoriaIdx),
                            fecha = it.getLong(fechaIdx),
                            iban = if (ibanIdx != -1 && !it.isNull(ibanIdx)) it.getString(ibanIdx) else null,
                            tipo = tipo
                        )
                    )
                } while (it.moveToNext())
            }
        }
        return list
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

    fun deleteGasto(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_GASTOS, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun deleteAllGastos(): Int {
        val db = writableDatabase
        return db.delete(TABLE_GASTOS, null, null)
    }
}
