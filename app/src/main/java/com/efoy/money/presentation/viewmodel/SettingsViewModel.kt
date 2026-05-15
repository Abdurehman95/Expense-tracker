package com.efoy.money.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.efoy.money.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class SettingsState(
    val isDarkMode: Boolean = true,
    val isBiometricsEnabled: Boolean = false,
    val currency: String = "USD / ETB",
    val language: String = "English"
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(
        SettingsState(
            isDarkMode = repository.isDarkMode(),
            isBiometricsEnabled = repository.isBiometricsEnabled(),
            currency = repository.getCurrency(),
            language = repository.getLanguage()
        )
    )
    val state = _state.asStateFlow()

    fun toggleDarkMode(enabled: Boolean) {
        repository.setDarkMode(enabled)
        _state.update { it.copy(isDarkMode = enabled) }
    }

    fun toggleBiometrics(enabled: Boolean) {
        repository.setBiometricsEnabled(enabled)
        _state.update { it.copy(isBiometricsEnabled = enabled) }
    }

    fun setCurrency(currency: String) {
        repository.setCurrency(currency)
        _state.update { it.copy(currency = currency) }
    }

    fun setLanguage(language: String) {
        repository.setLanguage(language)
        _state.update { it.copy(language = language) }
    }
}
