package com.panotv.streaming

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.panotv.streaming.data.local.PreferencesManager

class PanoTVApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize preferences and apply theme
        val preferencesManager = PreferencesManager(this)
        val isDarkMode = preferencesManager.isDarkModeEnabled()
        
        val mode = if (isDarkMode) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        
        AppCompatDelegate.setDefaultNightMode(mode)
    }
}