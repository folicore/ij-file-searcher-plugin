package com.github.folicore.ijfilesearcherplugin.services

import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.project.Project
import com.github.folicore.ijfilesearcherplugin.MyBundle
import com.github.folicore.ijfilesearcherplugin.searchForTextOccurrences
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPanel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.file.Path
import kotlin.coroutines.EmptyCoroutineContext

@Service(Service.Level.PROJECT)
class MyProjectService(project: Project) {
    var currentDir: Path? = null
    private var searchJob: Job? = null
    var scope = CoroutineScope(EmptyCoroutineContext)

    fun searchForOccurrencesAndDisplay(displayPanel: JBPanel<JBPanel<*>>, text: String) {
        val dir = currentDir
        if (dir == null) {
            displayPanel.add(JBLabel(MyBundle.message("selectSearchLocationFirst")))
            displayPanel.updateUI()
            return
        }

        displayPanel.add(JBLabel(MyBundle.message("searchingFor", text)))
        displayPanel.updateUI()
        searchJob = scope.launch {
            searchForTextOccurrences(text, dir).collect { occurrence ->
                //delay(25) // uncomment for empirical sequential display/cancellation
                displayPanel.add(JBLabel(occurrence.toString()))
                displayPanel.updateUI()
            }
            displayPanel.add(JBLabel(MyBundle.message("allOccurrencesFound")))
            displayPanel.updateUI()
        }
    }

    fun stopSearch() {
        searchJob?.cancel()
    }

    fun getRandomNumber() = (1..100).random()
}
