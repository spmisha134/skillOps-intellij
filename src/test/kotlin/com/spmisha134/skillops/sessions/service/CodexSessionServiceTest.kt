package com.spmisha134.skillops.sessions.service

import com.spmisha134.skillops.insights.settings.SkillOpsInsightsSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files

class CodexSessionServiceTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `returns only resumable sessions for current project`() {
        val projectRoot = temporaryFolder.newFolder("project").toPath()
        Files.createDirectories(projectRoot.resolve(".agents/skills/session-helper"))
        val otherProject = temporaryFolder.newFolder("other").toPath()
        val codexHome = temporaryFolder.newFolder("codex").toPath()
        val sessions = Files.createDirectories(codexHome.resolve("sessions"))
        Files.writeString(sessions.resolve("rollout-current.jsonl"), """
            {"type":"session_meta","payload":{"id":"019cb301-f5cf-76c0-a1db-8ef3580d7800","cwd":"$projectRoot"}}
            {"type":"response_item","payload":{"type":"message","role":"user","content":[{"text":"# AGENTS.md instructions for the project"}]}}
            {"type":"event_msg","payload":{"type":"user_message","message":"Use .agents/skills/session-helper/SKILL.md for this task"}}
            {"type":"token_count","payload":{"usage":{"total_tokens":120}}}
        """.trimIndent())
        Files.writeString(sessions.resolve("rollout-other.jsonl"), """
            {"type":"session_meta","payload":{"id":"119cb301-f5cf-76c0-a1db-8ef3580d7800","cwd":"$otherProject"}}
        """.trimIndent())

        val result = CodexSessionService().findProjectSessions(
            projectRoot,
            SkillOpsInsightsSettings(codexHomePath = codexHome.toString()),
        )

