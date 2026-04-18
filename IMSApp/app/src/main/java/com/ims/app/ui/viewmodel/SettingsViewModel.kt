package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class SettingsViewModel : ViewModel() {
    var selectedLanguage by mutableStateOf("English")
        private set

    var selectedGradingPolicy by mutableStateOf("Marks")
        private set

    var notificationsEnabled by mutableStateOf(true)
        private set

    var saveMessage by mutableStateOf("")
        private set

    fun updateLanguage(language: String) {
        selectedLanguage = language
    }

    fun updateGradingPolicy(policy: String) {
        selectedGradingPolicy = policy
    }

    fun updateNotifications(enabled: Boolean) {
        notificationsEnabled = enabled
    }

    fun saveSettings() {
        saveMessage = "Settings saved successfully."
    }
}
