package com.spmisha134.skillops.validator

import com.spmisha134.skillops.model.skill.SkillPlatform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.writeText

class SkillPathDetectorTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val detector = SkillPathDetector()

    @Test
    fun `lists each provider's skill folders sorted by name`() {
        val projectRoot = temporaryFolder.newFolder("project").toPath()
        createSkills(projectRoot, ".agents", "beta-skill", "alpha-skill")
        createSkills(projectRoot, ".claude", "reviewer")
        projectRoot.resolve(".agents/skills/notes.txt").writeText("not a skill directory")

        assertEquals(
            listOf(projectRoot.resolve(".agents/skills/alpha-skill"), projectRoot.resolve(".agents/skills/beta-skill")),
            detector.skillDirectories(projectRoot, SkillPlatform.CODEX),
        )
        assertEquals(listOf(projectRoot.resolve(".claude/skills/reviewer")), detector.skillDirectories(projectRoot, SkillPlatform.CLAUDE))
        assertTrue(detector.skillDirectories(projectRoot, SkillPlatform.GEMINI).isEmpty())
    }

    @Test
    fun `finds the skill a selected folder or file belongs to`() {
        val projectRoot = temporaryFolder.newFolder("project").toPath()
        createSkills(projectRoot, ".claude", "reviewer")
        val skill = projectRoot.resolve(".claude/skills/reviewer")
        val reference = Files.createDirectories(skill.resolve("references")).resolve("guide.md")

        assertEquals(skill, detector.enclosingSkill(projectRoot, SkillPlatform.CLAUDE, skill))
        assertEquals(skill, detector.enclosingSkill(projectRoot, SkillPlatform.CLAUDE, reference))
    }

    @Test
    fun `selection outside a provider's skills has no enclosing skill`() {
        val projectRoot = temporaryFolder.newFolder("project").toPath()
        createSkills(projectRoot, ".agents", "alpha-skill")
        val unrelated = Files.createDirectories(projectRoot.resolve("src/main"))

        assertNull(detector.enclosingSkill(projectRoot, SkillPlatform.CODEX, unrelated))
        assertNull(detector.enclosingSkill(projectRoot, SkillPlatform.CODEX, projectRoot.resolve(".agents/skills")))
        assertNull(detector.enclosingSkill(projectRoot, SkillPlatform.CLAUDE, projectRoot.resolve(".agents/skills/alpha-skill")))
        assertNull(detector.enclosingSkill(projectRoot, SkillPlatform.CODEX, null))
    }

    private fun createSkills(projectRoot: Path, providerDirectory: String, vararg names: String) {
        val root = Files.createDirectories(projectRoot.resolve(providerDirectory).resolve("skills"))
        names.forEach { Files.createDirectories(root.resolve(it)) }
    }
}
