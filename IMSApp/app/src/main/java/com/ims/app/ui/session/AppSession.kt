package com.ims.app.ui.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ims.app.data.model.UserRole

data class SessionUser(
    val role: UserRole,
    val name: String,
    val rollNo: String? = null,
    val username: String? = null
)

object AppSession {
    var currentUser: SessionUser? by mutableStateOf(null)
}
