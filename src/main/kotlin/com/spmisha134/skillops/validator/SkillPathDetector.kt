package com.spmisha134.skillops.validator

import com.spmisha134.skillops.model.skill.SkillPlatform
import com.spmisha134.skillops.model.validation.SkillValidationPaths
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.name

/** Finds a provider's skill folders in a project, for the user to choose from. */
class SkillPathDetector {
    fun skillsRoot(projectRoot: Path, platform: SkillPlatform): Path =
        projectRoot.resolve(platform.projectDirectory).resolve(SkillValidationPaths.SKILLS_DIRECTORY).normalize()

    /** Every skill folder under the provider's skills directory, sorted by name. */
    fun skillDirectories(projectRoot: Path, platform: SkillPlatform): List<Path> {
        val root = skillsRoot(projectRoot, platform)
        if (!Files.isDirectory(root)) return emptyList()
        return Files.list(root).use { stream ->
            stream.filter(Files::isDirectory).sorted(compareBy(Path::name)).toList()
        }
    }

    /** The skill folder that [selected] is, or is inside of; null when it is not in one. */
    fun enclosingSkill(projectRoot: Path, platform: SkillPlatform, selected: Path?): Path? {
        val root = skillsRoot(projectRoot, platform)
        var current = selected?.normalize() ?: return null
        while (current.parent != null && current.parent != root) current = current.parent
        return current.takeIf { it.parent == root && Files.isDirectory(it) }
    }
}
