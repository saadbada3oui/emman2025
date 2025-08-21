package com.panotv.streaming.data.repository

import android.util.Log
import com.panotv.streaming.data.local.PreferencesManager
import com.panotv.streaming.data.model.Channel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class FavoritesRepository(private val preferencesManager: PreferencesManager) {
    
    private val _favorites = MutableStateFlow<List<Channel>>(emptyList())
    val favorites: Flow<List<Channel>> = _favorites.asStateFlow()
    
    private val tag = "FavoritesRepository"
    
    init {
        loadFavorites()
    }
    
    private fun loadFavorites() {
        try {
            val favoriteChannels = preferencesManager.getFavoriteChannels()
            _favorites.value = favoriteChannels
            Log.d(tag, "Loaded ${favoriteChannels.size} favorite channels")
        } catch (e: Exception) {
            Log.e(tag, "Error loading favorites", e)
            _favorites.value = emptyList()
        }
    }
    
    suspend fun addToFavorites(channel: Channel) = withContext(Dispatchers.IO) {
        try {
            preferencesManager.addToFavorites(channel)
            loadFavorites() // Refresh the flow
            Log.d(tag, "Added channel ${channel.name} to favorites")
        } catch (e: Exception) {
            Log.e(tag, "Error adding channel to favorites", e)
        }
    }
    
    suspend fun removeFromFavorites(channelId: String) = withContext(Dispatchers.IO) {
        try {
            preferencesManager.removeFromFavorites(channelId)
            loadFavorites() // Refresh the flow
            Log.d(tag, "Removed channel $channelId from favorites")
        } catch (e: Exception) {
            Log.e(tag, "Error removing channel from favorites", e)
        }
    }
    
    fun isFavorite(channelId: String): Boolean {
        return preferencesManager.isFavorite(channelId)
    }
    
    suspend fun toggleFavorite(channel: Channel): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            if (isFavorite(channel.id)) {
                removeFromFavorites(channel.id)
                false
            } else {
                addToFavorites(channel)
                true
            }
        } catch (e: Exception) {
            Log.e(tag, "Error toggling favorite for channel ${channel.id}", e)
            false
        }
    }
    
    suspend fun getFavoriteChannels(): List<Channel> = withContext(Dispatchers.IO) {
        return@withContext try {
            preferencesManager.getFavoriteChannels()
        } catch (e: Exception) {
            Log.e(tag, "Error getting favorite channels", e)
            emptyList()
        }
    }
    
    suspend fun clearAllFavorites() = withContext(Dispatchers.IO) {
        try {
            val currentFavorites = preferencesManager.getFavoriteChannels()
            currentFavorites.forEach { channel ->
                preferencesManager.removeFromFavorites(channel.id)
            }
            loadFavorites() // Refresh the flow
            Log.d(tag, "Cleared all favorites")
        } catch (e: Exception) {
            Log.e(tag, "Error clearing favorites", e)
        }
    }
}