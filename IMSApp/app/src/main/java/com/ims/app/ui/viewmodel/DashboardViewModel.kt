package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.UserRole
import com.ims.app.data.repository.FakeImsRepository

class DashboardViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    data class ModuleShortcut(
        val title: String,
        val subtitle: String
    )

    var searchQuery by mutableStateOf("")
        private set

    val studentCount = repository.getStudents().size

    val latestNews = repository.getLatestNews()

    private val moduleShortcuts = listOf(
        ModuleShortcut("Attendance", "Mark and review daily attendance"),
        ModuleShortcut("Examinations", "Create exams and publish results"),
        ModuleShortcut("Settings", "Configure language, grading, and notifications"),
        ModuleShortcut("Results", "View published marks and grade summary"),
        ModuleShortcut("Notice Board", "Publish and read institute notices"),
        ModuleShortcut("Leave Requests", "Apply and review student leave requests")
    )

    fun filteredModulesForRole(role: UserRole): List<ModuleShortcut> {
        val allowedTitles = when (role) {
            UserRole.ADMIN -> setOf("Attendance", "Examinations", "Settings", "Results", "Notice Board", "Leave Requests")
            UserRole.TEACHER -> setOf("Attendance", "Examinations", "Results", "Notice Board", "Leave Requests")
            UserRole.STUDENT -> setOf("Results", "Notice Board", "Leave Requests")
            UserRole.PARENT -> setOf("Results", "Notice Board")
        }

        val roleModules = moduleShortcuts.filter { it.title in allowedTitles }
        val query = searchQuery.trim()
        if (query.isBlank()) return roleModules
        return roleModules.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.subtitle.contains(query, ignoreCase = true)
        }
    }

    fun updateSearch(query: String) {
        searchQuery = query
    }
}
