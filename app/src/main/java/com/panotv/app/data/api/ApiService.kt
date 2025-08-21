package com.panotv.app.data.api

import com.panotv.app.data.model.ApiResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    
    @GET("api/v1/channels")
    suspend fun getChannels(
        @Query("version") version: String = "1.0"
    ): ApiResponse
    
    @GET("api/v1/channels/category")
    suspend fun getChannelsByCategory(
        @Query("category") category: String,
        @Query("version") version: String = "1.0"
    ): ApiResponse
    
    @GET("api/v1/channels/search")
    suspend fun searchChannels(
        @Query("query") query: String,
        @Query("version") version: String = "1.0"
    ): ApiResponse
    
    @GET("api/v1/channels/featured")
    suspend fun getFeaturedChannels(
        @Query("version") version: String = "1.0"
    ): ApiResponse
    
    @GET("api/v1/channels/popular")
    suspend fun getPopularChannels(
        @Query("limit") limit: Int = 20,
        @Query("version") version: String = "1.0"
    ): ApiResponse
}