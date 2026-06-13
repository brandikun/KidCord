package com.brandonhimes.kidcord.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brandonhimes.kidcord.data.ConnectionStatus
import com.brandonhimes.kidcord.domain.usecase.ConnectDiscordUseCase
import com.brandonhimes.kidcord.domain.usecase.ObserveConnectionUseCase
import com.brandonhimes.kidcord.domain.usecase.SendMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val connectDiscordUseCase: ConnectDiscordUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    observeConnectionUseCase: ObserveConnectionUseCase,
) : ViewModel() {

    val connectionStatus: StateFlow<ConnectionStatus> = observeConnectionUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConnectionStatus.Disconnected)

    init {
        // Trigger one-time smoke test message upon successful connection
        connectionStatus
            .filterIsInstance<ConnectionStatus.Connected>()
            .onEach {
                sendMessageUseCase(
                    content = "Smoke Test: Phase 1 Bridge Verified!",
                    username = "KidCord POC"
                )
            }
            .launchIn(viewModelScope)

        viewModelScope.launch {
            connectDiscordUseCase()
        }
    }
}
