package com.brandonhimes.kidcord.domain.model

import dev.kord.common.entity.Snowflake
import kotlinx.datetime.Instant

data class ChatMessage(
    val id: Snowflake,
    val content: String,
    val authorName: String,
    val isSentByMe: Boolean,
    val timestamp: Instant,
    val attachments: List<String> = emptyList()
)