        assertEquals(1, result.sessions.size)
        assertEquals("019cb301-f5cf-76c0-a1db-8ef3580d7800", result.sessions.single().resumeTarget.sessionId)
        assertEquals("Use .agents/skills/session-helper/SKILL.md for this task", result.sessions.single().initialPrompt)
        assertTrue(result.sessions.single().skillNames.contains("session-helper"))
        assertTrue(result.warnings.any { it.contains("Ignored 1 Codex session") })
    }

    @Test
    fun `returns sessions from every project when finding fork sources`() {
        val targetProject = temporaryFolder.newFolder("target").toPath()
        val sourceProject = temporaryFolder.newFolder("source").toPath()
        val codexHome = temporaryFolder.newFolder("fork-codex").toPath()
        val sessions = Files.createDirectories(codexHome.resolve("sessions"))
        Files.writeString(sessions.resolve("rollout-source.jsonl"), """
            {"type":"session_meta","payload":{"id":"219cb301-f5cf-76c0-a1db-8ef3580d7800","cwd":"$sourceProject"}}
            {"type":"event_msg","payload":{"type":"user_message","message":"Continue this work in a new project"}}
        """.trimIndent())
        Files.writeString(sessions.resolve("rollout-target.jsonl"), """
            {"type":"session_meta","payload":{"id":"319cb301-f5cf-76c0-a1db-8ef3580d7800","cwd":"$targetProject"}}
        """.trimIndent())

        val result = CodexSessionService().findForkableSessions(
            targetProject,
            SkillOpsInsightsSettings(codexHomePath = codexHome.toString()),
        )

        assertEquals(2, result.sessions.size)
        assertTrue(result.sessions.any { it.resumeTarget.workingDirectory == sourceProject })
        assertTrue(result.warnings.none { it.contains("belonging to other projects") })
    }

    @Test
    fun `forked rollout is listed in its own project, labelled, and resumes by its own id`() {
        val forkProject = temporaryFolder.newFolder("fork-project").toPath()
        val parentProject = temporaryFolder.newFolder("parent-project").toPath()
        val codexHome = temporaryFolder.newFolder("forked-codex").toPath()
        val sessions = Files.createDirectories(codexHome.resolve("sessions"))
        // Shape of a real forked rollout: its own session_meta, then the parent's, then copied history.
        Files.writeString(sessions.resolve("rollout-fork-01a20c89-7452-71e0-bca9-de49c5dc479e.jsonl"), """
            {"type":"session_meta","payload":{"id":"01a20c89-7452-71e0-bca9-de49c5dc479e","forked_from_id":"019faa82-a684-7282-a594-d9213a2c542b","cwd":"$forkProject","source":"vscode"}}
            {"type":"session_meta","payload":{"id":"019faa82-a684-7282-a594-d9213a2c542b","cwd":"$parentProject","source":"cli"}}
            {"type":"turn_context","payload":{"cwd":"$parentProject"}}
            {"type":"event_msg","payload":{"type":"user_message","message":"Add token usage per session"}}
        """.trimIndent())

        val inFork = CodexSessionService().findProjectSessions(forkProject, SkillOpsInsightsSettings(codexHomePath = codexHome.toString()))
        val inParent = CodexSessionService().findProjectSessions(parentProject, SkillOpsInsightsSettings(codexHomePath = codexHome.toString()))

        val fork = inFork.sessions.single().resumeTarget
        assertEquals("01a20c89-7452-71e0-bca9-de49c5dc479e", fork.sessionId)
        assertEquals(forkProject, fork.workingDirectory)
        assertEquals("019faa82-a684-7282-a594-d9213a2c542b", fork.forkedFromSessionId)
        assertTrue(inParent.sessions.isEmpty())
    }

    @Test
    fun `hides subagent rollouts and Codex-injected prompts`() {
        val projectRoot = temporaryFolder.newFolder("subagent-project").toPath()
        val codexHome = temporaryFolder.newFolder("subagent-codex").toPath()
        val sessions = Files.createDirectories(codexHome.resolve("sessions"))
        Files.writeString(sessions.resolve("rollout-subagent.jsonl"), """
            {"type":"session_meta","payload":{"id":"419cb301-f5cf-76c0-a1db-8ef3580d7800","cwd":"$projectRoot","source":{"subagent":{"thread_spawn":{"parent_thread_id":"519cb301-f5cf-76c0-a1db-8ef3580d7800"}}}}}
            {"type":"event_msg","payload":{"type":"user_message","message":"Explore the parser"}}
        """.trimIndent())
        Files.writeString(sessions.resolve("rollout-main.jsonl"), """
            {"type":"session_meta","payload":{"id":"519cb301-f5cf-76c0-a1db-8ef3580d7800","cwd":"$projectRoot","source":"cli"}}
            {"type":"event_msg","payload":{"type":"user_message","message":"[Image #1] is it spam?"}}
            {"type":"response_item","payload":{"type":"message","role":"user","content":[{"type":"input_text","text":"<skill> <name>implement-spec</name> <path>/repo/.agents/skills/implement-spec/SKILL.md</path> </skill>"}]}}
            {"type":"response_item","payload":{"type":"message","role":"user","content":[{"type":"input_text","text":"<turn_aborted> The user interrupted the previous turn on purpose. </turn_aborted>"}]}}
            {"type":"response_item","payload":{"type":"message","role":"user","content":[{"type":"input_text","text":"<codex_internal_context source=\\"daemon_recovery\\"> The server restarted. </codex_internal_context>"}]}}
        """.trimIndent())

        val result = CodexSessionService().findProjectSessions(projectRoot, SkillOpsInsightsSettings(codexHomePath = codexHome.toString()))

        val session = result.sessions.single()
        assertEquals("519cb301-f5cf-76c0-a1db-8ef3580d7800", session.resumeTarget.sessionId)
        assertEquals(listOf("is it spam?"), session.userPrompts)
        assertEquals("is it spam?", session.title)
        assertTrue(result.warnings.any { it.contains("Hid 1 Codex subagent session") })
    }
}
