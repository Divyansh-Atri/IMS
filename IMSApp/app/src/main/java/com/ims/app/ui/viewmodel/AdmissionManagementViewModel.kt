package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.AdmissionStatus
import com.ims.app.data.repository.FakeImsRepository

class AdmissionManagementViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    var statusMessage by mutableStateOf("")
        private set

    var operationError by mutableStateOf("")
        private set

    fun getAdmissionSubmissions() = repository.getAdmissionSubmissions()
    
    fun getSubmissionsByStatus(status: AdmissionStatus) = repository.getAdmissionSubmissionsByStatus(status)

    fun updateAdmissionStatus(
        submissionId: String,
        status: AdmissionStatus,
        reviewedBy: String = "",
        adminNotes: String = "",
        rejectionReason: String = ""
    ) {
        clearMessages()
        try {
            repository.updateAdmissionStatus(
                submissionId = submissionId,
                status = status,
                reviewedBy = reviewedBy,
                adminNotes = adminNotes,
                rejectionReason = rejectionReason
            )
            statusMessage = when (status) {
                AdmissionStatus.ADMITTED -> "Application approved successfully"
                AdmissionStatus.REJECTED -> "Application rejected"
                AdmissionStatus.UNDER_REVIEW -> "Application marked for review"
                else -> "Application status updated"
            }
        } catch (e: Exception) {
            operationError = "Failed to update application: ${e.message}"
        }
    }

    private fun clearMessages() {
        statusMessage = ""
        operationError = ""
    }
}
