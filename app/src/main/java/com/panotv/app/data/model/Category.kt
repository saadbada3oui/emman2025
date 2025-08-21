package com.panotv.app.data.model

import com.google.gson.annotations.SerializedName

data class Category(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("display_name")
    val displayName: String,
    
    @SerializedName("icon")
    val iconUrl: String? = null,
    
    @SerializedName("color")
    val color: String? = null,
    
    @SerializedName("description")
    val description: String? = null,
    
    @SerializedName("channel_count")
    val channelCount: Int = 0
) {
    fun getLocalizedDisplayName(): String {
        return when (name.lowercase()) {
            "sports" -> "Sports"
            "news" -> "Actualités"
            "movies" -> "Films"
            "series" -> "Séries"
            "kids" -> "Enfants"
            "music" -> "Musique"
            "entertainment" -> "Divertissement"
            "documentary" -> "Documentaires"
            else -> displayName.ifEmpty { name }
        }
    }
}