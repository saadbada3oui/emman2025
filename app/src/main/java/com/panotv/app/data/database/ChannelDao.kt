package com.panotv.app.data.database

import androidx.room.*
import com.panotv.app.data.model.Channel
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {
    
    @Query("SELECT * FROM channels ORDER BY name ASC")
    fun getAllChannels(): Flow<List<Channel>>
    
    @Query("SELECT * FROM channels WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteChannels(): Flow<List<Channel>>
    
    @Query("SELECT * FROM channels WHERE category = :category ORDER BY name ASC")
    fun getChannelsByCategory(category: String): Flow<List<Channel>>
    
    @Query("SELECT * FROM channels WHERE lastWatched > 0 ORDER BY lastWatched DESC LIMIT :limit")
    fun getRecentChannels(limit: Int = 10): Flow<List<Channel>>
    
    @Query("SELECT * FROM channels WHERE watchCount > 0 ORDER BY watchCount DESC LIMIT :limit")
    fun getPopularChannels(limit: Int = 20): Flow<List<Channel>>
    
    @Query("SELECT * FROM channels WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchChannels(query: String): Flow<List<Channel>>
    
    @Query("SELECT * FROM channels WHERE id = :channelId")
    suspend fun getChannelById(channelId: String): Channel?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannel(channel: Channel)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<Channel>)
    
    @Update
    suspend fun updateChannel(channel: Channel)
    
    @Query("UPDATE channels SET isFavorite = :isFavorite WHERE id = :channelId")
    suspend fun updateFavoriteStatus(channelId: String, isFavorite: Boolean)
    
    @Query("UPDATE channels SET lastWatched = :timestamp WHERE id = :channelId")
    suspend fun updateLastWatched(channelId: String, timestamp: Long)
    
    @Query("UPDATE channels SET watchCount = watchCount + 1 WHERE id = :channelId")
    suspend fun incrementWatchCount(channelId: String)
    
    @Delete
    suspend fun deleteChannel(channel: Channel)
    
    @Query("DELETE FROM channels")
    suspend fun deleteAllChannels()
    
    @Query("SELECT COUNT(*) FROM channels")
    suspend fun getChannelCount(): Int
    
    @Query("SELECT COUNT(*) FROM channels WHERE isFavorite = 1")
    suspend fun getFavoriteCount(): Int
}