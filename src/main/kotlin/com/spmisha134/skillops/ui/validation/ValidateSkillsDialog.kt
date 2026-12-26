package com.spmisha134.skillops.ui.validation

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBScrollPane
import com.spmisha134.skillops.model.skill.SkillPlatform
import java.awt.BorderLayout
import java.awt.Component
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.event.KeyAdapter
import java.awt.event.KeyEvent
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.nio.file.Path
import javax.swing.DefaultListModel
import javax.swing.JButton
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JList
import javax.swing.JPanel
import javax.swing.ListCellRenderer
import kotlin.io.path.name

/** Lets the user pick which of a provider's skills to validate. Nothing runs until they confirm. */
class ValidateSkillsDialog(
    project: Project,
    private val platform: SkillPlatform,
    skillDirectories: List<Path>,
    preselected: Path?,
) : DialogWrapper(project) {
    private val listModel = DefaultListModel<SkillRow>().apply {
        skillDirectories.forEach { addElement(SkillRow(it, selected = it == preselected)) }
    }
    private val skillList = JBList(listModel)

    init {
        title = "Validate ${platform.displayName} Skills"
        setOKButtonText("Validate")
        skillList.cellRenderer = SkillRowRenderer()
        skillList.addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(event: MouseEvent) {
                val index = skillList.locationToIndex(event.point)
                if (index >= 0 && skillList.getCellBounds(index, index).contains(event.point)) toggle(index)
            }
        })
        skillList.addKeyListener(object : KeyAdapter() {
            override fun keyPressed(event: KeyEvent) {
                if (event.keyCode == KeyEvent.VK_SPACE) skillList.selectedIndices.forEach(::toggle)
            }
        })
        init()
    }

    override fun createCenterPanel(): JComponent = JPanel(BorderLayout(0, 8)).apply {
        preferredSize = Dimension(520, 360)
        add(JLabel("Choose the skills under ${platform.projectDirectory}/skills/ to validate:"), BorderLayout.NORTH)
        add(JBScrollPane(skillList), BorderLayout.CENTER)
        add(JPanel(FlowLayout(FlowLayout.LEFT, 0, 0)).apply {
            add(JButton("Select all").apply { addActionListener { setAll(true) } })
            add(JButton("Clear").apply { addActionListener { setAll(false) } })
        }, BorderLayout.SOUTH)
    }

    override fun getPreferredFocusedComponent(): JComponent = skillList

    override fun doValidate(): ValidationInfo? =
        if (selectedSkills().isEmpty()) ValidationInfo("Select at least one skill, or choose Select all.", skillList) else null

    fun selectedSkills(): List<Path> =
        (0 until listModel.size()).map(listModel::get).filter(SkillRow::selected).map(SkillRow::directory)

    private fun toggle(index: Int) {
        listModel[index].selected = !listModel[index].selected
        skillList.repaint(skillList.getCellBounds(index, index))
    }

    private fun setAll(selected: Boolean) {
        (0 until listModel.size()).forEach { listModel[it].selected = selected }
        skillList.repaint()
    }

    private data class SkillRow(val directory: Path, var selected: Boolean)

    private class SkillRowRenderer : JCheckBox(), ListCellRenderer<SkillRow> {
        override fun getListCellRendererComponent(
            list: JList<out SkillRow>, value: SkillRow, index: Int, isSelected: Boolean, cellHasFocus: Boolean,
        ): Component {
            this.isSelected = value.selected
            text = value.directory.name
            background = if (isSelected) list.selectionBackground else list.background
            foreground = if (isSelected) list.selectionForeground else list.foreground
            isOpaque = true
            return this
        }
    }
}
