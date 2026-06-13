package com.brandonhimes.kidcord.data

import com.brandonhimes.kidcord.domain.model.DiscordConfig
import dev.kord.common.entity.Snowflake

fun Credentials.toDomainModel(): DiscordConfig {
    val webhookParts = webhookUrl.removeSuffix("/").split("/")
    val webhookId = if (webhookParts.size >= 2) Snowflake(webhookParts[webhookParts.size - 2]) else null
    val webhookToken = if (webhookParts.size >= 1) webhookParts.last() else null

    return DiscordConfig(
        botToken = botToken,
        channelId = channelId.takeIf { it.isNotBlank() }?.let { Snowflake(it) },
        webhookId = webhookId,
        webhookToken = webhookToken,
        isValid = isValid,
    )
}
