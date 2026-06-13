package com.brandonhimes.kidcord.data

import kotlinx.serialization.Serializable

@Serializable
data class Credentials(
    val botToken: String = "",
    val webhookUrl: String = "",
    val channelId: String = ""
) {
    val isValid: Boolean get() = botToken.isNotBlank() && webhookUrl.isNotBlank() && channelId.isNotBlank()
}
