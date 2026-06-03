package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class ChannelViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = ChannelRepository(database.channelDao(), application)

    // Reactive StateFlows
    val categories = repository.categories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val satellites = repository.satellites.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteChannels = repository.favoriteChannels.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteFrequencies = repository.favoriteFrequencies.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Int?>(1) // Default to News
    val selectedCategoryId: StateFlow<Int?> = _selectedCategoryId.asStateFlow()

    // Active Channels flowing according to selected category and search
    val channelsList: StateFlow<List<Channel>> = combine(
        repository.allChannels,
        _selectedCategoryId,
        _searchQuery
    ) { all, categoryId, query ->
        var list = all
        if (categoryId != null) {
            list = list.filter { it.categoryId == categoryId }
        }
        if (query.isNotEmpty()) {
            list = list.filter {
                it.nameAr.contains(query, ignoreCase = true) ||
                it.nameEn.contains(query, ignoreCase = true) ||
                it.countryAr.contains(query, ignoreCase = true) ||
                it.countryEn.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Frequency state for the selected channel
    private val _selectedChannel = MutableStateFlow<Channel?>(null)
    val selectedChannel: StateFlow<Channel?> = _selectedChannel.asStateFlow()

    val currentChannelFrequencies: StateFlow<List<FrequencyWithSatellite>> = _selectedChannel
        .flatMapLatest { channel ->
            if (channel != null) {
                repository.getFrequenciesForChannel(channel.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ExoPlayer state
    private val _activeStreamUrl = MutableStateFlow<String?>(null)
    val activeStreamUrl: StateFlow<String?> = _activeStreamUrl.asStateFlow()

    // Chat with Gemini States
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "مرحباً بك في مساعد القنوات الذكي! يمكنك أن تسألني عن أي تردد، أو كيفية ضبط طبق الدش، أو قنوات الأطفال المفضلة لديك.",
                isUser = false
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    init {
        viewModelScope.launch {
            repository.trySeedDatabase()
        }
    }

    fun selectCategory(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectChannel(channel: Channel?) {
        _selectedChannel.value = channel
        if (channel != null && channel.streamUrl.isNotEmpty()) {
            _activeStreamUrl.value = channel.streamUrl
        } else if (channel == null) {
            _activeStreamUrl.value = null
        }
    }

    fun stopStream() {
        _activeStreamUrl.value = null
    }

    fun toggleFavorite(channel: Channel) {
        viewModelScope.launch {
            repository.toggleFavorite(channel)
            // If the currently selected channel was modified, sync it too
            if (_selectedChannel.value?.id == channel.id) {
                _selectedChannel.value = channel.copy(isFavorite = !channel.isFavorite)
            }
        }
    }

    fun toggleFrequencyFavorite(frequencyId: Int) {
        viewModelScope.launch {
            repository.toggleFrequencyFavorite(frequencyId)
        }
    }

    fun sendMessageToAI(text: String) {
        if (text.trim().isEmpty()) return
        
        val userMsg = ChatMessage(text = text, isUser = true)
        _chatMessages.value = _chatMessages.value + userMsg
        _chatLoading.value = true

        viewModelScope.launch {
            val response = GeminiAssistant.chatWithGemini(text)
            val assistantMsg = ChatMessage(text = response, isUser = false)
            _chatMessages.value = _chatMessages.value + assistantMsg
            _chatLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                text = "تم مسح الدردشة بنجاح. كيف يمكنني مساعدتك في الترددات والقنوات اليوم؟",
                isUser = false
            )
        )
    }
}
