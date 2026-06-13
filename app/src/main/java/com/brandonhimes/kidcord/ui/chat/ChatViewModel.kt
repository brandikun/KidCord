package com.brandonhimes.kidcord.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brandonhimes.kidcord.data.ConnectionStatus
import com.brandonhimes.kidcord.data.DiscordRepository
import com.brandonhimes.kidcord.data.SecurityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val securityRepository: SecurityRepository,
    private val discordRepository: DiscordRepository
) : ViewModel() {

    val connectionStatus: StateFlow<ConnectionStatus> = discordRepository.connectionStatus

    init {
        connectIfValid()
    }

    private fun connectIfValid() {
        viewModelScope.launch {
            val credentials = securityRepository.credentials.first()
            if (credentials.isValid) {
                discordRepository.connect(credentials)
            }
        }
    }
}
