package com.brandonhimes.kidcord.domain.model

import dev.kord.common.entity.Snowflake

data class DiscordConfig(
    val botToken: String,
    val channelId: Snowflake?,
    val webhookId: Snowflake?,
    val webhookToken: String?,
    val displayName: String = "",
    val isValid: Boolean,
)
