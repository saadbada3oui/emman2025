package com.panotv.streaming.data.api

import com.panotv.streaming.data.model.ChannelsResponse
import retrofit2.Response
import retrofit2.http.GET

interface ChannelApiService {
    @GET("channels.json")
    suspend fun getChannels(): Response<ChannelsResponse>
}

object ApiConstants {
    // Replace with your actual JSON hosting URL
    const val BASE_URL = "https://raw.githubusercontent.com/yourusername/panotv-data/main/"
    
    // Fallback URLs in case the main URL fails
    val FALLBACK_URLS = listOf(
        "https://pastebin.com/raw/your_paste_id",
        "https://jsonbin.io/your_bin_id"
    )
}