package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.AttendanceEntry
import com.ims.app.data.model.AttendanceStatus
import com.ims.app.data.model.SubjectAttendanceSummary
import com.ims.app.data.repository.FakeImsRepository

class AttendanceViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    var entries by mutableStateOf(repository.getAttendanceSheet())
        private set

    var saveMessage by mutableStateOf("")
        private set

    fun updateStatus(studentId: String, status: AttendanceStatus) {
        entries = entries.map {
            if (it.student.id == studentId) it.copy(status = status) else it
        }
        repository.updateAttendanceSheet(entries)
    }

    fun updateRemarks(studentId: String, remarks: String) {
        entries = entries.map {
            if (it.student.id == studentId) it.copy(remarks = remarks) else it
        }
        repository.updateAttendanceSheet(entries)
    }

    fun markAll(status: AttendanceStatus) {
        entries = entries.map { it.copy(status = status) }
        repository.updateAttendanceSheet(entries)
    }

    fun saveAttendance(subject: String = "DSA") {
        saveMessage = repository.saveAttendance(entries, subject)
    }

    fun getSubjectAttendanceForRoll(rollNo: String?, subjects: List<String>): List<SubjectAttendanceSummary> {
        if (rollNo.isNullOrBlank()) return emptyList()
        val student = repository.getStudents().firstOrNull { it.rollNo == rollNo } ?: return emptyList()
        return repository.getSubjectAttendanceForStudent(student.id, subjects)
    }

    fun refreshFromRepository() {
        entries = repository.getAttendanceSheet()
    }

    val presentCount: Int
        get() = entries.count { it.status == AttendanceStatus.PRESENT }

    val absentCount: Int
        get() = entries.count { it.status == AttendanceStatus.ABSENT }

    val leaveCount: Int
        get() = entries.count { it.status == AttendanceStatus.LEAVE }
}
