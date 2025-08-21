package com.panotv.streaming.data.repository

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.panotv.streaming.data.api.ApiConstants
import com.panotv.streaming.data.api.ChannelApiService
import com.panotv.streaming.data.model.Channel
import com.panotv.streaming.data.model.ChannelsResponse
import com.panotv.streaming.data.model.Category
import com.panotv.streaming.utils.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

class ChannelRepository(private val context: Context) {
    
    private val apiService: ChannelApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChannelApiService::class.java)
    }
    
    private val gson = Gson()
    private val tag = "ChannelRepository"
    
    suspend fun getChannels(): Result<ChannelsResponse> = withContext(Dispatchers.IO) {
        try {
            if (!NetworkUtils.isNetworkAvailable(context)) {
                return@withContext Result.failure(IOException("No internet connection"))
            }
            
            val response = apiService.getChannels()
            if (response.isSuccessful && response.body() != null) {
                Log.d(tag, "Successfully fetched channels from API")
                Result.success(response.body()!!)
            } else {
                Log.e(tag, "API response failed: ${response.code()} - ${response.message()}")
                // Try fallback data
                loadFallbackData()
            }
        } catch (e: Exception) {
            Log.e(tag, "Error fetching channels from API", e)
            // Try fallback data
            loadFallbackData()
        }
    }
    
    private fun loadFallbackData(): Result<ChannelsResponse> {
        return try {
            // Load sample data from assets or create default data
            val fallbackResponse = createFallbackChannelsResponse()
            Log.d(tag, "Using fallback channel data")
            Result.success(fallbackResponse)
        } catch (e: Exception) {
            Log.e(tag, "Error loading fallback data", e)
            Result.failure(e)
        }
    }
    
    private fun createFallbackChannelsResponse(): ChannelsResponse {
        val categories = listOf(
            Category("sports", "Sports"),
            Category("news", "Actualités"),
            Category("movies", "Films"),
            Category("series", "Séries"),
            Category("kids", "Enfants"),
            Category("music", "Musique"),
            Category("documentary", "Documentaires")
        )
        
        val channels = listOf(
            Channel(
                id = "tf1",
                name = "TF1",
                description = "Première chaîne généraliste française",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/d/dc/TF1_logo_2013.svg/200px-TF1_logo_2013.svg.png",
                streamUrl = "https://tf1-hls-live-ssl.tf1.fr/tf1/1/hls/live_2328.m3u8",
                category = "news"
            ),
            Channel(
                id = "france2",
                name = "France 2",
                description = "Deuxième chaîne publique française",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7b/France_2_logo_2018.svg/200px-France_2_logo_2018.svg.png",
                streamUrl = "https://france2-hls-live-ssl.francetv.fr/france2/1/hls/live_2328.m3u8",
                category = "news"
            ),
            Channel(
                id = "eurosport1",
                name = "Eurosport 1",
                description = "Chaîne sportive européenne",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d0/Eurosport_1_logo_2015.svg/200px-Eurosport_1_logo_2015.svg.png",
                streamUrl = "https://eurosport1-hls-live-ssl.eurosport.com/eurosport1/1/hls/live_2328.m3u8",
                category = "sports"
            ),
            Channel(
                id = "canal_plus",
                name = "Canal+",
                description = "Chaîne premium française",
                logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1a/Canal%2B_logo_2013.svg/200px-Canal%2B_logo_2013.svg.png",
                streamUrl = "https://canalplus-hls-live-ssl.canal-plus.com/canalplus/1/hls/live_2328.m3u8",
                category = "movies"
            )
        )
        
        return ChannelsResponse(
            categories = categories,
            channels = channels,
            lastUpdated = "2024-01-15T10:00:00Z",
            version = "1.0"
        )
    }
    
    suspend fun getChannelsByCategory(categoryId: String): Result<List<Channel>> {
        return try {
            val channelsResult = getChannels()
            if (channelsResult.isSuccess) {
                val allChannels = channelsResult.getOrNull()?.channels ?: emptyList()
                val filteredChannels = if (categoryId == "all") {
                    allChannels
                } else {
                    allChannels.filter { it.category == categoryId }
                }
                Result.success(filteredChannels)
            } else {
                channelsResult.map { emptyList<Channel>() }
            }
        } catch (e: Exception) {
            Log.e(tag, "Error filtering channels by category: $categoryId", e)
            Result.failure(e)
        }
    }
}