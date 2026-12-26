package com.spmisha134.skillops.actions

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.spmisha134.skillops.model.skill.SkillPlatform
import com.spmisha134.skillops.model.validation.SkillValidationContext
import com.spmisha134.skillops.model.validation.SkillValidationIssue
import com.spmisha134.skillops.model.validation.SkillValidationResult
import com.spmisha134.skillops.presentation.NotificationPresenter
import com.spmisha134.skillops.presentation.ValidationResultPresenter
import com.spmisha134.skillops.ui.validation.ValidateSkillsDialog
import com.spmisha134.skillops.validator.SkillPathDetector
import com.spmisha134.skillops.validator.SkillValidator
import java.nio.file.Path
import kotlin.io.path.name

/** Validates the skills the user picks from one provider's skills folder. */
open class ValidateSkillAction(
    private val platform: SkillPlatform = SkillPlatform.CODEX,
) : AnAction() {

    private val validator = SkillValidator()
    private val pathDetector = SkillPathDetector()

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabledAndVisible = event.project?.basePath != null
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val projectRoot = project.basePath?.let(Path::of)
            ?: return project.showValidationError("No project base path is available.")

        val skills = pathDetector.skillDirectories(projectRoot, platform)
        if (skills.isEmpty()) {
            return NotificationPresenter.showInfo(
                project,
                "No ${platform.displayName} skills found under ${platform.projectDirectory}/skills/. " +
                    "Create one with SkillOps → ${platform.displayName} → Skills → Create.",
            )
        }
        val preselected = pathDetector.enclosingSkill(projectRoot, platform, event.selectedPath())
        val dialog = ValidateSkillsDialog(project, platform, skills, preselected)
        if (!dialog.showAndGet()) return
        validate(project, projectRoot, dialog.selectedSkills())
    }

    private fun validate(project: Project, projectRoot: Path, skillDirectories: List<Path>) {
        ProgressManager.getInstance().run(
            object : Task.Modal(project, "Validating ${platform.displayName} Skills", true) {
                private lateinit var result: SkillValidationResult

                override fun run(indicator: ProgressIndicator) {
                    indicator.isIndeterminate = true
                    indicator.text = "Validating ${skillDirectories.size} skill${if (skillDirectories.size == 1) "" else "s"}…"
                    result = SkillValidationResult(
                        skillDirectories.flatMap { skillDirectory ->
                            indicator.checkCanceled()
                            validator.validate(SkillValidationContext(projectRoot, skillDirectory, platform))
                                .issues
                                .map { issue -> issue.withSkillPrefix(skillDirectory.name) }
                        },
                    )
                }

                override fun onSuccess() {
                    ValidationResultPresenter.showValidationResult(project, platform, result)
                }

                override fun onThrowable(error: Throwable) {
                    project.showValidationError(error.message ?: error.javaClass.simpleName)
                }
            },
        )
    }

    private fun AnActionEvent.selectedPath(): Path? =
        getData(CommonDataKeys.VIRTUAL_FILE)?.path?.let(Path::of)

    private fun Project.showValidationError(message: String) {
        NotificationPresenter.showError(this, "Could not validate skill: $message")
    }

    private fun SkillValidationIssue.withSkillPrefix(skillName: String): SkillValidationIssue =
        copy(message = "[$skillName] $message")
}

class ValidateClaudeSkillsAction : ValidateSkillAction(SkillPlatform.CLAUDE)

class ValidateGeminiSkillsAction : ValidateSkillAction(SkillPlatform.GEMINI)
