package com.mightypen.tutorlog.model

/**
 * Represents an entry in the ledger feed on the home screen.
 * Can be either a standalone individual session or a wrapped bundle of sessions.
 */
sealed interface LedgerFeedItem {
    val key: String
    val sortDate: String
    val sortTime: String

    data class StandaloneSession(val log: TutorLog) : LedgerFeedItem {
        override val key: String get() = "session_${log.id}"
        override val sortDate: String get() = log.date
        override val sortTime: String get() = log.startTime
    }

    data class WrappedSessionBundle(val wrap: SessionWrap) : LedgerFeedItem {
        override val key: String get() = "wrap_${wrap.id}"
        override val sortDate: String get() = wrap.latestDate
        override val sortTime: String get() = wrap.sessions.maxByOrNull { it.date + it.startTime }?.startTime ?: ""
    }
}
