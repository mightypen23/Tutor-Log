package com.mightypen.tutorlog.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mightypen.tutorlog.model.TutorLog
import com.mightypen.tutorlog.ui.components.DurationPill
import com.mightypen.tutorlog.ui.components.RetroButton
import com.mightypen.tutorlog.ui.components.RetroCard
import com.mightypen.tutorlog.ui.components.RetroDatePicker
import com.mightypen.tutorlog.ui.components.RetroPill
import com.mightypen.tutorlog.ui.theme.Caribbean
import com.mightypen.tutorlog.ui.theme.CaribbeanContainer
import com.mightypen.tutorlog.ui.theme.CaribbeanDark
import com.mightypen.tutorlog.ui.theme.InkDark
import com.mightypen.tutorlog.ui.theme.InkMuted
import com.mightypen.tutorlog.ui.theme.PaperCream
import com.mightypen.tutorlog.ui.theme.Sinopia
import com.mightypen.tutorlog.ui.theme.SinopiaContainer
import com.mightypen.tutorlog.ui.theme.Vanilla
import com.mightypen.tutorlog.ui.theme.VanillaDark
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun WrapSessionsDialog(
    allLogs: List<TutorLog>,
    studentSuggestions: List<String>,
    onDismiss: () -> Unit,
    onConfirmWrap: (
        studentName: String,
        title: String,
        notes: String,
        sessionIds: List<Long>
    ) -> Unit
) {
    // Only unwrapped logs can be wrapped
    val unwrappedLogs = remember(allLogs) {
        allLogs.filter { it.wrapId == null }
    }

    // Students who actually have unwrapped logs
    val availableStudents = remember(unwrappedLogs, studentSuggestions) {
        val fromLogs = unwrappedLogs.flatMap { it.studentNames }.filter { it.isNotBlank() }.distinct()
        if (fromLogs.isNotEmpty()) fromLogs else studentSuggestions
    }

    // Multi-select students: defaults to all available students
    var selectedStudents by remember(availableStudents) {
        mutableStateOf(availableStudents.toSet())
    }

    // Date range filters (Start Date & End Date)
    val today = remember { LocalDate.now() }
    var startDate by remember { mutableStateOf(today.minusMonths(1)) }
    var endDate by remember { mutableStateOf(today) }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    // Optional wrap bundle title and notes
    var wrapTitle by remember { mutableStateOf("") }
    var wrapNotes by remember { mutableStateOf("") }

    // Filter candidate sessions by selected students and date range
    val candidateSessions = remember(unwrappedLogs, selectedStudents, startDate, endDate) {
        val startStr = startDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val endStr = endDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

        unwrappedLogs.filter { log ->
            val matchesStudent = selectedStudents.isEmpty() || log.studentNames.any { selectedStudents.contains(it) }
            val matchesDate = log.date in startStr..endStr
            matchesStudent && matchesDate
        }
    }

    // Selected session IDs within candidate list
    var selectedSessionIds by remember(candidateSessions) {
        mutableStateOf(candidateSessions.map { it.id }.toSet())
    }

    // Total selected minutes & formatted duration
    val totalSelectedMinutes by remember(selectedSessionIds, candidateSessions) {
        derivedStateOf {
            candidateSessions.filter { selectedSessionIds.contains(it.id) }
                .sumOf { it.durationMinutes }
        }
    }

    val selectedDurationText by remember(totalSelectedMinutes) {
        derivedStateOf {
            val hours = totalSelectedMinutes / 60
            val mins = totalSelectedMinutes % 60
            when {
                hours > 0 && mins > 0 -> "${hours}h ${mins}m"
                hours > 0 -> "${hours}h"
                else -> "${mins}m"
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            RetroCard(
                backgroundColor = PaperCream,
                borderColor = Caribbean,
                shadowColor = Caribbean.copy(alpha = 0.5f),
                cornerRadius = 14.dp,
                borderWidth = 2.dp,
                shadowOffset = 5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.FolderZip,
                                    contentDescription = null,
                                    tint = Sinopia,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "WRAP SESSIONS",
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    color = Caribbean,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Text(
                                text = "Consolidate individual logs into one bundle",
                                fontSize = 11.sp,
                                color = InkMuted
                            )
                        }

                        RetroPill(
                            text = "BUNDLE",
                            backgroundColor = SinopiaContainer,
                            textColor = Sinopia,
                            borderColor = Sinopia.copy(alpha = 0.5f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 1. Multi-Student Selector Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "1. SELECT STUDENTS (${selectedStudents.size}/${availableStudents.size}):",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Caribbean,
                            letterSpacing = 0.8.sp
                        )

                        if (availableStudents.isNotEmpty()) {
                            val isAllSelected = selectedStudents.containsAll(availableStudents)
                            Text(
                                text = if (isAllSelected) "Clear All" else "Select All",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Sinopia,
                                modifier = Modifier
                                    .clickable {
                                        selectedStudents = if (isAllSelected) emptySet() else availableStudents.toSet()
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (availableStudents.isEmpty()) {
                        Text(
                            text = "No unwrapped student sessions found.",
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableStudents.forEach { student ->
                                val isSelected = selectedStudents.contains(student)
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (isSelected) Sinopia else PaperCream,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) InkDark else Caribbean.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedStudents = if (isSelected) {
                                                selectedStudents - student
                                            } else {
                                                selectedStudents + student
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = (if (isSelected) "✓ " else "") + student,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else Caribbean
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Date Range Row
                    Text(
                        text = "2. DATE RANGE:",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Caribbean,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Start Date Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White, RoundedCornerShape(8.dp))
                                .border(1.dp, VanillaDark, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showStartDatePicker = true }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text(text = "FROM", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Caribbean)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Sinopia, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = startDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.getDefault())),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = InkDark
                                    )
                                }
                            }
                        }

                        // End Date Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White, RoundedCornerShape(8.dp))
                                .border(1.dp, VanillaDark, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showEndDatePicker = true }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Text(text = "TO", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Caribbean)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Caribbean, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = endDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.getDefault())),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = InkDark
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Candidate Sessions List Header with Select All
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "3. SESSIONS TO INCLUDE (${selectedSessionIds.size}/${candidateSessions.size}):",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Caribbean,
                            letterSpacing = 0.5.sp
                        )

                        if (candidateSessions.isNotEmpty()) {
                            Text(
                                text = if (selectedSessionIds.size == candidateSessions.size) "Deselect All" else "Select All",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Sinopia,
                                modifier = Modifier
                                    .clickable {
                                        selectedSessionIds = if (selectedSessionIds.size == candidateSessions.size) {
                                            emptySet()
                                        } else {
                                            candidateSessions.map { it.id }.toSet()
                                        }
                                    }
                                    .padding(4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Scrollable Candidate Sessions Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp, max = 180.dp)
                            .background(Vanilla.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                            .border(1.dp, VanillaDark, RoundedCornerShape(8.dp))
                            .padding(6.dp)
                    ) {
                        if (candidateSessions.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No unwrapped sessions found for selected student(s) and date range.",
                                    fontSize = 12.sp,
                                    color = InkMuted,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                items(candidateSessions, key = { it.id }) { session ->
                                    val isChecked = selectedSessionIds.contains(session.id)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable {
                                                selectedSessionIds = if (isChecked) {
                                                    selectedSessionIds - session.id
                                                } else {
                                                    selectedSessionIds + session.id
                                                }
                                            }
                                            .padding(vertical = 4.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = {
                                                selectedSessionIds = if (isChecked) {
                                                    selectedSessionIds - session.id
                                                } else {
                                                    selectedSessionIds + session.id
                                                }
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = Sinopia,
                                                uncheckedColor = Caribbean
                                            ),
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                // Show student name on each candidate session
                                                Text(
                                                    text = "${session.studentName} • ${session.formattedDate} (${session.dayOfWeek})",
                                                    fontSize = 12.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    color = InkDark
                                                )
                                                Text(
                                                    text = session.formattedDuration,
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Sinopia
                                                )
                                            }
                                            Text(
                                                text = session.formattedTimeRange + if (session.notes.isNotBlank()) " • ${session.notes}" else "",
                                                fontSize = 11.sp,
                                                color = InkMuted,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = VanillaDark.copy(alpha = 0.5f), thickness = 0.5.dp)
                                }
                            }
                        }
                    }

                    // Selected summary pill
                    if (selectedSessionIds.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val includedStudentsCount = candidateSessions
                                .filter { selectedSessionIds.contains(it.id) }
                                .map { it.studentName }
                                .distinct()
                                .size
                            val studentCountLabel = if (includedStudentsCount > 1) " ($includedStudentsCount students)" else ""

                            Text(
                                text = "Selected: ${selectedSessionIds.size} sessions$studentCountLabel",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Caribbean
                            )
                            DurationPill(durationText = selectedDurationText)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Optional Title
                    OutlinedTextField(
                        value = wrapTitle,
                        onValueChange = { wrapTitle = it },
                        placeholder = { Text("Bundle label (optional, e.g. Oct 1st Half / Group Study)", fontSize = 12.sp, color = InkMuted.copy(alpha = 0.7f)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Caribbean,
                            unfocusedBorderColor = VanillaDark,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = InkDark,
                            unfocusedTextColor = InkDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dialog Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("CANCEL", color = Caribbean, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        RetroButton(
                            text = if (selectedSessionIds.isNotEmpty()) "WRAP (${selectedSessionIds.size}) SESSIONS" else "SELECT SESSIONS",
                            backgroundColor = if (selectedSessionIds.isNotEmpty()) Sinopia else VanillaDark,
                            contentColor = Color.White,
                            borderColor = InkDark,
                            shadowColor = Caribbean.copy(alpha = 0.5f),
                            onClick = {
                                if (selectedSessionIds.isNotEmpty()) {
                                    val includedSessions = candidateSessions.filter { selectedSessionIds.contains(it.id) }
                                    val studentsInWrap = includedSessions.flatMap { it.studentNames }.filter { it.isNotBlank() }.distinct()
                                    val effectiveStudentName = when {
                                        studentsInWrap.isEmpty() -> "General Tutoring"
                                        studentsInWrap.size == 1 -> studentsInWrap[0]
                                        else -> studentsInWrap.joinToString(", ")
                                    }
                                    onConfirmWrap(
                                        effectiveStudentName,
                                        wrapTitle.trim(),
                                        wrapNotes.trim(),
                                        selectedSessionIds.toList()
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Pickers
    if (showStartDatePicker) {
        RetroDatePicker(
            initialDate = startDate,
            onDateSelected = { startDate = it },
            onDismiss = { showStartDatePicker = false }
        )
    }

    if (showEndDatePicker) {
        RetroDatePicker(
            initialDate = endDate,
            onDateSelected = { endDate = it },
            onDismiss = { showEndDatePicker = false }
        )
    }
}
