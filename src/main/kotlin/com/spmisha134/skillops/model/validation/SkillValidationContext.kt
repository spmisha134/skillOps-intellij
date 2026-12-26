package com.spmisha134.skillops.model.validation

import com.spmisha134.skillops.model.skill.SkillPlatform
import java.nio.file.Path

data class SkillValidationContext(
    val projectBasePath: Path,
    val skillDirectoryPath: Path,
    val platform: SkillPlatform = SkillPlatform.CODEX,
)
