package com.example.demo1

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project

class SoloModeToggleAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        SoloModeService.getInstance().toggleSoloMode(project)
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        e.presentation.isEnabledAndVisible = project != null
        if (project != null) {
            val isInSoloMode = SoloModeService.getInstance().isInSoloMode(project)
            e.presentation.text = if (isInSoloMode) "Exit Solo Mode" else "Enter Solo Mode"
        }
    }
}