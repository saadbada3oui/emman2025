package com.panotv.app.ui.player

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.panotv.app.data.model.Channel
import com.panotv.app.data.repository.ChannelRepository
import kotlinx.coroutines.launch

class PlayerViewModel(
    private val repository: ChannelRepository
) : ViewModel() {
    
    private val _channel = MutableLiveData<Channel>()
    val channel: LiveData<Channel> = _channel
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    private val _isFavorite = MutableLiveData<Boolean>()
    val isFavorite: LiveData<Boolean> = _isFavorite
    
    private var currentChannelId: String? = null
    
    fun loadChannel(channelId: String) {
        currentChannelId = channelId
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val channel = repository.getChannelById(channelId)
                if (channel != null) {
                    _channel.value = channel
                    _isFavorite.value = channel.isFavorite
                    
                    // Mark as watched
                    repository.markAsWatched(channelId)
                } else {
                    _error.value = "Canal introuvable"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Erreur lors du chargement du canal"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun toggleFavorite() {
        currentChannelId?.let { channelId ->
            viewModelScope.launch {
                try {
                    val result = repository.toggleFavorite(channelId)
                    result.onSuccess { isFavorite ->
                        _isFavorite.value = isFavorite
                        // Update channel object
                        _channel.value?.let { channel ->
                            _channel.value = channel.copy(isFavorite = isFavorite)
                        }
                    }.onFailure { exception ->
                        _error.value = exception.message
                    }
                } catch (e: Exception) {
                    _error.value = e.message
                }
            }
        }
    }
    
    fun retryPlayback() {
        _error.value = null
        currentChannelId?.let { loadChannel(it) }
    }
    
    fun setError(errorMessage: String) {
        _error.value = errorMessage
    }
    
    fun clearError() {
        _error.value = null
    }
}