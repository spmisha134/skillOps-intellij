package com.spmisha134.skillops.validator.rules.structure

import com.spmisha134.skillops.model.validation.SkillValidationContext
import com.spmisha134.skillops.model.validation.SkillValidationPaths
import com.spmisha134.skillops.validator.SkillRule
import com.spmisha134.skillops.validator.rules.common.error

class SkillLocationRule : SkillRule {
    override fun validate(context: SkillValidationContext) =
        if (context.skillDirectoryPath.normalize().parent == skillsRoot(context)) {
            emptyList()
        } else {
            val folder = "${context.platform.projectDirectory}/${SkillValidationPaths.SKILLS_DIRECTORY}/"
            listOf(error("Skill folder must be under $folder.", context.skillDirectoryPath))
        }

    private fun skillsRoot(context: SkillValidationContext) = context.projectBasePath
        .resolve(context.platform.projectDirectory)
        .resolve(SkillValidationPaths.SKILLS_DIRECTORY)
        .normalize()
}
