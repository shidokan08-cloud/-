package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class ChannelRepository(
    private val channelDao: ChannelDao,
    private val context: Context
) {
    val categories: Flow<List<Category>> = channelDao.getAllCategories()
    val satellites: Flow<List<Satellite>> = channelDao.getAllSatellites()
    val favoriteChannels: Flow<List<Channel>> = channelDao.getFavoriteChannels()
    val favoriteFrequencies: Flow<List<FrequencyWithSatellite>> = channelDao.getFavoriteFrequencies()
    val allChannels: Flow<List<Channel>> = channelDao.getAllChannels()

    suspend fun trySeedDatabase() {
        withContext(Dispatchers.IO) {
            try {
                DatabaseSeed.seedDatabase(channelDao)
            } catch (e: Exception) {
                Log.e("ChannelRepository", "Failed to seed database: ${e.message}", e)
            }
        }
    }

    fun getChannelsByCategory(categoryId: Int): Flow<List<Channel>> {
        return channelDao.getChannelsByCategory(categoryId)
    }

    fun searchChannels(query: String): Flow<List<Channel>> {
        val wildcardQuery = "%$query%"
        return channelDao.searchChannels(wildcardQuery)
    }

    fun getFrequenciesForChannel(channelId: Int): Flow<List<FrequencyWithSatellite>> {
        return channelDao.getFrequenciesForChannel(channelId)
    }

    suspend fun insertChannel(channel: Channel): Long = withContext(Dispatchers.IO) {
        channelDao.insertChannel(channel)
    }

    suspend fun insertFrequency(frequency: Frequency) = withContext(Dispatchers.IO) {
        channelDao.insertFrequency(frequency)
    }

    suspend fun toggleFavorite(channel: Channel) = withContext(Dispatchers.IO) {
        val updatedChannel = channel.copy(isFavorite = !channel.isFavorite)
        channelDao.updateChannel(updatedChannel)
    }

    suspend fun toggleFrequencyFavorite(frequencyId: Int) = withContext(Dispatchers.IO) {
        val freq = channelDao.getFrequencyById(frequencyId)
        if (freq != null) {
            channelDao.setFrequencyFavorite(frequencyId, !freq.isFavorite)
        }
    }

    suspend fun deleteChannel(channel: Channel) = withContext(Dispatchers.IO) {
        if (channel.isCustom) {
            // Can be implemented if needed
        }
    }
}
