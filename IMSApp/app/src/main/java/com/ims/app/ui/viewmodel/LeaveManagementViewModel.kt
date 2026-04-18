package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.LeaveRequest
import com.ims.app.data.model.LeaveRequestStatus
import com.ims.app.data.model.UserRole
import com.ims.app.data.repository.FakeImsRepository
import com.ims.app.ui.session.SessionUser

class LeaveManagementViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    var requests by mutableStateOf(emptyList<LeaveRequest>())
        private set

    var fromDate by mutableStateOf("")
    var toDate by mutableStateOf("")
    var reason by mutableStateOf("")

    var message by mutableStateOf("")
        private set

    fun canReview(role: UserRole): Boolean = role == UserRole.ADMIN || role == UserRole.TEACHER

    fun loadRequests(currentUser: SessionUser) {
        requests = if (canReview(currentUser.role)) {
            repository.getAllLeaveRequests()
        } else {
            val student = repository.getStudents().firstOrNull { it.rollNo == currentUser.rollNo }
            if (student != null) repository.getLeaveRequestsForStudent(student.id) else emptyList()
        }
    }

    fun submitLeaveRequest(currentUser: SessionUser) {
        val student = repository.getStudents().firstOrNull { it.rollNo == currentUser.rollNo }
        if (student == null) {
            message = "Student account not found."
            return
        }

        val cleanFrom = fromDate.trim()
        val cleanTo = toDate.trim()
        val cleanReason = reason.trim()

        if (cleanFrom.isBlank() || cleanTo.isBlank() || cleanReason.isBlank()) {
            message = "Fill from date, to date, and reason."
            return
        }

        val created = repository.createLeaveRequest(
            studentId = student.id,
            fromDate = cleanFrom,
            toDate = cleanTo,
            reason = cleanReason
        )

        if (created == null) {
            message = "Unable to create request."
            return
        }

        fromDate = ""
        toDate = ""
        reason = ""
        loadRequests(currentUser)
        message = "Leave request submitted."
    }

    fun approveRequest(requestId: String, reviewer: SessionUser) {
        repository.updateLeaveRequestStatus(
            requestId = requestId,
            status = LeaveRequestStatus.APPROVED,
            reviewerName = reviewer.name
        )
        loadRequests(reviewer)
        message = "Request approved."
    }

    fun rejectRequest(requestId: String, reviewer: SessionUser) {
        repository.updateLeaveRequestStatus(
            requestId = requestId,
            status = LeaveRequestStatus.REJECTED,
            reviewerName = reviewer.name
        )
        loadRequests(reviewer)
        message = "Request rejected."
    }
}
