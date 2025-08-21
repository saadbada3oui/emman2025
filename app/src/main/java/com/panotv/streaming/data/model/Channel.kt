package com.panotv.streaming.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Channel(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("logo_url")
    val logoUrl: String,
    
    @SerializedName("stream_url")
    val streamUrl: String,
    
    @SerializedName("category")
    val category: String,
    
    @SerializedName("language")
    val language: String = "fr",
    
    @SerializedName("is_live")
    val isLive: Boolean = true,
    
    @SerializedName("quality")
    val quality: String = "HD",
    
    @SerializedName("country")
    val country: String = "France"
) : Parcelable

@Parcelize
data class Category(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("icon_url")
    val iconUrl: String? = null,
    
    @SerializedName("color")
    val color: String? = null
) : Parcelable

data class ChannelsResponse(
    @SerializedName("categories")
    val categories: List<Category>,
    
    @SerializedName("channels")
    val channels: List<Channel>,
    
    @SerializedName("last_updated")
    val lastUpdated: String,
    
    @SerializedName("version")
    val version: String = "1.0"
)