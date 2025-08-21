package com.panotv.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "channels")
data class Channel(
    @PrimaryKey
    val id: String,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("logo")
    val logoUrl: String,
    
    @SerializedName("stream_url")
    val streamUrl: String,
    
    @SerializedName("category")
    val category: String,
    
    @SerializedName("description")
    val description: String? = null,
    
    @SerializedName("language")
    val language: String? = null,
    
    @SerializedName("country")
    val country: String? = null,
    
    @SerializedName("is_hd")
    val isHd: Boolean = false,
    
    @SerializedName("is_live")
    val isLive: Boolean = true,
    
    @SerializedName("epg_id")
    val epgId: String? = null,
    
    @SerializedName("tags")
    val tags: List<String> = emptyList(),
    
    // Local properties
    var isFavorite: Boolean = false,
    var lastWatched: Long = 0L,
    var watchCount: Int = 0
) {
    fun getDisplayName(): String {
        return if (isHd) "$name HD" else name
    }
    
    fun getCategoryDisplayName(): String {
        return when (category.lowercase()) {
            "sports" -> "Sports"
            "news" -> "Actualités"
            "movies" -> "Films"
            "series" -> "Séries"
            "kids" -> "Enfants"
            "music" -> "Musique"
            "entertainment" -> "Divertissement"
            "documentary" -> "Documentaires"
            else -> category
        }
    }
}