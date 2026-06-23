package com.brandonhimes.kidcord.data

import com.brandonhimes.kidcord.domain.model.ChatMessage
import com.brandonhimes.kidcord.domain.model.DiscordConfig
import dev.kord.common.entity.Snowflake
import dev.kord.core.entity.Message

fun Credentials.toDomainModel(): DiscordConfig {
    val webhookParts = webhookUrl.removeSuffix("/").split("/")
    val webhookId = if (webhookParts.size >= 2) Snowflake(webhookParts[webhookParts.size - 2]) else null
    val webhookToken = if (webhookParts.size >= 1) webhookParts.last() else null

    return DiscordConfig(
        botToken = botToken,
        channelId = channelId.takeIf { it.isNotBlank() }?.let { Snowflake(it) },
        webhookId = webhookId,
        webhookToken = webhookToken,
        displayName = displayName,
        isValid = isValid,
    )
}

fun Message.toDomain(isSentByMe: Boolean, myDisplayName: String = "Me"): ChatMessage {
    return ChatMessage(
        id = id,
        content = content,
        authorName = if (isSentByMe) myDisplayName else (author?.username ?: "Unknown"),
        isSentByMe = isSentByMe,
        timestamp = timestamp,
        attachments = attachments.map { it.url }
    )
}
