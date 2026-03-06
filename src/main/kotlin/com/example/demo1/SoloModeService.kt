package com.example.demo1

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.WindowManager
import javax.swing.JComponent
import java.util.concurrent.ConcurrentHashMap

@Service
class SoloModeService {
    private val isSoloMode = ConcurrentHashMap<Project, Boolean>()
    private val originalStates = ConcurrentHashMap<Project, Map<String, Boolean>>()
    private val originalComponents = ConcurrentHashMap<Project, MutableList<JComponent>>()
    private val soloPanels = ConcurrentHashMap<Project, JComponent>()

    companion object {
        @JvmStatic
        fun getInstance(): SoloModeService = ApplicationManager.getApplication().getService(SoloModeService::class.java)
    }

    fun isInSoloMode(project: Project): Boolean = isSoloMode.getOrDefault(project, false)

    fun toggleSoloMode(project: Project) {
        val currentState = isInSoloMode(project)
        if (currentState) {
            exitSoloMode(project)
        } else {
            enterSoloMode(project)
        }
    }

    private fun enterSoloMode(project: Project) {
        // 保存当前状态
        val state = mutableMapOf<String, Boolean>()
        originalStates[project] = state

        // 隐藏所有工具窗口
        val toolWindowManager = ToolWindowManager.getInstance(project)
        val toolWindows = toolWindowManager.toolWindowIds
        toolWindows.forEach {
            val toolWindow = toolWindowManager.getToolWindow(it)
            if (toolWindow != null) {
                state[it] = toolWindow.isVisible
                toolWindow.hide(null)
            }
        }

        // 显示 solo 模式界面
        showSoloModeUI(project)

        isSoloMode[project] = true
    }

    private fun exitSoloMode(project: Project) {
        val state = originalStates[project]
        if (state != null) {
            // 恢复原始界面
            val frame = WindowManager.getInstance().getFrame(project)
            frame?.let {
                val contentPane = it.contentPane
                
                // 隐藏 solo 面板
                val soloPanel = soloPanels[project]
                soloPanel?.isVisible = false
                
                // 恢复原始组件的可见性
                val components = originalComponents[project]
                components?.forEach { component ->
                    component.isVisible = true
                }
                
                contentPane.revalidate()
                contentPane.repaint()
            }
            
            // 恢复工具窗口
            val toolWindowManager = ToolWindowManager.getInstance(project)
            state.forEach {(id, visible) ->
                val toolWindow = toolWindowManager.getToolWindow(id)
                if (toolWindow != null && visible) {
                    toolWindow.show(null)
                }
            }

            originalStates.remove(project)
            // 保留 originalComponents 和 soloPanels，以便下次进入 solo 模式时使用
        }

        isSoloMode[project] = false
    }

    private fun showSoloModeUI(project: Project) {
        // 创建一个简单的 solo 模式界面
        val frame = WindowManager.getInstance().getFrame(project)
        frame?.let {
            val contentPane = it.contentPane
            
            // 保存原始组件（仅在首次进入时）
            if (!originalComponents.containsKey(project)) {
                val components = mutableListOf<JComponent>()
                for (i in 0 until contentPane.componentCount) {
                    components.add(contentPane.getComponent(i) as JComponent)
                }
                originalComponents[project] = components
            }
            
            // 隐藏所有原始组件
            originalComponents[project]?.forEach { component ->
                component.isVisible = false
            }
            
            // 检查是否已有 solo 面板
            var soloPanel = soloPanels[project]
            if (soloPanel == null) {
                // 创建新的 solo 面板
                soloPanel = createSoloModePanel()
                contentPane.add(soloPanel)
                soloPanels[project] = soloPanel
            } else {
                // 显示已有的 solo 面板
                soloPanel.isVisible = true
            }
            
            contentPane.revalidate()
            contentPane.repaint()
        }
    }

    private fun createSoloModePanel(): JComponent {
        val panel = javax.swing.JPanel()
        panel.layout = java.awt.BorderLayout()
        
        val label = javax.swing.JLabel("Solo Mode - Focused Work Environment")
        label.font = java.awt.Font("SansSerif", java.awt.Font.BOLD, 24)
        label.horizontalAlignment = javax.swing.JLabel.CENTER
        label.verticalAlignment = javax.swing.JLabel.CENTER
        
        panel.add(label, java.awt.BorderLayout.CENTER)
        
        // 添加提示信息
        val hintLabel = javax.swing.JLabel("Press Ctrl+Alt+S to exit solo mode")
        hintLabel.font = java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14)
        hintLabel.horizontalAlignment = javax.swing.JLabel.CENTER
        panel.add(hintLabel, java.awt.BorderLayout.SOUTH)
        
        return panel
    }
}