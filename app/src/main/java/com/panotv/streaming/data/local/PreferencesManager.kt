package com.panotv.streaming.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.panotv.streaming.data.model.Channel

class PreferencesManager(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val PREFS_NAME = "panotv_preferences"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_FIRST_LAUNCH = "first_launch"
        private const val KEY_LAST_UPDATE = "last_update"
    }
    
    // Favorites Management
    fun getFavoriteChannels(): List<Channel> {
        val favoritesJson = sharedPreferences.getString(KEY_FAVORITES, "[]")
        val type = object : TypeToken<List<Channel>>() {}.type
        return try {
            gson.fromJson(favoritesJson, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    fun addToFavorites(channel: Channel) {
        val currentFavorites = getFavoriteChannels().toMutableList()
        if (!currentFavorites.any { it.id == channel.id }) {
            currentFavorites.add(channel)
            saveFavorites(currentFavorites)
        }
    }
    
    fun removeFromFavorites(channelId: String) {
        val currentFavorites = getFavoriteChannels().toMutableList()
        currentFavorites.removeAll { it.id == channelId }
        saveFavorites(currentFavorites)
    }
    
    fun isFavorite(channelId: String): Boolean {
        return getFavoriteChannels().any { it.id == channelId }
    }
    
    private fun saveFavorites(favorites: List<Channel>) {
        val favoritesJson = gson.toJson(favorites)
        sharedPreferences.edit()
            .putString(KEY_FAVORITES, favoritesJson)
            .apply()
    }
    
    // Theme Management
    fun isDarkModeEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_DARK_MODE, true) // Default to dark mode
    }
    
    fun setDarkModeEnabled(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(KEY_DARK_MODE, enabled)
            .apply()
    }
    
    // First Launch
    fun isFirstLaunch(): Boolean {
        return sharedPreferences.getBoolean(KEY_FIRST_LAUNCH, true)
    }
    
    fun setFirstLaunchCompleted() {
        sharedPreferences.edit()
            .putBoolean(KEY_FIRST_LAUNCH, false)
            .apply()
    }
    
    // Last Update
    fun getLastUpdateTime(): Long {
        return sharedPreferences.getLong(KEY_LAST_UPDATE, 0L)
    }
    
    fun setLastUpdateTime(timestamp: Long) {
        sharedPreferences.edit()
            .putLong(KEY_LAST_UPDATE, timestamp)
            .apply()
    }
    
    // Clear all data
    fun clearAllData() {
        sharedPreferences.edit().clear().apply()
    }
}