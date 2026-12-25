package com.spmisha134.skillops.sessions.model

import java.nio.file.Path

data class CodexSessionMetadata(
    val sessionId: String,
    val workingDirectory: Path?,
    val title: String?,
    val userPrompts: List<String>,
    val modelName: String? = null,
    val forkedFromSessionId: String? = null,
    /** Spawned by another session's agent; only meaningful inside its parent. */
    val isSubagent: Boolean = false,
) {
    val initialPrompt: String?
        get() = userPrompts.firstOrNull()
    fun toResumeTarget(): SessionResumeTarget = SessionResumeTarget(sessionId, workingDirectory, modelName, forkedFromSessionId)
}
