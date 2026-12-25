package com.spmisha134.skillops.actions

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.spmisha134.skillops.insights.settings.SkillOpsInsightsSettingsState
import com.spmisha134.skillops.presentation.NotificationPresenter
import com.spmisha134.skillops.sessions.service.CodexModelCatalogService
import com.spmisha134.skillops.sessions.ui.NewCodexSessionDialog
import java.nio.file.Path

class NewCodexSessionAction(
    private val modelCatalogService: CodexModelCatalogService = CodexModelCatalogService(),
) : AnAction() {
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabledAndVisible = event.project?.basePath != null
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val projectRoot = project.basePath?.let(Path::of)
            ?: return NotificationPresenter.showError(project, "No project base path is available.")
        val settings = SkillOpsInsightsSettingsState.getInstance().settings.copy()
        NewCodexSessionDialog(
            project,
            projectRoot,
            catalogLoader = { modelCatalogService.load(settings) },
        ).show()
    }
}
