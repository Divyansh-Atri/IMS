package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.Student
import com.ims.app.data.model.UserRole
import com.ims.app.data.repository.FakeImsRepository
import com.ims.app.ui.session.SessionUser

class StudentListViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    data class FilterOption(
        val value: String,
        val label: String
    )

    var statusMessage by mutableStateOf("")
        private set

    var operationError by mutableStateOf("")
        private set

    fun getAvailableFilters(): List<FilterOption> {
        val batchFilters = repository.getBatches().map { FilterOption("batch:${it.id}", "Batch: ${it.name}") }
        val courseFilters = repository.getCourses().map { FilterOption("course:${it.id}", "Course: ${it.name}") }
        return listOf(FilterOption("all", "All")) + batchFilters + courseFilters
    }

    fun getFilteredStudents(currentUser: SessionUser, searchQuery: String, filterBy: String): List<Student> {
        val allStudents = repository.getStudents()
        
        return when (currentUser.role) {
            UserRole.ADMIN -> {
                // Admin sees all students with filtering
                var filtered = allStudents
                
                if (searchQuery.isNotBlank()) {
                    filtered = filtered.filter { student ->
                        student.name.contains(searchQuery, ignoreCase = true) ||
                        student.rollNo.contains(searchQuery, ignoreCase = true) ||
                        student.batch.contains(searchQuery, ignoreCase = true) ||
                        student.course.contains(searchQuery, ignoreCase = true)
                    }
                }
                
                when {
                    filterBy.startsWith("batch:") -> {
                        val batchId = filterBy.removePrefix("batch:")
                        val batchName = repository.getBatchById(batchId)?.name
                        if (batchName.isNullOrBlank()) filtered else filtered.filter { it.batch.equals(batchName, ignoreCase = true) }
                    }
                    filterBy.startsWith("course:") -> {
                        val courseId = filterBy.removePrefix("course:")
                        val courseName = repository.getCourseById(courseId)?.name
                        if (courseName.isNullOrBlank()) filtered else filtered.filter { it.course.equals(courseName, ignoreCase = true) }
                    }
                    else -> filtered
                }
            }
            
            UserRole.TEACHER -> {
                // Teacher sees all students; they can search by name or rollNo
                var filtered = allStudents

                if (searchQuery.isNotBlank()) {
                    filtered = filtered.filter { student ->
                        student.name.contains(searchQuery, ignoreCase = true) ||
                        student.rollNo.contains(searchQuery, ignoreCase = true)
                    }
                }

                filtered
            }
            
            UserRole.STUDENT -> {
                // Student sees only themselves
                allStudents.filter { it.rollNo == currentUser.rollNo }
            }
            
            UserRole.PARENT -> {
                // Parent sees only their mapped child — rollNo stores the child's roll number
                val childRollNo = currentUser.rollNo
                if (!childRollNo.isNullOrBlank()) {
                    allStudents.filter { it.rollNo == childRollNo }
                } else {
                    emptyList()
                }
            }
        }
    }

    fun editStudent(studentId: String) {
        clearMessages()
        statusMessage = "Edit student functionality coming soon..."
    }

    fun deleteStudent(studentId: String) {
        clearMessages()
        // In a real app, you'd implement this
        statusMessage = "Delete student functionality coming soon..."
    }

    fun viewStudentDetails(studentId: String) {
        clearMessages()
        statusMessage = "Student details view coming soon..."
    }

    fun viewStudentProgress(studentId: String) {
        clearMessages()
        statusMessage = "Student progress view coming soon..."
    }

    private fun clearMessages() {
        statusMessage = ""
        operationError = ""
    }
}
