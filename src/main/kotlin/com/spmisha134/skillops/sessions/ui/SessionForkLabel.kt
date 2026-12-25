package com.spmisha134.skillops.sessions.ui

import com.spmisha134.skillops.sessions.model.SessionResumeTarget

object SessionForkLabel {
    /** "Fork of 019faa82 · " or "Continued from 55555555 · " for a derived session, empty otherwise. */
    fun prefix(target: SessionResumeTarget): String = when {
        target.forkedFromSessionId != null -> "Fork of ${target.forkedFromSessionId.take(8)} · "
        target.continuedFromSessionId != null -> "Continued from ${target.continuedFromSessionId.take(8)} · "
        else -> ""
    }

    /** Details line for a derived session, or null. */
    fun detail(target: SessionResumeTarget): String? = when {
        target.forkedFromSessionId != null -> "Forked from: ${target.forkedFromSessionId}"
        target.continuedFromSessionId != null -> "Continued from: ${target.continuedFromSessionId}"
        else -> null
    }
}
