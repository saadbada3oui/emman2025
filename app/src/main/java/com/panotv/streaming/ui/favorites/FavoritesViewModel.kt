package com.panotv.streaming.ui.favorites

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.panotv.streaming.data.model.Channel
import com.panotv.streaming.data.repository.FavoritesRepository
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {
    
    private val _favorites = MutableLiveData<List<Channel>>()
    val favorites: LiveData<List<Channel>> = _favorites
    
    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading
    
    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error
    
    private val _removeResult = MutableLiveData<String>()
    val removeResult: LiveData<String> = _removeResult
    
    fun loadFavorites() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = ""
            
            try {
                val favoriteChannels = favoritesRepository.getFavoriteChannels()
                _favorites.value = favoriteChannels
            } catch (e: Exception) {
                _error.value = e.message ?: "Erreur lors du chargement des favoris"
            } finally {
                _loading.value = false
            }
        }
    }
    
    fun removeFromFavorites(channelId: String) {
        viewModelScope.launch {
            try {
                // Find the channel name before removing
                val channelName = _favorites.value?.find { it.id == channelId }?.name ?: ""
                
                favoritesRepository.removeFromFavorites(channelId)
                
                // Refresh the list
                loadFavorites()
                
                _removeResult.value = channelName
            } catch (e: Exception) {
                _error.value = "Erreur lors de la suppression du favori"
            }
        }
    }
    
    fun clearAllFavorites() {
        viewModelScope.launch {
            try {
                favoritesRepository.clearAllFavorites()
                loadFavorites()
            } catch (e: Exception) {
                _error.value = "Erreur lors de la suppression de tous les favoris"
            }
        }
    }
}

class FavoritesViewModelFactory(
    private val favoritesRepository: FavoritesRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FavoritesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FavoritesViewModel(favoritesRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}