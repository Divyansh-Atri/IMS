package com.ims.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ims.app.data.repository.FakeImsRepository

class SettingsViewModel(
    private val repository: FakeImsRepository = FakeImsRepository()
) : ViewModel() {
    var selectedLanguage by mutableStateOf("")
        private set

    var selectedCountry by mutableStateOf("")
        private set

    var selectedCurrency by mutableStateOf("")
        private set

    var selectedTimeZone by mutableStateOf("")
        private set

    var selectedGradingPolicy by mutableStateOf("")
        private set

    var autoUniqueIdsEnabled by mutableStateOf(true)
        private set

    var notificationsEnabled by mutableStateOf(true)
        private set

    var lastGeneratedStudentId by mutableStateOf("Not generated yet")
        private set

    var saveMessage by mutableStateOf("")
        private set

    init {
        val region = repository.getRegionSettings()
        val general = repository.getGeneralSettings()
        selectedLanguage = region.language
        selectedCountry = region.country
        selectedCurrency = region.currency
        selectedTimeZone = region.timeZone
        selectedGradingPolicy = general.gradingSystem
        autoUniqueIdsEnabled = general.autoUniqueIdsEnabled
    }

    fun updateLanguage(language: String) {
        selectedLanguage = language
    }

    fun updateCountry(country: String) {
        selectedCountry = country
    }

    fun updateCurrency(currency: String) {
        selectedCurrency = currency
    }

    fun updateTimeZone(timeZone: String) {
        selectedTimeZone = timeZone
    }

    fun updateGradingPolicy(policy: String) {
        selectedGradingPolicy = policy
    }

    fun updateAutoUniqueIds(enabled: Boolean) {
        autoUniqueIdsEnabled = enabled
    }

    fun updateNotifications(enabled: Boolean) {
        notificationsEnabled = enabled
    }

    fun generateStudentId() {
        lastGeneratedStudentId = repository.generateStudentUniqueId()
    }

    fun saveSettings() {
        repository.updateRegionSettings(
            language = selectedLanguage,
            country = selectedCountry,
            currency = selectedCurrency,
            timeZone = selectedTimeZone
        )
        repository.updateGeneralSettings(
            gradingSystem = selectedGradingPolicy,
            autoUniqueIdsEnabled = autoUniqueIdsEnabled
        )
        saveMessage = "Settings saved successfully."
    }
}
