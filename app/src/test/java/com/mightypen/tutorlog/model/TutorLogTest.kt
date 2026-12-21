package com.mightypen.tutorlog.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TutorLogTest {

    @Test
    fun parseStudentNames_singleStudent() {
        val names = TutorLog.parseStudentNames("Alex")
        assertEquals(listOf("Alex"), names)
    }

    @Test
    fun parseStudentNames_commaSeparated() {
        val names = TutorLog.parseStudentNames("Alex, Emma, Lucas")
        assertEquals(listOf("Alex", "Emma", "Lucas"), names)
    }

    @Test
    fun parseStudentNames_ampersandSeparated() {
        val names = TutorLog.parseStudentNames("Alex & Emma")
        assertEquals(listOf("Alex", "Emma"), names)
    }

    @Test
    fun parseStudentNames_andSeparated() {
        val names = TutorLog.parseStudentNames("Alex and Emma")
        assertEquals(listOf("Alex", "Emma"), names)
    }

    @Test
    fun parseStudentNames_duplicatesRemoved() {
        val names = TutorLog.parseStudentNames("Alex, Emma, Alex")
        assertEquals(listOf("Alex", "Emma"), names)
    }

    @Test
    fun parseStudentNames_emptyAndWhitespace() {
        assertTrue(TutorLog.parseStudentNames("").isEmpty())
        assertTrue(TutorLog.parseStudentNames("   ").isEmpty())
    }

    @Test
    fun formattedStudentsSummary_variants() {
        val logSingle = TutorLog(studentName = "Alex", date = "2026-11-16", startTime = "10:00", endTime = "11:00")
        assertEquals("Alex", logSingle.formattedStudentsSummary)
        assertFalse(logSingle.isMultiStudent)

        val logDouble = TutorLog(studentName = "Alex, Emma", date = "2026-11-16", startTime = "10:00", endTime = "11:00")
        assertEquals("Alex & Emma", logDouble.formattedStudentsSummary)
        assertTrue(logDouble.isMultiStudent)

        val logTriple = TutorLog(studentName = "Alex, Emma, Lucas", date = "2026-11-16", startTime = "10:00", endTime = "11:00")
        assertEquals("Alex, Emma & Lucas", logTriple.formattedStudentsSummary)
        assertTrue(logTriple.isMultiStudent)

        val logFour = TutorLog(studentName = "Alex, Emma, Lucas, Sarah", date = "2026-11-16", startTime = "10:00", endTime = "11:00")
        assertEquals("Alex, Emma +2", logFour.formattedStudentsSummary)
        assertTrue(logFour.isMultiStudent)
    }

    @Test
    fun sessionWrap_aggregatesMultiStudentSessions() {
        val session1 = TutorLog(id = 1L, studentName = "Alex, Emma", date = "2026-11-10", startTime = "10:00", endTime = "11:00")
        val session2 = TutorLog(id = 2L, studentName = "Lucas", date = "2026-11-12", startTime = "14:00", endTime = "15:30")

        val wrap = SessionWrap(
            id = 10L,
            studentName = "Alex, Emma, Lucas",
            title = "Group Bundle",
            sessions = listOf(session1, session2)
        )

        assertEquals(listOf("Alex", "Emma", "Lucas"), wrap.studentNames)
        assertTrue(wrap.isMultiStudent)
        assertEquals("Alex, Emma & Lucas", wrap.formattedStudentsSummary)
        assertEquals(150L, wrap.totalMinutes)
        assertEquals("2h 30m", wrap.formattedDuration)
    }
}
