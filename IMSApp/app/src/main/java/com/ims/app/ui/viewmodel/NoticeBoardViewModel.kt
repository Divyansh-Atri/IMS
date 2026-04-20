package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.model.Notice
import com.ims.app.data.model.NoticePriority
import com.ims.app.data.model.UserRole
import com.ims.app.data.repository.FakeImsRepository
import com.ims.app.ui.session.SessionUser

import com.ims.app.data.model.SmsAlert

class NoticeBoardViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {

    var notices by mutableStateOf(emptyList<Notice>())
        private set

    var smsAlerts by mutableStateOf(emptyList<SmsAlert>())
        private set

    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var target by mutableStateOf("All")
    var priority by mutableStateOf(NoticePriority.MEDIUM)

    var message by mutableStateOf("")
        private set

    fun canPost(role: UserRole): Boolean = role == UserRole.ADMIN || role == UserRole.TEACHER

    fun loadNotices() {
        notices = repository.getNotices()
        smsAlerts = repository.getSmsAlerts()
    }

    fun postNotice(currentUser: SessionUser) {
        val cleanTitle = title.trim()
        val cleanDescription = description.trim()

        if (cleanTitle.isBlank() || cleanDescription.isBlank()) {
            message = "Enter notice title and description."
            return
        }

        repository.postNotice(
            title = cleanTitle,
            description = cleanDescription,
            postedBy = currentUser.name,
            target = target.trim().ifBlank { "All" },
            priority = priority,
            postedOn = java.time.LocalDate.now().toString()
        )

        title = ""
        description = ""
        loadNotices()
        message = "Notice posted successfully."
    }

    fun deleteNotice(noticeId: String) {
        val removed = repository.deleteNotice(noticeId)
        if (removed) {
            loadNotices()
            message = "Notice removed."
        }
    }
}
