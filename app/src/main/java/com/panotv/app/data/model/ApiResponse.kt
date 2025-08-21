package com.panotv.app.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("message")
    val message: String? = null,
    
    @SerializedName("data")
    val data: AppData? = null,
    
    @SerializedName("version")
    val version: String? = null,
    
    @SerializedName("last_updated")
    val lastUpdated: String? = null
)

data class AppData(
    @SerializedName("categories")
    val categories: List<Category> = emptyList(),
    
    @SerializedName("channels")
    val channels: List<Channel> = emptyList(),
    
    @SerializedName("featured_channels")
    val featuredChannels: List<Channel> = emptyList(),
    
    @SerializedName("popular_channels")
    val popularChannels: List<Channel> = emptyList(),
    
    @SerializedName("recent_channels")
    val recentChannels: List<Channel> = emptyList()
)

data class ChannelsByCategory(
    val category: Category,
    val channels: List<Channel>
)