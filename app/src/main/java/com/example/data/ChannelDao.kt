package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {
    @Query("SELECT * FROM categories ORDER BY id ASC")
    fun getAllCategories(): Flow<List<Category>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category)

    @Query("SELECT * FROM satellites ORDER BY name ASC")
    fun getAllSatellites(): Flow<List<Satellite>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSatellite(satellite: Satellite)

    @Query("SELECT * FROM channels ORDER BY nameAr ASC")
    fun getAllChannels(): Flow<List<Channel>>

    @Query("SELECT * FROM channels WHERE isFavorite = 1")
    fun getFavoriteChannels(): Flow<List<Channel>>

    @Query("SELECT * FROM channels WHERE categoryId = :categoryId")
    fun getChannelsByCategory(categoryId: Int): Flow<List<Channel>>

    @Query("SELECT * FROM channels WHERE nameAr LIKE :query OR nameEn LIKE :query OR countryAr LIKE :query OR countryEn LIKE :query")
    fun searchChannels(query: String): Flow<List<Channel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannel(channel: Channel): Long

    @Update
    suspend fun updateChannel(channel: Channel)

    @Query("UPDATE channels SET isFavorite = :isFavorite WHERE id = :channelId")
    suspend fun setChannelFavorite(channelId: Int, isFavorite: Boolean)

    @Query("SELECT f.id, f.channelId, f.satelliteId, s.name as satelliteValue, c.nameAr as channelNameAr, c.logoUrl as channelLogoUrl, f.frequencyValue, f.polarization, f.symbolRate, f.fec, f.quality, f.encryption, f.isFavorite as isFavorite FROM frequencies f INNER JOIN satellites s ON f.satelliteId = s.id INNER JOIN channels c ON f.channelId = c.id WHERE f.channelId = :channelId")
    fun getFrequenciesForChannel(channelId: Int): Flow<List<FrequencyWithSatellite>>

    @Query("SELECT f.id, f.channelId, f.satelliteId, s.name as satelliteValue, c.nameAr as channelNameAr, c.logoUrl as channelLogoUrl, f.frequencyValue, f.polarization, f.symbolRate, f.fec, f.quality, f.encryption, f.isFavorite as isFavorite FROM frequencies f INNER JOIN satellites s ON f.satelliteId = s.id INNER JOIN channels c ON f.channelId = c.id WHERE f.isFavorite = 1")
    fun getFavoriteFrequencies(): Flow<List<FrequencyWithSatellite>>

    @Query("UPDATE frequencies SET isFavorite = :isFavorite WHERE id = :frequencyId")
    suspend fun setFrequencyFavorite(frequencyId: Int, isFavorite: Boolean)

    @Query("SELECT * FROM frequencies WHERE id = :frequencyId")
    suspend fun getFrequencyById(frequencyId: Int): Frequency?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFrequency(frequency: Frequency)

    @Query("SELECT COUNT(*) FROM channels")
    suspend fun getChannelsCount(): Int
}
