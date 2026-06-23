package com.brandonhimes.kidcord.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brandonhimes.kidcord.data.Credentials
import com.brandonhimes.kidcord.domain.usecase.SaveCredentialsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetupViewModel
    @Inject
    constructor(
        private val saveCredentialsUseCase: SaveCredentialsUseCase,
    ) : ViewModel() {
        private val _setupComplete = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val setupComplete: SharedFlow<Unit> = _setupComplete.asSharedFlow()

        fun saveCredentials(
            botToken: String,
            webhookUrl: String,
            channelId: String,
            displayName: String,
        ) {
            viewModelScope.launch {
                val credentials =
                    Credentials(
                        botToken = botToken,
                        webhookUrl = webhookUrl,
                        channelId = channelId,
                        displayName = displayName,
                    )
                saveCredentialsUseCase(credentials)
                _setupComplete.emit(Unit)
            }
        }

        fun clearCredentials() {
            viewModelScope.launch {
                saveCredentialsUseCase(
                    Credentials(
                        botToken = "",
                        webhookUrl = "",
                        channelId = "",
                        displayName = ""
                    )
                )
            }
        }
    }
