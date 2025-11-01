package com.github.folicore.ijfilesearcherplugin.toolWindow

import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPanel
import com.intellij.ui.content.ContentFactory
import com.github.folicore.ijfilesearcherplugin.MyBundle
import com.github.folicore.ijfilesearcherplugin.services.MyProjectService
import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.ui.components.JBTextField
import java.awt.Component
import java.awt.Dimension
import javax.swing.BoxLayout
import javax.swing.JButton
import javax.swing.JScrollPane


class MyToolWindowFactory : ToolWindowFactory {

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val myToolWindow = MyToolWindow(toolWindow)
        val content = ContentFactory.getInstance().createContent(myToolWindow.getContent(), null, false)
        toolWindow.contentManager.addContent(content)
    }

    override fun shouldBeAvailable(project: Project) = true

    class MyToolWindow(toolWindow: ToolWindow) {

        private val service = toolWindow.project.service<MyProjectService>()

        fun getContent() = JBPanel<JBPanel<*>>().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)

            val label = JBLabel(MyBundle.message("currentSearchLocation", "not selected")).apply {
                alignmentX = Component.LEFT_ALIGNMENT
            }
            val resultsPanel = JBPanel<JBPanel<*>>().apply {
                layout = BoxLayout(this, BoxLayout.Y_AXIS)
            }
            val searchedTextField = JBTextField().apply {
                maximumSize = Dimension(1000, 25)
            }



            add(label)
            add(JButton(MyBundle.message("selectSearchLocation")).apply {
                alignmentX = Component.LEFT_ALIGNMENT
                addActionListener {
                    val descriptor = FileChooserDescriptorFactory.createSingleFileDescriptor()
                    val chosen = FileChooser.chooseFile(descriptor, null, null)
                    if (chosen != null) {
                        val path = chosen.toNioPath()
                        label.text = MyBundle.message("currentSearchLocation", path)
                        service.currentDir = path
                    }
                }
            })

            add(searchedTextField)

            add(JButton(MyBundle.message("startSearch")).apply {
                alignmentX = Component.LEFT_ALIGNMENT
                addActionListener {
                    val textToSearch = searchedTextField.text
                    if (text == "") return@addActionListener

                    resultsPanel.removeAll()
                    service.searchForOccurrencesAndDisplay(resultsPanel, textToSearch)
                }
            })

            add(JButton(MyBundle.message("stopSearch")).apply {
                alignmentX = Component.LEFT_ALIGNMENT
                addActionListener {
                    service.stopSearch()
                }
            })

            add(JScrollPane(resultsPanel))
        }
    }
}
