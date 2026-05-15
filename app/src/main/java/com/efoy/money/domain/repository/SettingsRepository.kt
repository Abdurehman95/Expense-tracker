package com.efoy.money.domain.repository

interface SettingsRepository {
    fun isDarkMode(): Boolean
    fun setDarkMode(enabled: Boolean)
    fun isBiometricsEnabled(): Boolean
    fun setBiometricsEnabled(enabled: Boolean)
    fun getCurrency(): String
    fun setCurrency(currency: String)
    fun getLanguage(): String
    fun setLanguage(language: String)
}
