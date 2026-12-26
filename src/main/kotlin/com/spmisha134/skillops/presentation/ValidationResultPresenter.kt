package com.spmisha134.skillops.presentation

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.spmisha134.skillops.model.skill.SkillPlatform
import com.spmisha134.skillops.model.validation.SkillValidationResult
import com.spmisha134.skillops.model.validation.SkillValidationSeverity

object ValidationResultPresenter {
    fun showValidationResult(project: Project, platform: SkillPlatform, result: SkillValidationResult) {
        when {
            result.hasErrors -> Messages.showErrorDialog(project, "${platform.displayName} skill validation found errors:\n${formatIssues(result, SkillValidationSeverity.ERROR)}", SKILLOPS_DIALOG_TITLE)
            result.hasWarnings -> Messages.showWarningDialog(project, "${platform.displayName} skill validation found warnings:\n${formatIssues(result, SkillValidationSeverity.WARNING)}", SKILLOPS_DIALOG_TITLE)
            else -> Messages.showInfoMessage(project, "${platform.displayName} skill validation passed.", SKILLOPS_DIALOG_TITLE)
        }
    }

    fun showCreationValidationResult(project: Project, platform: SkillPlatform, result: SkillValidationResult) {
        when {
            result.hasErrors -> Messages.showErrorDialog(project, "${platform.displayName} skill created but validation found errors:\n${formatIssues(result, SkillValidationSeverity.ERROR)}", SKILLOPS_DIALOG_TITLE)
            result.hasWarnings -> Messages.showWarningDialog(project, "${platform.displayName} skill created with warnings:\n${formatIssues(result, SkillValidationSeverity.WARNING)}", SKILLOPS_DIALOG_TITLE)
            else -> Messages.showInfoMessage(project, "${platform.displayName} skill created successfully.", SKILLOPS_DIALOG_TITLE)
        }
    }

    private fun formatIssues(result: SkillValidationResult, severity: SkillValidationSeverity): String {
        return result.issues
            .filter { it.severity == severity }
            .joinToString(separator = "\n") { "- ${it.message}" }
    }
}
