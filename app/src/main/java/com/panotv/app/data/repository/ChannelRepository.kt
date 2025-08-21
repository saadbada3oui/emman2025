package com.panotv.app.data.repository

import com.panotv.app.data.api.ApiService
import com.panotv.app.data.database.ChannelDao
import com.panotv.app.data.model.Channel
import com.panotv.app.data.model.Category
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.*

class ChannelRepository(
    private val apiService: ApiService,
    private val channelDao: ChannelDao
) {
    
    // Local data flows
    fun getAllChannels(): Flow<List<Channel>> = channelDao.getAllChannels()
    
    fun getFavoriteChannels(): Flow<List<Channel>> = channelDao.getFavoriteChannels()
    
    fun getChannelsByCategory(category: String): Flow<List<Channel>> = 
        channelDao.getChannelsByCategory(category)
    
    fun getRecentChannels(limit: Int = 10): Flow<List<Channel>> = 
        channelDao.getRecentChannels(limit)
    
    fun getPopularChannels(limit: Int = 20): Flow<List<Channel>> = 
        channelDao.getPopularChannels(limit)
    
    fun searchChannels(query: String): Flow<List<Channel>> = 
        channelDao.searchChannels(query)
    
    // Remote data operations
    suspend fun refreshChannels(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getChannels()
            if (response.success && response.data != null) {
                val channels = response.data.channels
                channelDao.insertChannels(channels)
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message ?: "Unknown error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun refreshChannelsByCategory(category: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getChannelsByCategory(category)
            if (response.success && response.data != null) {
                val channels = response.data.channels
                channelDao.insertChannels(channels)
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message ?: "Unknown error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun searchChannelsRemote(query: String): Result<List<Channel>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.searchChannels(query)
            if (response.success && response.data != null) {
                Result.success(response.data.channels)
            } else {
                Result.failure(Exception(response.message ?: "Unknown error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Local data operations
    suspend fun getChannelById(channelId: String): Channel? = withContext(Dispatchers.IO) {
        channelDao.getChannelById(channelId)
    }
    
    suspend fun toggleFavorite(channelId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val channel = channelDao.getChannelById(channelId)
            if (channel != null) {
                val newFavoriteStatus = !channel.isFavorite
                channelDao.updateFavoriteStatus(channelId, newFavoriteStatus)
                Result.success(newFavoriteStatus)
            } else {
                Result.failure(Exception("Channel not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun markAsWatched(channelId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val timestamp = System.currentTimeMillis()
            channelDao.updateLastWatched(channelId, timestamp)
            channelDao.incrementWatchCount(channelId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getChannelCount(): Int = withContext(Dispatchers.IO) {
        channelDao.getChannelCount()
    }
    
    suspend fun getFavoriteCount(): Int = withContext(Dispatchers.IO) {
        channelDao.getFavoriteCount()
    }
    
    suspend fun clearAllData(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            channelDao.deleteAllChannels()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}