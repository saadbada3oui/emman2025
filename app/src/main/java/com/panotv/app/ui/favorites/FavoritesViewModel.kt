package com.panotv.app.ui.favorites

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.panotv.app.data.model.Channel
import com.panotv.app.data.repository.ChannelRepository
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: ChannelRepository
) : ViewModel() {
    
    private val _favoriteChannels = MutableLiveData<List<Channel>>()
    val favoriteChannels: LiveData<List<Channel>> = _favoriteChannels
    
    init {
        loadFavoriteChannels()
    }
    
    private fun loadFavoriteChannels() {
        viewModelScope.launch {
            repository.getFavoriteChannels().collect { channels ->
                _favoriteChannels.value = channels
            }
        }
    }
    
    fun removeFromFavorites(channelId: String) {
        viewModelScope.launch {
            try {
                repository.toggleFavorite(channelId)
                // The list will be updated automatically through the Flow
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}