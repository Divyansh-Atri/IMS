package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.repository.FakeImsRepository

class AddStudentViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    var statusMessage by mutableStateOf("")
        private set

    var operationError by mutableStateOf("")
        private set

    fun addStudent(
        name: String,
        rollNo: String,
        batch: String,
        phone: String = "",
        email: String = "",
        course: String = ""
    ): Boolean {
        clearMessages()
        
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
            batch = batch,
            phone = phone,
            email = email,
            course = course,
            enrolledDate = java.time.LocalDate.now().toString()
        )

        // Add to repository
        repository.addStudent(newStudent)
        statusMessage = "Student added successfully."
        return true
    }

    private fun clearMessages() {
        statusMessage = ""
        operationError = ""
    }
}
