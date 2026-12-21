package com.mightypen.tutorlog.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mightypen.tutorlog.model.SessionWrap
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

/**
 * Modern retro card displaying a wrapped bundle of tutoring sessions.
 * Replaces individual session cards with a single consolidated card.
 * Tapping expands to reveal all nested sessions, with an option to unwrap.
 */
@Composable
fun SessionWrapCard(
    wrap: SessionWrap,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onUnwrap: () -> Unit,
    onDeleteWrap: (deleteInnerSessions: Boolean) -> Unit
) {
    var showUnwrapConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    RetroCard(
        backgroundColor = PaperCream,
        borderColor = CaribbeanDark,
        shadowColor = Caribbean.copy(alpha = 0.45f),
        cornerRadius = 10.dp,
        borderWidth = 1.75.dp,
        shadowOffset = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header Badge Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Retro Folder / Wrap Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(SinopiaContainer, RoundedCornerShape(6.dp))
                            .border(1.dp, Sinopia.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.FolderZip,
                                contentDescription = null,
                                tint = Sinopia,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            val badgeText = if (wrap.isMultiStudent) {
                                "WRAPPED BUNDLE • ${wrap.studentNames.size} STUDENTS (${wrap.sessionCount})"
                            } else {
                                "WRAPPED BUNDLE • ${wrap.sessionCount} SESSIONS"
                            }
                            Text(
                                text = badgeText,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = Sinopia,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                DurationPill(durationText = wrap.formattedDuration)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Info Row: Student name & Date range
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = wrap.formattedStudentsSummary,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = InkDark
                    )

                    if (wrap.title.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = wrap.title,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Caribbean
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = wrap.formattedDateRange,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = CaribbeanDark,
                        letterSpacing = 0.4.sp
                    )
                }

                // Expand/Collapse Chevron Button
                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = Caribbean,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Optional wrap summary / notes
            if (wrap.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = wrap.notes,
                    fontSize = 12.sp,
                    color = InkMuted,
                    lineHeight = 16.sp
                )
            }

            // Expanded Section: Inner Sessions List & Wrap Actions
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    HorizontalDivider(
                        color = VanillaDark,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Text(
                        text = "ENCLOSED SESSIONS (${wrap.sessionCount}):",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = Caribbean,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Nested session cards
                    wrap.sessions.forEachIndexed { index, session ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(Vanilla.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                .border(1.dp, VanillaDark.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                .padding(10.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val studentPrefix = if (wrap.isMultiStudent) "${session.formattedStudentsSummary} • " else ""
                                    Text(
                                        text = "${index + 1}. $studentPrefix${session.formattedDate} (${session.dayOfWeek})",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = InkDark
                                    )
                                    Text(
                                        text = session.formattedDuration,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = Sinopia
                                    )
                                }

                                Spacer(modifier = Modifier.height(3.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = Caribbean,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = session.formattedTimeRange,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = InkMuted
                                    )
                                }

                                if (session.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = session.notes,
                                        fontSize = 11.sp,
                                        color = InkDark.copy(alpha = 0.85f),
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bottom Action Row inside wrap: Unwrap & Delete Wrap
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Delete Wrap Button
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete wrap",
                                tint = InkMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Unwrap Button (Restores sessions to standalone)
                        RetroButton(
                            text = "UNWRAP SESSIONS",
                            leadingIcon = {
                                Icon(
                                    Icons.Default.LayersClear,
                                    contentDescription = null,
                                    tint = Caribbean,
                                    modifier = Modifier.size(13.dp)
                                )
                            },
                            backgroundColor = CaribbeanContainer,
                            contentColor = CaribbeanDark,
                            borderColor = Caribbean,
                            shadowColor = InkDark.copy(alpha = 0.3f),
                            onClick = { showUnwrapConfirm = true }
                        )
                    }
                }
            }
        }
    }

    // Unwrap Confirmation Dialog
    if (showUnwrapConfirm) {
        AlertDialog(
            onDismissRequest = { showUnwrapConfirm = false },
            title = {
                Text(
                    text = "UNWRAP SESSIONS?",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Caribbean
                )
            },
            text = {
                Text(
                    text = "This will release the ${wrap.sessionCount} sessions back into individual list entries. None of your session data or notes will be lost.",
                    color = InkDark,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUnwrapConfirm = false
                        onUnwrap()
                    }
                ) {
                    Text("UNWRAP", color = Sinopia, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnwrapConfirm = false }) {
                    Text("CANCEL", color = Caribbean, fontFamily = FontFamily.Monospace)
                }
            },
            containerColor = PaperCream
        )
    }

    // Delete Wrap Options Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    text = "REMOVE WRAP BUNDLE",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Sinopia
                )
            },
            text = {
                Text(
                    text = "Would you like to just unwrap (keep individual sessions), or permanently delete all ${wrap.sessionCount} sessions inside this wrap?",
                    color = InkDark,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteWrap(true)
                    }
                ) {
                    Text("DELETE ALL SESSIONS", color = Sinopia, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteWrap(false)
                    }
                ) {
                    Text("JUST UNWRAP (KEEP SESSIONS)", color = Caribbean, fontFamily = FontFamily.Monospace)
                }
            },
            containerColor = PaperCream
        )
    }
}
