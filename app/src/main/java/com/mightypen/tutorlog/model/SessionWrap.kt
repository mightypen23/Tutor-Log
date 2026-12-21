package com.mightypen.tutorlog.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Data model representing a wrapped group/bundle of individual tutoring sessions.
 * Supports single or multi-student session wraps.
 */
data class SessionWrap(
    val id: Long = 0L,
    val studentName: String,
    val title: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val sessions: List<TutorLog> = emptyList()
) {
    /**
     * Total duration in minutes across all bundled sessions.
     */
    val totalMinutes: Long
        get() = sessions.sumOf { it.durationMinutes }

    /**
     * Formats total duration into human-readable text (e.g. "6h 30m" or "45m").
     */
    val formattedDuration: String
        get() {
            val total = totalMinutes
            val hours = total / 60
            val minutes = total % 60
            return when {
                hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
                hours > 0 -> "${hours}h"
                else -> "${minutes}m"
            }
        }

    val sessionCount: Int
        get() = sessions.size

    val earliestDate: String
        get() = sessions.minOfOrNull { it.date } ?: ""

    val latestDate: String
        get() = sessions.maxOfOrNull { it.date } ?: ""

    /**
     * Distinct individual students who have sessions in this wrap.
     */
    val studentNames: List<String>
        get() {
            val list = sessions.flatMap { it.studentNames }.filter { it.isNotBlank() }.distinct()
            return if (list.isNotEmpty()) list else if (studentName.isNotBlank()) TutorLog.parseStudentNames(studentName) else emptyList()
        }

    /**
     * Formatted string summarizing all students in this wrap.
     */
    val formattedStudentsSummary: String
        get() {
            val list = studentNames
            return when {
                list.isEmpty() -> studentName.ifBlank { "General Tutoring" }
                list.size == 1 -> list[0]
                list.size == 2 -> "${list[0]} & ${list[1]}"
                list.size == 3 -> "${list[0]}, ${list[1]} & ${list[2]}"
                else -> "${list[0]}, ${list[1]} +${list.size - 2}"
            }
        }

    val isMultiStudent: Boolean
        get() = studentNames.size > 1

    /**
     * Displays friendly date range (e.g. "Oct 01 – Oct 15, 2026" or single date if on same day).
     */
    val formattedDateRange: String
        get() {
            if (sessions.isEmpty()) return ""
            val early = earliestDate
            val late = latestDate
            return if (early == late) {
                formatDateStr(early)
            } else {
                "${formatDateStr(early)} – ${formatDateStr(late)}"
            }
        }

    private fun formatDateStr(dateStr: String): String {
        return try {
            val parsed = LocalDate.parse(dateStr)
            parsed.format(DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.getDefault()))
        } catch (_: Exception) {
            dateStr
        }
    }
}
