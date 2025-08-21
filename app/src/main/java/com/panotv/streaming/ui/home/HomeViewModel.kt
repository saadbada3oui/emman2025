package com.panotv.streaming.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.panotv.streaming.data.model.Channel
import com.panotv.streaming.data.model.Category
import com.panotv.streaming.data.repository.ChannelRepository
import com.panotv.streaming.data.repository.FavoritesRepository
import kotlinx.coroutines.launch

class HomeViewModel(
    private val channelRepository: ChannelRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {
    
    private val _categories = MutableLiveData<List<Category>>()
    val categories: LiveData<List<Category>> = _categories
    
    private val _channels = MutableLiveData<List<Channel>>()
    val channels: LiveData<List<Channel>> = _channels
    
    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading
    
    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error
    
    private val _favoriteToggleResult = MutableLiveData<Pair<Channel, Boolean>>()
    val favoriteToggleResult: LiveData<Pair<Channel, Boolean>> = _favoriteToggleResult
    
    private var allChannels: List<Channel> = emptyList()
    private var selectedCategoryId: String = "all"
    private var searchQuery: String = ""
    
    fun loadChannels() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = ""
            
            try {
                val result = channelRepository.getChannels()
                if (result.isSuccess) {
                    val response = result.getOrNull()
                    if (response != null) {
                        allChannels = response.channels
                        
                        // Add "All" category at the beginning
                        val allCategory = Category("all", "Toutes")
                        val categoriesWithAll = listOf(allCategory) + response.categories
                        _categories.value = categoriesWithAll
                        
                        // Show all channels initially
                        filterChannels()
                    }
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Erreur inconnue"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Erreur lors du chargement des chaînes"
            } finally {
                _loading.value = false
            }
        }
    }
    
    fun refreshChannels() {
        loadChannels()
    }
    
    fun selectCategory(categoryId: String) {
        selectedCategoryId = categoryId
        filterChannels()
    }
    
    fun searchChannels(query: String) {
        searchQuery = query.lowercase()
        filterChannels()
    }
    
    fun clearSearch() {
        searchQuery = ""
        filterChannels()
    }
    
    private fun filterChannels() {
        var filteredChannels = allChannels
        
        // Filter by category
        if (selectedCategoryId != "all") {
            filteredChannels = filteredChannels.filter { it.category == selectedCategoryId }
        }
        
        // Filter by search query
        if (searchQuery.isNotEmpty()) {
            filteredChannels = filteredChannels.filter { channel ->
                channel.name.lowercase().contains(searchQuery) ||
                channel.description.lowercase().contains(searchQuery)
            }
        }
        
        _channels.value = filteredChannels
    }
    
    fun toggleFavorite(channel: Channel) {
        viewModelScope.launch {
            try {
                val isNowFavorite = favoritesRepository.toggleFavorite(channel)
                _favoriteToggleResult.value = Pair(channel, isNowFavorite)
            } catch (e: Exception) {
                _error.value = "Erreur lors de la mise à jour des favoris"
            }
        }
    }
    
    fun isFavorite(channelId: String): Boolean {
        return favoritesRepository.isFavorite(channelId)
    }
}

class HomeViewModelFactory(
    private val channelRepository: ChannelRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(channelRepository, favoritesRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}