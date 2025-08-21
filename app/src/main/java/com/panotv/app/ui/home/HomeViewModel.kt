package com.panotv.app.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.panotv.app.data.model.Category
import com.panotv.app.data.model.Channel
import com.panotv.app.data.repository.ChannelRepository
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: ChannelRepository
) : ViewModel() {
    
    private val _categories = MutableLiveData<List<Category>>()
    val categories: LiveData<List<Category>> = _categories
    
    private val _channels = MutableLiveData<List<Channel>>()
    val channels: LiveData<List<Channel>> = _channels
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    private var selectedCategory: Category? = null
    private var searchQuery: String = ""
    
    init {
        loadInitialData()
    }
    
    private fun loadInitialData() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                // Load categories
                loadCategories()
                
                // Load popular channels
                loadPopularChannels()
                
            } catch (e: Exception) {
                _error.value = e.message ?: "Une erreur s'est produite"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private suspend fun loadCategories() {
        // For now, we'll use predefined categories
        // In a real app, this would come from the API
        val predefinedCategories = listOf(
            Category("sports", "sports", "Sports", null, "#FF6F3C"),
            Category("news", "news", "Actualités", null, "#2196F3"),
            Category("movies", "movies", "Films", null, "#9C27B0"),
            Category("series", "series", "Séries", null, "#E91E63"),
            Category("kids", "kids", "Enfants", null, "#4CAF50"),
            Category("music", "music", "Musique", null, "#FF9800"),
            Category("entertainment", "entertainment", "Divertissement", null, "#795548"),
            Category("documentary", "documentary", "Documentaires", null, "#607D8B")
        )
        _categories.value = predefinedCategories
    }
    
    private suspend fun loadPopularChannels() {
        repository.getPopularChannels(20).collect { channels ->
            _channels.value = channels
        }
    }
    
    fun selectCategory(category: Category) {
        selectedCategory = category
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.getChannelsByCategory(category.name).collect { channels ->
                    _channels.value = channels
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun searchChannels(query: String) {
        searchQuery = query
        if (query.isBlank()) {
            // If search is cleared, show channels based on selected category
            selectedCategory?.let { selectCategory(it) } ?: loadPopularChannels()
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.searchChannels(query).collect { channels ->
                    _channels.value = channels
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun toggleFavorite(channelId: String) {
        viewModelScope.launch {
            try {
                repository.toggleFavorite(channelId)
                // Refresh the current channel list to update favorite status
                refreshCurrentChannels()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
    
    fun refreshData() {
        loadInitialData()
    }
    
    private suspend fun refreshCurrentChannels() {
        when {
            searchQuery.isNotBlank() -> {
                repository.searchChannels(searchQuery).collect { channels ->
                    _channels.value = channels
                }
            }
            selectedCategory != null -> {
                repository.getChannelsByCategory(selectedCategory!!.name).collect { channels ->
                    _channels.value = channels
                }
            }
            else -> {
                loadPopularChannels()
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
}