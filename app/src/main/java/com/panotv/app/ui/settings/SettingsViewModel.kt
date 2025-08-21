package com.panotv.app.ui.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SettingsViewModel : ViewModel() {
    
    private val _isDarkMode = MutableLiveData<Boolean>()
    val isDarkMode: LiveData<Boolean> = _isDarkMode
    
    private val _appVersion = MutableLiveData<String>()
    val appVersion: LiveData<String> = _appVersion
    
    init {
        loadSettings()
    }
    
    private fun loadSettings() {
        // Load settings from SharedPreferences
        _isDarkMode.value = true // Default to dark mode
        _appVersion.value = "1.0.0"
    }
    
    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        // Save to SharedPreferences
    }
}