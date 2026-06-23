package com.brandonhimes.kidcord.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brandonhimes.kidcord.data.ConnectionStatus
import com.brandonhimes.kidcord.domain.model.ChatMessage
import com.brandonhimes.kidcord.domain.usecase.ConnectDiscordUseCase
import com.brandonhimes.kidcord.domain.usecase.GetMessagesUseCase
import com.brandonhimes.kidcord.domain.usecase.ObserveConnectionUseCase
import com.brandonhimes.kidcord.domain.usecase.SendMessageUseCase
import com.brandonhimes.kidcord.domain.usecase.GetDiscordConfigUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val connectDiscordUseCase: ConnectDiscordUseCase,
    private val getMessagesUseCase: GetMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val getDiscordConfigUseCase: GetDiscordConfigUseCase,
    observeConnectionUseCase: ObserveConnectionUseCase,
) : ViewModel() {

    val connectionStatus: StateFlow<ConnectionStatus> = observeConnectionUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConnectionStatus.Disconnected)

    val uiState: StateFlow<ChatUiState> = getMessagesUseCase()
        .scan<List<ChatMessage>, ChatUiState>(ChatUiState.Success(emptyList())) { acc, newMessages ->
            val currentList = (acc as? ChatUiState.Success)?.messages ?: emptyList()
            val combined = (currentList + newMessages).distinctBy { it.id }
            ChatUiState.Success(combined)
        }
        .onStart { emit(ChatUiState.Loading) }
        .catch { emit(ChatUiState.Error(it.message ?: "Unknown Error")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChatUiState.Loading)

    init {
        viewModelScope.launch {
            connectDiscordUseCase()
        }
    }

    fun sendMessage(content: String) {
        if (content.isBlank()) return
        
        viewModelScope.launch {
            val config = getDiscordConfigUseCase().first()
            val displayName = config.displayName.ifBlank { "Kid" }
            sendMessageUseCase(content, displayName)
        }
    }
}
