package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.BatchItem
import com.ims.app.data.model.CourseItem
import com.ims.app.data.repository.FakeImsRepository

class AddStudentViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    var batches by mutableStateOf<List<BatchItem>>(emptyList())
        private set

    var courses by mutableStateOf<List<CourseItem>>(emptyList())
        private set

    var statusMessage by mutableStateOf("")
        private set

    var operationError by mutableStateOf("")
        private set

    init {
        refreshData()
    }

    fun refreshData() {
        batches = repository.getBatches()
        courses = repository.getCourses()
    }

    fun addStudent(
        name: String,
        rollNo: String,
        batchId: String,
        phone: String = "",
        email: String = ""
    ): Boolean {
        clearMessages()

        if (batchId.isBlank()) {
            operationError = "Select a batch before saving the student."
            return false
        }

        val batch = repository.getBatchById(batchId)
        if (batch == null) {
            operationError = "Selected batch no longer exists."
            return false
        }

        val courseName = repository.getCourseById(batch.courseId)?.name.orEmpty()
        
        // Check if roll number already exists
        val existingStudent = repository.findStudentByRollNo(rollNo)
        if (existingStudent != null) {
            operationError = "A student with this roll number already exists."
            return false
        }

        // Generate unique ID
        val id = "S${System.currentTimeMillis().toString().takeLast(4)}"
        
        // Create new student
        val newStudent = com.ims.app.data.model.Student(
            id = id,
            name = name,
            rollNo = rollNo,
            batch = batch.name,
            phone = phone,
            email = email,
            course = courseName,
            enrolledDate = java.time.LocalDate.now().toString()
        )

        // Add student and sync membership with selected batch.
        val saved = repository.addStudentToBatch(newStudent, batchId)
        if (saved == null) {
            operationError = "Failed to map student to selected batch."
            return false
        }

        refreshData()
        statusMessage = "Student added successfully."
        return true
    }

    private fun clearMessages() {
        statusMessage = ""
        operationError = ""
    }
}
