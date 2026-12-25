package com.spmisha134.skillops.sessions.model

import java.nio.file.Path

data class SessionResumeTarget(
    val sessionId: String,
    val workingDirectory: Path?,
    val modelName: String? = null,
    /** Session this one was forked from, as recorded by the agent. Resumed by its own [sessionId]. */
    val forkedFromSessionId: String? = null,
    /**
     * Session whose messages this transcript starts with, when the agent does not say why
     * (a Claude fork or continuation). Resumed by its own [sessionId].
     */
    val continuedFromSessionId: String? = null,
)
