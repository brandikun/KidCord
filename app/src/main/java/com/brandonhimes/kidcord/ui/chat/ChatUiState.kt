package com.brandonhimes.kidcord.ui.chat

import com.brandonhimes.kidcord.domain.model.ChatMessage

sealed interface ChatUiState {
    data object Loading : ChatUiState
    data class Success(val messages: List<ChatMessage>) : ChatUiState
    data class Error(val message: String) : ChatUiState
}
