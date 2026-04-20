package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.TimeTableEntry
import com.ims.app.data.repository.FakeImsRepository

class TimeTableViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    var allTimeTableEntries by mutableStateOf<List<TimeTableEntry>>(emptyList())
        private set

    var statusMessage by mutableStateOf("")
        private set

    var operationError by mutableStateOf("")
        private set

    init {
        loadTimeTableEntries()
    }

    private fun loadTimeTableEntries() {
        allTimeTableEntries = repository.getTimeTableEntries()
    }

    fun addTimeTableEntry(
        subject: String,
        teacher: String,
        className: String,
        dayOfWeek: String,
        startTime: String,
        endTime: String
    ) {
        clearMessages()
        
        if (subject.isBlank() || teacher.isBlank() || className.isBlank()) {
            operationError = "All fields are required."
            return
        }

        if (startTime >= endTime) {
            operationError = "Start time must be before end time."
            return
        }

        repository.addTimeTableEntry(subject, teacher, className, dayOfWeek, startTime, endTime)
        loadTimeTableEntries()
        statusMessage = "Time table entry added successfully."
    }

    fun deleteTimeTableEntry(entryId: String) {
        clearMessages()
        repository.deleteTimeTableEntry(entryId)
        loadTimeTableEntries()
        statusMessage = "Time table entry deleted successfully."
    }

    fun getTeacherTimeTable(teacherName: String): List<TimeTableEntry> {
        return allTimeTableEntries.filter { it.teacher.equals(teacherName, ignoreCase = true) }
            .sortedBy { it.dayOfWeek }
    }

    fun getStudentTimeTable(): List<TimeTableEntry> {
        // For demo purposes, return all entries. In real app, this would filter by student's class
        return allTimeTableEntries
            .sortedBy { it.dayOfWeek }
    }

    private fun clearMessages() {
        statusMessage = ""
        operationError = ""
    }
}
