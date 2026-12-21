package com.mightypen.tutorlog.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.mightypen.tutorlog.model.SessionWrap
import com.mightypen.tutorlog.model.TutorLog

class TutorDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "tutor_log.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_LOGS = "logs"
        const val COLUMN_ID = "id"
        const val COLUMN_STUDENT_NAME = "student_name"
        const val COLUMN_DATE = "date"
        const val COLUMN_START_TIME = "start_time"
        const val COLUMN_END_TIME = "end_time"
        const val COLUMN_NOTES = "notes"
        const val COLUMN_CREATED_AT = "created_at"
        const val COLUMN_LOG_WRAP_ID = "wrap_id"

        const val TABLE_WRAPS = "session_wraps"
        const val COLUMN_WRAP_ID = "id"
        const val COLUMN_WRAP_STUDENT_NAME = "student_name"
        const val COLUMN_WRAP_TITLE = "title"
        const val COLUMN_WRAP_NOTES = "notes"
        const val COLUMN_WRAP_CREATED_AT = "created_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createWrapsTableQuery = """
            CREATE TABLE $TABLE_WRAPS (
                $COLUMN_WRAP_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_WRAP_STUDENT_NAME TEXT NOT NULL,
                $COLUMN_WRAP_TITLE TEXT,
                $COLUMN_WRAP_NOTES TEXT,
                $COLUMN_WRAP_CREATED_AT INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createWrapsTableQuery)

        val createLogsTableQuery = """
            CREATE TABLE $TABLE_LOGS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_STUDENT_NAME TEXT NOT NULL,
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_START_TIME TEXT NOT NULL,
                $COLUMN_END_TIME TEXT NOT NULL,
                $COLUMN_NOTES TEXT,
                $COLUMN_CREATED_AT INTEGER NOT NULL,
                $COLUMN_LOG_WRAP_ID INTEGER DEFAULT NULL,
                FOREIGN KEY($COLUMN_LOG_WRAP_ID) REFERENCES $TABLE_WRAPS($COLUMN_WRAP_ID) ON DELETE SET NULL
            )
        """.trimIndent()
        db.execSQL(createLogsTableQuery)

        // Create indices
        db.execSQL("CREATE INDEX idx_logs_date ON $TABLE_LOGS ($COLUMN_DATE DESC, $COLUMN_START_TIME DESC)")
        db.execSQL("CREATE INDEX idx_logs_wrap_id ON $TABLE_LOGS ($COLUMN_LOG_WRAP_ID)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS $TABLE_WRAPS (
                    $COLUMN_WRAP_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_WRAP_STUDENT_NAME TEXT NOT NULL,
                    $COLUMN_WRAP_TITLE TEXT,
                    $COLUMN_WRAP_NOTES TEXT,
                    $COLUMN_WRAP_CREATED_AT INTEGER NOT NULL
                )
            """.trimIndent())

            // Add wrap_id column to logs table if not present
            try {
                db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN $COLUMN_LOG_WRAP_ID INTEGER DEFAULT NULL")
            } catch (_: Exception) {}

            try {
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_logs_wrap_id ON $TABLE_LOGS ($COLUMN_LOG_WRAP_ID)")
            } catch (_: Exception) {}
        }
    }

    fun insertLog(log: TutorLog): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STUDENT_NAME, log.studentName.trim())
            put(COLUMN_DATE, log.date)
            put(COLUMN_START_TIME, log.startTime)
            put(COLUMN_END_TIME, log.endTime)
            put(COLUMN_NOTES, log.notes.trim())
            put(COLUMN_CREATED_AT, log.createdAt)
            if (log.wrapId != null) {
                put(COLUMN_LOG_WRAP_ID, log.wrapId)
            } else {
                putNull(COLUMN_LOG_WRAP_ID)
            }
        }
        return db.insert(TABLE_LOGS, null, values)
    }

    fun updateLog(log: TutorLog): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STUDENT_NAME, log.studentName.trim())
            put(COLUMN_DATE, log.date)
            put(COLUMN_START_TIME, log.startTime)
            put(COLUMN_END_TIME, log.endTime)
            put(COLUMN_NOTES, log.notes.trim())
            if (log.wrapId != null) {
                put(COLUMN_LOG_WRAP_ID, log.wrapId)
            } else {
                putNull(COLUMN_LOG_WRAP_ID)
            }
        }
        return db.update(
            TABLE_LOGS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(log.id.toString())
        )
    }

    fun deleteLog(id: Long): Int {
        val db = writableDatabase
        var wrapIdToCheck: Long? = null
        val cursor = db.query(TABLE_LOGS, arrayOf(COLUMN_LOG_WRAP_ID), "$COLUMN_ID = ?", arrayOf(id.toString()), null, null, null)
        cursor.use {
            if (it.moveToFirst() && !it.isNull(0)) {
                wrapIdToCheck = it.getLong(0)
            }
        }

        val rows = db.delete(
            TABLE_LOGS,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )

        // If the session was wrapped, clean up the wrap if it's now empty
        wrapIdToCheck?.let { wrapId ->
            val countCursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_LOGS WHERE $COLUMN_LOG_WRAP_ID = ?", arrayOf(wrapId.toString()))
            val count = countCursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
            if (count == 0) {
                db.delete(TABLE_WRAPS, "$COLUMN_WRAP_ID = ?", arrayOf(wrapId.toString()))
            }
        }

        return rows
    }

    fun getAllLogs(): List<TutorLog> {
        val db = readableDatabase
        val list = mutableListOf<TutorLog>()
        val cursor = db.query(
            TABLE_LOGS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_DATE DESC, $COLUMN_START_TIME DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToLog(it))
            }
        }
        return list
    }

    fun getLogsUpToDate(maxDate: String): List<TutorLog> {
        val db = readableDatabase
        val list = mutableListOf<TutorLog>()
        val cursor = db.query(
            TABLE_LOGS,
            null,
            "$COLUMN_DATE <= ?",
            arrayOf(maxDate),
            null,
            null,
            "$COLUMN_DATE DESC, $COLUMN_START_TIME DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToLog(it))
            }
        }
        return list
    }

    fun getDistinctStudentNames(): List<String> {
        val db = readableDatabase
        val rawList = mutableListOf<String>()
        val cursor = db.rawQuery(
            "SELECT DISTINCT $COLUMN_STUDENT_NAME FROM $TABLE_LOGS WHERE $COLUMN_STUDENT_NAME != '' ORDER BY $COLUMN_STUDENT_NAME ASC",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                rawList.add(it.getString(0))
            }
        }
        return rawList
            .flatMap { TutorLog.parseStudentNames(it) }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    // --- Wrap operations ---

    fun createWrap(
        studentName: String,
        title: String,
        notes: String,
        sessionIds: List<Long>
    ): Long {
        if (sessionIds.isEmpty()) return -1L
        val db = writableDatabase
        db.beginTransaction()
        try {
            val wrapValues = ContentValues().apply {
                put(COLUMN_WRAP_STUDENT_NAME, studentName.trim())
                put(COLUMN_WRAP_TITLE, title.trim())
                put(COLUMN_WRAP_NOTES, notes.trim())
                put(COLUMN_WRAP_CREATED_AT, System.currentTimeMillis())
            }
            val wrapId = db.insert(TABLE_WRAPS, null, wrapValues)
            if (wrapId != -1L) {
                for (id in sessionIds) {
                    val logValues = ContentValues().apply {
                        put(COLUMN_LOG_WRAP_ID, wrapId)
                    }
                    db.update(TABLE_LOGS, logValues, "$COLUMN_ID = ?", arrayOf(id.toString()))
                }
                db.setTransactionSuccessful()
            }
            return wrapId
        } finally {
            db.endTransaction()
        }
    }

    fun unwrapSessions(wrapId: Long): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val logValues = ContentValues().apply {
                putNull(COLUMN_LOG_WRAP_ID)
            }
            db.update(TABLE_LOGS, logValues, "$COLUMN_LOG_WRAP_ID = ?", arrayOf(wrapId.toString()))
            val deleted = db.delete(TABLE_WRAPS, "$COLUMN_WRAP_ID = ?", arrayOf(wrapId.toString()))
            db.setTransactionSuccessful()
            return deleted > 0
        } finally {
            db.endTransaction()
        }
    }

    fun deleteWrapAndSessions(wrapId: Long): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_LOGS, "$COLUMN_LOG_WRAP_ID = ?", arrayOf(wrapId.toString()))
            val deleted = db.delete(TABLE_WRAPS, "$COLUMN_WRAP_ID = ?", arrayOf(wrapId.toString()))
            db.setTransactionSuccessful()
            return deleted > 0
        } finally {
            db.endTransaction()
        }
    }

    fun getAllWraps(): List<SessionWrap> {
        val db = readableDatabase
        val wraps = mutableListOf<SessionWrap>()
        val cursor = db.query(
            TABLE_WRAPS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_WRAP_CREATED_AT DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                val wrapId = it.getLong(it.getColumnIndexOrThrow(COLUMN_WRAP_ID))
                val student = it.getString(it.getColumnIndexOrThrow(COLUMN_WRAP_STUDENT_NAME))
                val title = it.getString(it.getColumnIndexOrThrow(COLUMN_WRAP_TITLE)) ?: ""
                val notes = it.getString(it.getColumnIndexOrThrow(COLUMN_WRAP_NOTES)) ?: ""
                val createdAt = it.getLong(it.getColumnIndexOrThrow(COLUMN_WRAP_CREATED_AT))

                val innerSessions = getSessionsForWrap(wrapId)
                wraps.add(
                    SessionWrap(
                        id = wrapId,
                        studentName = student,
                        title = title,
                        notes = notes,
                        createdAt = createdAt,
                        sessions = innerSessions
                    )
                )
            }
        }
        return wraps
    }

    fun getSessionsForWrap(wrapId: Long): List<TutorLog> {
        val db = readableDatabase
        val list = mutableListOf<TutorLog>()
        val cursor = db.query(
            TABLE_LOGS,
            null,
            "$COLUMN_LOG_WRAP_ID = ?",
            arrayOf(wrapId.toString()),
            null,
            null,
            "$COLUMN_DATE DESC, $COLUMN_START_TIME DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToLog(it))
            }
        }
        return list
    }

    fun getUnwrappedLogs(): List<TutorLog> {
        val db = readableDatabase
        val list = mutableListOf<TutorLog>()
        val cursor = db.query(
            TABLE_LOGS,
            null,
            "$COLUMN_LOG_WRAP_ID IS NULL",
            null,
            null,
            null,
            "$COLUMN_DATE DESC, $COLUMN_START_TIME DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(cursorToLog(it))
            }
        }
        return list
    }

    private fun cursorToLog(cursor: Cursor): TutorLog {
        val wrapCol = cursor.getColumnIndex(COLUMN_LOG_WRAP_ID)
        val wrapId = if (wrapCol != -1 && !cursor.isNull(wrapCol)) cursor.getLong(wrapCol) else null
        return TutorLog(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
            studentName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STUDENT_NAME)),
            date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
            startTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_START_TIME)),
            endTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_END_TIME)),
            notes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTES)) ?: "",
            createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT)),
            wrapId = wrapId
        )
    }
}
