package com.brandonhimes.kidcord.data

import kotlinx.serialization.Serializable

@Serializable
data class Credentials(
    val botToken: String,
    val webhookUrl: String,
    val channelId: String,
    val displayName: String = ""
) {
    val isValid: Boolean get() = botToken.isNotBlank() &&
        webhookUrl.isNotBlank() &&
        channelId.isNotBlank() &&
        displayName.isNotBlank()
}

sealed class ConnectionStatus {
    data object Disconnected : ConnectionStatus()
    data object Connecting : ConnectionStatus()
    data object Connected : ConnectionStatus()
    data class Error(val message: String) : ConnectionStatus()
}
