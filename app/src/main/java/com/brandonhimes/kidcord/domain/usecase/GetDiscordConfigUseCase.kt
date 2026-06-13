package com.brandonhimes.kidcord.domain.usecase

import com.brandonhimes.kidcord.data.SecurityRepository
import com.brandonhimes.kidcord.domain.model.DiscordConfig
import dev.kord.common.entity.Snowflake
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetDiscordConfigUseCase @Inject constructor(
    private val securityRepository: SecurityRepository
) {
    operator fun invoke(): Flow<DiscordConfig> = securityRepository.credentials.map { creds ->
        if (!creds.isValid) {
            return@map DiscordConfig("", Snowflake(0uL), null, null, false)
        }

        val webhookParts = creds.webhookUrl.removeSuffix("/").split("/")
        val webhookId = if (webhookParts.size >= 2) Snowflake(webhookParts[webhookParts.size - 2]) else null
        val webhookToken = if (webhookParts.size >= 1) webhookParts.last() else null

        DiscordConfig(
            botToken = creds.botToken,
            channelId = Snowflake(creds.channelId),
            webhookId = webhookId,
            webhookToken = webhookToken,
            isValid = true
        )
    }

    suspend fun getCurrent(): DiscordConfig = invoke().first()
}
