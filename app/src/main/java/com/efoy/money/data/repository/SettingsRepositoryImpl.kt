package com.efoy.money.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.efoy.money.domain.repository.SettingsRepository
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val context: Context
) : SettingsRepository {

    private val prefs: SharedPreferences = context.getSharedPreferences("efoy_settings", Context.MODE_PRIVATE)

    override fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", true)

    override fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    override fun isBiometricsEnabled(): Boolean = prefs.getBoolean("biometrics_enabled", false)

    override fun setBiometricsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometrics_enabled", enabled).apply()
    }

    override fun getCurrency(): String = prefs.getString("currency", "USD / ETB") ?: "USD / ETB"

    override fun setCurrency(currency: String) {
        prefs.edit().putString("currency", currency).apply()
    }

    override fun getLanguage(): String = prefs.getString("language", "English") ?: "English"

    override fun setLanguage(language: String) {
        prefs.edit().putString("language", language).apply()
    }
}
