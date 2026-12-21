package com.mightypen.tutorlog.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mightypen.tutorlog.data.TutorRepository
import com.mightypen.tutorlog.model.LedgerFeedItem
import com.mightypen.tutorlog.model.SessionWrap
import com.mightypen.tutorlog.model.TutorLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class DateFilterMode(val label: String) {
    ALL("All Time"),
    UP_TO_TODAY("Up to Today"),
    THIS_MONTH("This Month"),
    THIS_WEEK("This Week"),
    TODAY("Today")
}

enum class ShareScope(val label: String) {
    UP_TO_TODAY("All Logs Up to Today"),
    ALL_TIME("All Recorded Logs"),
    FILTERED("Current Filtered View")
}

enum class LedgerTab(val label: String) {
    LOGGED("Logged"),
    WRAPPED("Wrapped"),
    ALL("All")
}

data class TutorUiState(
    val logs: List<TutorLog> = emptyList(),
    val wraps: List<SessionWrap> = emptyList(),
    val feedItems: List<LedgerFeedItem> = emptyList(),
    val filteredLogs: List<TutorLog> = emptyList(),
    val studentSuggestions: List<String> = emptyList(),
    val searchQuery: String = "",
    val filterMode: DateFilterMode = DateFilterMode.ALL,
    val selectedTab: LedgerTab = LedgerTab.LOGGED,
    val isAddEditOpen: Boolean = false,
    val editingLog: TutorLog? = null,
    val isShareOpen: Boolean = false,
    val shareScope: ShareScope = ShareScope.UP_TO_TODAY,
    val isWrapDialogOpen: Boolean = false,
    val expandedWrapIds: Set<Long> = emptySet(),
    val totalMinutes: Long = 0L,
    val formattedTotalTime: String = "0h 0m",
    val uniqueStudentCount: Int = 0,
    val totalSessionCount: Int = 0,
    val unwrappedCount: Int = 0,
    val wrappedCount: Int = 0,
    val allCount: Int = 0,
    val hoursLabel: String = "LOGGED HOURS",
    val sessionsLabel: String = "SESSIONS",
    val studentsLabel: String = "STUDENTS"
)

class TutorViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TutorRepository(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterMode = MutableStateFlow(DateFilterMode.ALL)
    val filterMode: StateFlow<DateFilterMode> = _filterMode.asStateFlow()

    private val _selectedTab = MutableStateFlow(LedgerTab.LOGGED)
    val selectedTab: StateFlow<LedgerTab> = _selectedTab.asStateFlow()

    private val _isAddEditOpen = MutableStateFlow(false)
    val isAddEditOpen: StateFlow<Boolean> = _isAddEditOpen.asStateFlow()

    private val _editingLog = MutableStateFlow<TutorLog?>(null)
    val editingLog: StateFlow<TutorLog?> = _editingLog.asStateFlow()

    private val _isShareOpen = MutableStateFlow(false)
    val isShareOpen: StateFlow<Boolean> = _isShareOpen.asStateFlow()

    private val _shareScope = MutableStateFlow(ShareScope.UP_TO_TODAY)
    val shareScope: StateFlow<ShareScope> = _shareScope.asStateFlow()

    private val _isWrapDialogOpen = MutableStateFlow(false)
    val isWrapDialogOpen: StateFlow<Boolean> = _isWrapDialogOpen.asStateFlow()

    private val _expandedWrapIds = MutableStateFlow<Set<Long>>(emptySet())
    val expandedWrapIds: StateFlow<Set<Long>> = _expandedWrapIds.asStateFlow()

    // Combining data flows and UI controls
    private val dataFlow = combine(
        repository.logsFlow,
        repository.wrapsFlow,
        repository.studentNamesFlow
    ) { logs, wraps, studentNames ->
        Triple(logs, wraps, studentNames)
    }

    private val filterFlow = combine(
        _searchQuery,
        _filterMode,
        _selectedTab
    ) { query, filter, tab ->
        Triple(query, filter, tab)
    }

    private val dialogFlow = combine(
        _isAddEditOpen,
        _editingLog,
        _isShareOpen,
        _shareScope,
        _isWrapDialogOpen
    ) { addEditOpen, editing, shareOpen, scope, wrapOpen ->
        DialogState(addEditOpen, editing, shareOpen, scope, wrapOpen)
    }

    private data class DialogState(
        val isAddEditOpen: Boolean,
        val editingLog: TutorLog?,
        val isShareOpen: Boolean,
        val shareScope: ShareScope,
        val isWrapDialogOpen: Boolean
    )

    val uiState: StateFlow<TutorUiState> = combine(
        dataFlow,
        filterFlow,
        dialogFlow,
        _expandedWrapIds
    ) { (logs, wraps, studentSuggestions), (query, filter, tab), dialogState, expandedWrapIds ->
        val today = LocalDate.now()
        val todayStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)

        // Helper date matching function
        fun isDateMatchingFilter(dateStr: String): Boolean {
            return when (filter) {
                DateFilterMode.ALL -> true
                DateFilterMode.UP_TO_TODAY -> dateStr <= todayStr
                DateFilterMode.TODAY -> dateStr == todayStr
                DateFilterMode.THIS_WEEK -> {
                    try {
                        val parsed = LocalDate.parse(dateStr)
                        val startOfWeek = today.minusDays(today.dayOfWeek.value.toLong() - 1)
                        !parsed.isBefore(startOfWeek) && !parsed.isAfter(today)
                    } catch (_: Exception) {
                        true
                    }
                }
                DateFilterMode.THIS_MONTH -> {
                    try {
                        val parsed = LocalDate.parse(dateStr)
                        parsed.year == today.year && parsed.month == today.month
                    } catch (_: Exception) {
                        true
                    }
                }
            }
        }

        // Helper query matching function for log
        fun isLogMatchingQuery(log: TutorLog): Boolean {
            if (query.isBlank()) return true
            return log.studentNames.any { it.contains(query, ignoreCase = true) } ||
                    log.studentName.contains(query, ignoreCase = true) ||
                    log.notes.contains(query, ignoreCase = true)
        }

        // Total counts for tab badges (unwrapped vs wrapped vs all)
        val unwrappedCount = logs.count { it.wrapId == null }
        val wrappedCount = logs.count { it.wrapId != null }
        val allCount = logs.size

        // Standalone (unwrapped) items matching search and date filters
        val matchingStandaloneLogs = logs
            .filter { it.wrapId == null }
            .filter { log -> isDateMatchingFilter(log.date) && isLogMatchingQuery(log) }

        val standaloneItems = matchingStandaloneLogs
            .map { LedgerFeedItem.StandaloneSession(it) }

        // Wrapped session bundles matching search and date filters
        val matchingWraps = wraps.filter { wrap ->
            val queryMatches = if (query.isBlank()) true else {
                wrap.studentName.contains(query, ignoreCase = true) ||
                        wrap.studentNames.any { it.contains(query, ignoreCase = true) } ||
                        wrap.title.contains(query, ignoreCase = true) ||
                        wrap.notes.contains(query, ignoreCase = true) ||
                        wrap.sessions.any { isLogMatchingQuery(it) }
            }

            val dateMatches = if (filter == DateFilterMode.ALL) true else {
                wrap.sessions.any { isDateMatchingFilter(it.date) }
            }

            queryMatches && dateMatches
        }

        val wrappedItems = matchingWraps.map { LedgerFeedItem.WrappedSessionBundle(it) }

        // Calculate feed items, stats, and dashboard labels according to the selected tab
        val feedItems: List<LedgerFeedItem>
        val activeMinutes: Long
        val activeSessionCount: Int
        val activeStudentCount: Int
        val hoursLabel: String
        val sessionsLabel: String
        val studentsLabel: String

        when (tab) {
            LedgerTab.LOGGED -> {
                feedItems = standaloneItems.sortedWith(
                    compareByDescending<LedgerFeedItem> { it.sortDate }.thenByDescending { it.sortTime }
                )
                activeMinutes = matchingStandaloneLogs.sumOf { it.durationMinutes }
                activeSessionCount = matchingStandaloneLogs.size
                activeStudentCount = matchingStandaloneLogs.flatMap { it.studentNames }.filter { it.isNotBlank() }.distinct().size
                hoursLabel = "LOGGED HOURS"
                sessionsLabel = "SESSIONS"
                studentsLabel = "STUDENTS"
            }
            LedgerTab.WRAPPED -> {
                feedItems = wrappedItems.sortedWith(
                    compareByDescending<LedgerFeedItem> { it.sortDate }.thenByDescending { it.sortTime }
                )
                activeMinutes = matchingWraps.sumOf { it.totalMinutes }
                activeSessionCount = matchingWraps.sumOf { it.sessionCount }
                activeStudentCount = matchingWraps.flatMap { it.studentNames }.distinct().size
                hoursLabel = "PAID / WRAPPED"
                sessionsLabel = if (matchingWraps.size == 1) "IN 1 WRAP" else "IN ${matchingWraps.size} WRAPS"
                studentsLabel = "STUDENTS"
            }
            LedgerTab.ALL -> {
                feedItems = (standaloneItems + wrappedItems).sortedWith(
                    compareByDescending<LedgerFeedItem> { it.sortDate }.thenByDescending { it.sortTime }
                )
                val allFilteredLogs = logs.filter { log -> isDateMatchingFilter(log.date) && isLogMatchingQuery(log) }
                activeMinutes = allFilteredLogs.sumOf { it.durationMinutes }
                activeSessionCount = allFilteredLogs.size
                activeStudentCount = allFilteredLogs.flatMap { it.studentNames }.filter { it.isNotBlank() }.distinct().size
                hoursLabel = "TOTAL HOURS"
                sessionsLabel = "ALL SESSIONS"
                studentsLabel = "STUDENTS"
            }
        }

        val hours = activeMinutes / 60
        val mins = activeMinutes % 60
        val formattedDuration = when {
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours > 0 -> "${hours}h"
            else -> "${mins}m"
        }

        val allFilteredLogs = logs.filter { log -> isDateMatchingFilter(log.date) && isLogMatchingQuery(log) }

        TutorUiState(
            logs = logs,
            wraps = wraps,
            feedItems = feedItems,
            filteredLogs = allFilteredLogs,
            studentSuggestions = studentSuggestions,
            searchQuery = query,
            filterMode = filter,
            selectedTab = tab,
            isAddEditOpen = dialogState.isAddEditOpen,
            editingLog = dialogState.editingLog,
            isShareOpen = dialogState.isShareOpen,
            shareScope = dialogState.shareScope,
            isWrapDialogOpen = dialogState.isWrapDialogOpen,
            expandedWrapIds = expandedWrapIds,
            totalMinutes = activeMinutes,
            formattedTotalTime = formattedDuration,
            uniqueStudentCount = activeStudentCount,
            totalSessionCount = activeSessionCount,
            unwrappedCount = unwrappedCount,
            wrappedCount = wrappedCount,
            allCount = allCount,
            hoursLabel = hoursLabel,
            sessionsLabel = sessionsLabel,
            studentsLabel = studentsLabel
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TutorUiState()
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            repository.refresh()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterMode(mode: DateFilterMode) {
        _filterMode.value = mode
    }

    fun selectTab(tab: LedgerTab) {
        _selectedTab.value = tab
    }

    fun setShareScope(scope: ShareScope) {
        _shareScope.value = scope
    }

    fun openAddDialog() {
        _editingLog.value = null
        _isAddEditOpen.value = true
    }

    fun openEditDialog(log: TutorLog) {
        _editingLog.value = log
        _isAddEditOpen.value = true
    }

    fun closeAddEditDialog() {
        _editingLog.value = null
        _isAddEditOpen.value = false
    }

    fun openShareDialog() {
        _isShareOpen.value = true
    }

    fun closeShareDialog() {
        _isShareOpen.value = false
    }

    fun openWrapDialog() {
        _isWrapDialogOpen.value = true
    }

    fun closeWrapDialog() {
        _isWrapDialogOpen.value = false
    }

    fun toggleWrapExpanded(wrapId: Long) {
        _expandedWrapIds.value = if (_expandedWrapIds.value.contains(wrapId)) {
            _expandedWrapIds.value - wrapId
        } else {
            _expandedWrapIds.value + wrapId
        }
    }

    fun wrapSessions(
        studentName: String,
        title: String,
        notes: String,
        sessionIds: List<Long>
    ) {
        viewModelScope.launch {
            repository.wrapSessions(studentName, title, notes, sessionIds)
            closeWrapDialog()
        }
    }

    fun unwrapSessions(wrapId: Long) {
        viewModelScope.launch {
            repository.unwrapSessions(wrapId)
        }
    }

    fun deleteWrap(wrapId: Long, deleteInnerSessions: Boolean = false) {
        viewModelScope.launch {
            repository.deleteWrap(wrapId, deleteInnerSessions)
        }
    }

    fun saveLog(
        id: Long = 0L,
        studentName: String,
        date: String,
        startTime: String,
        endTime: String,
        notes: String
    ) {
        viewModelScope.launch {
            val existingWrapId = _editingLog.value?.wrapId
            val log = TutorLog(
                id = id,
                studentName = studentName.trim(),
                date = date,
                startTime = startTime,
                endTime = endTime,
                notes = notes.trim(),
                wrapId = existingWrapId
            )
            if (id == 0L) {
                repository.addLog(log)
            } else {
                repository.updateLog(log)
            }
            closeAddEditDialog()
        }
    }

    fun deleteLog(id: Long) {
        viewModelScope.launch {
            repository.deleteLog(id)
        }
    }

    /**
     * Prepares formatted text based on the chosen scope and current tab view.
     */
    fun getShareText(scope: ShareScope): String {
        val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val allLogs = uiState.value.logs
        val allWraps = uiState.value.wraps

        return when (scope) {
            ShareScope.UP_TO_TODAY -> {
                val upToTodayLogs = allLogs.filter { it.date <= todayStr }
                val upToTodayWraps = allWraps.filter { wrap ->
                    wrap.sessions.any { it.date <= todayStr }
                }
                repository.formatLedgerForSharing(upToTodayLogs, upToTodayWraps, "ALL LOGS SAVED UP TO TODAY ($todayStr)")
            }
            ShareScope.ALL_TIME -> {
                repository.formatLedgerForSharing(allLogs, allWraps, "COMPLETE TUTOR HISTORY")
            }
            ShareScope.FILTERED -> {
                val currentTab = uiState.value.selectedTab
                when (currentTab) {
                    LedgerTab.LOGGED -> {
                        val unwrapped = uiState.value.feedItems.filterIsInstance<LedgerFeedItem.StandaloneSession>().map { it.log }
                        repository.formatLedgerForSharing(unwrapped, emptyList(), "UNWRAPPED / LOGGED SESSIONS (PENDING)")
                    }
                    LedgerTab.WRAPPED -> {
                        val wraps = uiState.value.feedItems.filterIsInstance<LedgerFeedItem.WrappedSessionBundle>().map { it.wrap }
                        val wrapSessions = wraps.flatMap { it.sessions }
                        repository.formatLedgerForSharing(wrapSessions, wraps, "WRAPPED SESSIONS (PAID / SETTLED)")
                    }
                    LedgerTab.ALL -> {
                        val filtered = uiState.value.filteredLogs
                        val filterLabel = uiState.value.filterMode.label.uppercase()
                        val filteredWraps = allWraps.filter { wrap ->
                            wrap.sessions.any { s -> filtered.any { it.id == s.id } }
                        }
                        repository.formatLedgerForSharing(filtered, filteredWraps, "FILTERED: $filterLabel")
                    }
                }
            }
        }
    }
}
