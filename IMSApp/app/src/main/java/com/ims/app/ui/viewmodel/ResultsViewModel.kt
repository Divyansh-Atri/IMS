package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.Result
import com.ims.app.data.model.UserRole
import com.ims.app.data.repository.FakeImsRepository
import com.ims.app.ui.session.SessionUser

class ResultsViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    var results by mutableStateOf(emptyList<Result>())
        private set

    var message by mutableStateOf("")
        private set

    fun loadResults(currentUser: SessionUser?) {
        if (currentUser == null) {
            results = emptyList()
            message = "Please login first."
            return
        }

        results = when (currentUser.role) {
            UserRole.STUDENT -> {
                val rollNo = currentUser.rollNo
                val student = repository.getStudents().firstOrNull { it.rollNo == rollNo }
                if (student != null) repository.getPublishedResultsForStudent(student.id) else emptyList()
            }
            UserRole.PARENT -> {
                val parentUsername = currentUser.username.orEmpty()
                repository.getPublishedResultsForParent(parentUsername)
            }
            UserRole.ADMIN,
            UserRole.TEACHER -> emptyList()
        }

        message = if (results.isEmpty()) {
            "No published results found yet. Ask Admin/Teacher to publish results first."
        } else {
            "Showing ${results.size} published result(s)."
        }
    }
}
