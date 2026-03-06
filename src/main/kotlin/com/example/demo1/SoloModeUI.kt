package com.example.demo1

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory
import javax.swing.JPanel
import javax.swing.JLabel
import java.awt.BorderLayout
import java.awt.Font

class SoloModeUI : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val contentFactory = ContentFactory.getInstance()
        val content = contentFactory.createContent(createSoloModePanel(), "Solo Mode", false)
        toolWindow.contentManager.addContent(content)
    }

    private fun createSoloModePanel(): JPanel {
        val panel = JPanel(BorderLayout())
        val label = JLabel("Solo Mode - Focused Work Environment")
        label.font = Font("SansSerif", Font.BOLD, 16)
        label.horizontalAlignment = JLabel.CENTER
        panel.add(label, BorderLayout.CENTER)
        return panel
    }
}