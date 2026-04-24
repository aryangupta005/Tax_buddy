package com.akshita.taxmate.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.akshita.taxmate.models.Bill
import com.akshita.taxmate.models.Deadline
import java.util.Calendar

/**
 * Lightweight SQLite helper for TaxMate. Stores bills and compliance
 * deadlines in two tables and exposes simple CRUD helpers used by
 * the activities.
 */
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "taxmate.db"
        private const val DB_VERSION = 1
        const val TABLE_BILLS = "bills"
        const val TABLE_DEADLINES = "deadlines"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_BILLS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                amount REAL NOT NULL,
                category TEXT NOT NULL,
                date INTEGER NOT NULL,
                notes TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_DEADLINES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT,
                date INTEGER NOT NULL,
                filed INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        seedDeadlines(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BILLS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DEADLINES")
        onCreate(db)
    }

    private fun seedDeadlines(db: SQLiteDatabase) {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)

        val seeds = listOf(
            Triple("ITR Filing", "Income Tax Return for FY ${year - 1}-${year % 100}", buildDate(year, Calendar.JULY, 31)),
            Triple("GST Return (GSTR-3B)", "Monthly GST return filing", buildDate(year, currentMonth, 20)),
            Triple("Advance Tax - Q1", "15% of estimated annual tax", buildDate(year, Calendar.JUNE, 15)),
            Triple("Advance Tax - Q2", "45% of estimated annual tax", buildDate(year, Calendar.SEPTEMBER, 15)),
            Triple("Advance Tax - Q3", "75% of estimated annual tax", buildDate(year, Calendar.DECEMBER, 15)),
            Triple("TDS Return", "Quarterly TDS statement", buildDate(year, Calendar.JULY, 31))
        )

        for ((name, desc, date) in seeds) {
            val v = ContentValues().apply {
                put("name", name)
                put("description", desc)
                put("date", date)
                put("filed", 0)
            }
            db.insert(TABLE_DEADLINES, null, v)
        }
    }

    private fun buildDate(year: Int, month: Int, day: Int): Long {
        val c = Calendar.getInstance()
        c.set(year, month, day, 0, 0, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    // ---------- Bills ----------

    fun addBill(b: Bill): Long {
        val values = ContentValues().apply {
            put("amount", b.amount)
            put("category", b.category)
            put("date", b.dateMillis)
            put("notes", b.notes)
        }
        writableDatabase.use { db ->
            return db.insert(TABLE_BILLS, null, values)
        }
    }

    fun getAllBills(): List<Bill> {
        val list = mutableListOf<Bill>()
        readableDatabase.use { db ->
            db.rawQuery(
                "SELECT id, amount, category, date, notes FROM $TABLE_BILLS ORDER BY date DESC, id DESC",
                null
            ).use { c ->
                while (c.moveToNext()) {
                    list.add(
                        Bill(
                            id = c.getLong(0),
                            amount = c.getDouble(1),
                            category = c.getString(2) ?: "",
                            dateMillis = c.getLong(3),
                            notes = c.getString(4) ?: ""
                        )
                    )
                }
            }
        }
        return list
    }

    fun deleteBill(id: Long) {
        writableDatabase.use { db ->
            db.delete(TABLE_BILLS, "id=?", arrayOf(id.toString()))
        }
    }

    fun getBillsCountForCurrentMonth(): Int {
        val (start, end) = currentMonthRange()
        readableDatabase.use { db ->
            db.rawQuery(
                "SELECT COUNT(*) FROM $TABLE_BILLS WHERE date >= ? AND date < ?",
                arrayOf(start.toString(), end.toString())
            ).use { c ->
                return if (c.moveToFirst()) c.getInt(0) else 0
            }
        }
    }

    fun getBillsAmountForCurrentMonth(): Double {
        val (start, end) = currentMonthRange()
        readableDatabase.use { db ->
            db.rawQuery(
                "SELECT IFNULL(SUM(amount),0) FROM $TABLE_BILLS WHERE date >= ? AND date < ?",
                arrayOf(start.toString(), end.toString())
            ).use { c ->
                return if (c.moveToFirst()) c.getDouble(0) else 0.0
            }
        }
    }

    private fun currentMonthRange(): Pair<Long, Long> {
        val c = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = c.timeInMillis
        c.add(Calendar.MONTH, 1)
        return start to c.timeInMillis
    }

    // ---------- Deadlines ----------

    fun getAllDeadlines(): List<Deadline> {
        val list = mutableListOf<Deadline>()
        readableDatabase.use { db ->
            db.rawQuery(
                "SELECT id, name, description, date, filed FROM $TABLE_DEADLINES ORDER BY filed ASC, date ASC",
                null
            ).use { c ->
                while (c.moveToNext()) {
                    list.add(
                        Deadline(
                            id = c.getLong(0),
                            name = c.getString(1) ?: "",
                            description = c.getString(2) ?: "",
                            dateMillis = c.getLong(3),
                            filed = c.getInt(4) == 1
                        )
                    )
                }
            }
        }
        return list
    }

    fun getNextPendingDeadline(): Deadline? {
        readableDatabase.use { db ->
            db.rawQuery(
                "SELECT id, name, description, date, filed FROM $TABLE_DEADLINES WHERE filed = 0 ORDER BY date ASC LIMIT 1",
                null
            ).use { c ->
                return if (c.moveToFirst()) {
                    Deadline(
                        id = c.getLong(0),
                        name = c.getString(1) ?: "",
                        description = c.getString(2) ?: "",
                        dateMillis = c.getLong(3),
                        filed = false
                    )
                } else null
            }
        }
    }

    fun setDeadlineFiled(id: Long, filed: Boolean) {
        val v = ContentValues().apply { put("filed", if (filed) 1 else 0) }
        writableDatabase.use { db ->
            db.update(TABLE_DEADLINES, v, "id=?", arrayOf(id.toString()))
        }
    }
}
