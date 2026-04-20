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

    private val allModules = listOf(
        // Admin modules
        ModuleShortcut("Institute Operations", "Manage courses, admissions, categories, graduation"),
        ModuleShortcut("User Management", "Manage teachers, students, and parent accounts"),
        ModuleShortcut("Human Resources", "Staff management and payroll"),
        ModuleShortcut("Finance", "Fee collection and financial reports"),
        ModuleShortcut("Settings", "Configure institute settings and policies"),
        ModuleShortcut("News Management", "Publish institute announcements"),
        ModuleShortcut("Time Table", "Create and manage class schedules"),
        ModuleShortcut("Attendance Reports", "View attendance reports and analytics"),
        ModuleShortcut("Examinations", "Manage exams and grade publishing"),
        ModuleShortcut("Student Management", "View and manage student records"),
        ModuleShortcut("Notice Board", "View and post announcements"),
        
        // Teacher modules
        ModuleShortcut("My Classes", "View assigned classes and subjects"),
        ModuleShortcut("Mark Attendance", "Mark student attendance"),
        ModuleShortcut("Create Exams", "Create tests and publish results"),
        ModuleShortcut("Grade Results", "Grade student performance"),
        ModuleShortcut("Review Leave", "Review student leave applications"),
        ModuleShortcut("Teacher Messaging", "Communicate with students and parents"),
        ModuleShortcut("My Schedule", "View teaching schedule"),
        
        // Student modules
        ModuleShortcut("My Attendance", "View attendance record"),
        ModuleShortcut("My Results", "View academic performance"),
        ModuleShortcut("My Exams", "View upcoming exams and marks"),
        ModuleShortcut("Apply Leave", "Apply for leave"),
        ModuleShortcut("Class Schedule", "View class schedule"),
        ModuleShortcut("Student Messaging", "Communicate with teachers"),
        ModuleShortcut("My Assignments", "View and submit assignments"),
        
        // Parent modules
        ModuleShortcut("Child Performance", "View academic results"),
        ModuleShortcut("Attendance Report", "Monitor child's attendance"),
        ModuleShortcut("Fee Payment", "View and pay fees"),
        ModuleShortcut("Approve Leave", "Approve child's leave"),
        ModuleShortcut("Parent Messaging", "Communicate with teachers"),
        ModuleShortcut("School Notices", "View institute announcements")
    )

    fun filteredModulesForRole(role: UserRole): List<ModuleShortcut> {
        val allowedTitles = when (role) {
            UserRole.ADMIN -> setOf(
                "Institute Operations", "User Management", "Human Resources", "Finance", 
                "Settings", "News Management", "Time Table", "Attendance Reports", "Examinations", "Student Management", "Notice Board"
            )
            UserRole.TEACHER -> setOf(
                "My Classes", "Mark Attendance", "Create Exams", "Grade Results", "Review Leave",
                "Teacher Messaging", "My Schedule", "Notice Board"
            )
            UserRole.STUDENT -> setOf(
                "My Attendance", "My Results", "My Exams", "Apply Leave",
                "Class Schedule", "Student Messaging", "My Assignments", "Notice Board"
            )
            UserRole.PARENT -> setOf(
                "Child Performance", "Attendance Report", "Fee Payment", "Approve Leave",
                "Parent Messaging", "School Notices"
            )
        }

        val roleModules = allModules.filter { it.title in allowedTitles }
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
