package com.mightypen.tutorlog.data

import android.content.Context
import com.mightypen.tutorlog.model.SessionWrap
import com.mightypen.tutorlog.model.TutorLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class TutorRepository(context: Context) {
    private val dbHelper = TutorDatabaseHelper(context.applicationContext)

    private val _logsFlow = MutableStateFlow<List<TutorLog>>(emptyList())
    val logsFlow: StateFlow<List<TutorLog>> = _logsFlow.asStateFlow()

    private val _wrapsFlow = MutableStateFlow<List<SessionWrap>>(emptyList())
    val wrapsFlow: StateFlow<List<SessionWrap>> = _wrapsFlow.asStateFlow()

    private val _studentNamesFlow = MutableStateFlow<List<String>>(emptyList())
    val studentNamesFlow: StateFlow<List<String>> = _studentNamesFlow.asStateFlow()

    suspend fun refresh() = withContext(Dispatchers.IO) {
        val logs = dbHelper.getAllLogs()
        val wraps = dbHelper.getAllWraps()
        val students = dbHelper.getDistinctStudentNames()
        _logsFlow.value = logs
        _wrapsFlow.value = wraps
        _studentNamesFlow.value = students
    }

    suspend fun addLog(log: TutorLog): Long = withContext(Dispatchers.IO) {
        val id = dbHelper.insertLog(log)
        refresh()
        id
    }

    suspend fun updateLog(log: TutorLog): Boolean = withContext(Dispatchers.IO) {
        val rows = dbHelper.updateLog(log)
        refresh()
        rows > 0
    }

    suspend fun deleteLog(id: Long): Boolean = withContext(Dispatchers.IO) {
        val rows = dbHelper.deleteLog(id)
        refresh()
        rows > 0
    }

    suspend fun wrapSessions(
        studentName: String,
        title: String,
        notes: String,
        sessionIds: List<Long>
    ): Long = withContext(Dispatchers.IO) {
        val id = dbHelper.createWrap(studentName, title, notes, sessionIds)
        refresh()
        id
    }

    suspend fun unwrapSessions(wrapId: Long): Boolean = withContext(Dispatchers.IO) {
        val result = dbHelper.unwrapSessions(wrapId)
        refresh()
        result
    }

    suspend fun deleteWrap(wrapId: Long, deleteInnerSessions: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        val result = if (deleteInnerSessions) {
            dbHelper.deleteWrapAndSessions(wrapId)
        } else {
            dbHelper.unwrapSessions(wrapId)
        }
        refresh()
        result
    }

    suspend fun getLogsUpToDate(maxDate: String): List<TutorLog> = withContext(Dispatchers.IO) {
        dbHelper.getLogsUpToDate(maxDate)
    }

    /**
     * Formats tutoring logs and wraps into a professional, cleanly aligned modern retro ledger summary.
     */
    fun formatLedgerForSharing(
        logs: List<TutorLog>,
        wraps: List<SessionWrap> = emptyList(),
        periodTitle: String = "ALL LOGS UP TO TODAY"
    ): String {
        if (logs.isEmpty()) {
            return "TUTOR LOG REPORT\nNo tutoring sessions recorded."
        }

        val totalMinutes = logs.sumOf { it.durationMinutes }
        val totalHours = totalMinutes / 60
        val remainingMinutes = totalMinutes % 60
        val durationSummary = when {
            totalHours > 0 && remainingMinutes > 0 -> "${totalHours}h ${remainingMinutes}m"
            totalHours > 0 -> "${totalHours}h"
            else -> "${remainingMinutes}m"
        }

        val uniqueStudents = logs.flatMap { it.studentNames }.filter { it.isNotBlank() }.distinct().size
        val todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.getDefault()))

        val sb = StringBuilder()
        sb.append("╔══════════════════════════════════════════╗\n")
        sb.append("║           TUTOR ACTIVITY LOG             ║\n")
        sb.append("╚══════════════════════════════════════════╝\n")
        sb.append("Period: $periodTitle\n")
        sb.append("Exported: $todayStr\n")
        sb.append("Total Sessions: ${logs.size}\n")
        if (wraps.isNotEmpty()) {
            sb.append("Wrapped Bundles: ${wraps.size}\n")
        }
        sb.append("Total Hours Logged: $durationSummary\n")
        if (uniqueStudents > 0) {
            sb.append("Students: $uniqueStudents\n")
        }
        sb.append("──────────────────────────────────────────\n")

        // If there are wraps, show wraps section
        if (wraps.isNotEmpty()) {
            sb.append("WRAPPED SESSION PACKAGES:\n\n")
            wraps.forEachIndexed { index, wrap ->
                val num = (index + 1).toString().padStart(2, '0')
                sb.append("[$num] ${wrap.formattedStudentsSummary} - ${wrap.formattedDateRange}\n")
                if (wrap.title.isNotBlank()) {
                    sb.append("     Package: ${wrap.title}\n")
                }
                sb.append("     Sessions: ${wrap.sessionCount} (${wrap.formattedDuration})\n")
                if (wrap.isMultiStudent) {
                    sb.append("     Students: ${wrap.studentNames.joinToString(", ")}\n")
                }
                if (wrap.notes.isNotBlank()) {
                    sb.append("     Summary: ${wrap.notes.trim()}\n")
                }
                sb.append("     Detailed dates: ")
                val datesSummary = wrap.sessions.joinToString(", ") {
                    "${if (wrap.isMultiStudent) "${it.studentName}: " else ""}${it.formattedDate} (${it.formattedDuration})"
                }
                sb.append(datesSummary).append("\n\n")
            }
            sb.append("──────────────────────────────────────────\n")
        }

        sb.append("SESSION DETAILS:\n\n")
        logs.forEachIndexed { index, log ->
            val num = (index + 1).toString().padStart(2, '0')
            val wrappedBadge = if (log.wrapId != null) " [WRAPPED]" else ""
            sb.append("[$num] ${log.formattedDate} (${log.dayOfWeek})$wrappedBadge\n")
            sb.append("     Student: ${log.studentName.ifBlank { "General Tutoring" }}\n")
            sb.append("     Time:    ${log.formattedTimeRange} (${log.formattedDuration})\n")
            if (log.notes.isNotBlank()) {
                val indentedNotes = log.notes.trim().lines().joinToString("\n              ")
                sb.append("     Notes:   $indentedNotes\n")
            }
            sb.append("\n")
        }

        sb.append("──────────────────────────────────────────\n")
        sb.append("Generated with Tutor Log\n")
        return sb.toString()
    }
}
