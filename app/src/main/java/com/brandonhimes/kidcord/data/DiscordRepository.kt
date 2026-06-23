package com.brandonhimes.kidcord.data

import android.util.Log
import com.brandonhimes.kidcord.domain.model.DiscordConfig
import dev.kord.core.behavior.channel.MessageChannelBehavior
import dev.kord.core.entity.Message
import dev.kord.core.event.message.MessageCreateEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import javax.inject.Inject
import javax.inject.Singleton

interface DiscordRepository {
    val connectionStatus: Flow<ConnectionStatus>
    val incomingMessages: Flow<Message>

    suspend fun fetchHistory(
        config: DiscordConfig,
        limit: Int = 50,
    ): List<Message>

    suspend fun sendMessage(
        config: DiscordConfig,
        content: String,
        username: String,
    )

    fun isSentByMe(
        config: DiscordConfig,
        message: Message,
    ): Boolean
}

@Singleton
class DiscordRepositoryImpl
    @Inject
    constructor(
        private val kordManager: KordManager,
    ) : DiscordRepository {
        override val connectionStatus: Flow<ConnectionStatus> = kordManager.connectionStatus

        @OptIn(ExperimentalCoroutinesApi::class)
        override val incomingMessages: Flow<Message> =
            kordManager.connectionStatus
                .flatMapLatest { status ->
                    val kord = kordManager.kord
                    if (status is ConnectionStatus.Connected && kord != null) {
                        kord.events
                            .filterIsInstance<MessageCreateEvent>()
                            .map { it.message }
                    } else {
                        emptyFlow()
                    }
                }

        override suspend fun fetchHistory(
            config: DiscordConfig,
            limit: Int,
        ): List<Message> {
            val activeKord = kordManager.kord ?: return emptyList()
            val channelId = config.channelId ?: return emptyList()

            return try {
                Log.d("DiscordRepository", "Fetching history for channel: $channelId")
                val channel = MessageChannelBehavior(channelId, activeKord)
                val messages = channel.messages
                    .take(limit)
                    .toList()
                    .reversed()
                Log.d("DiscordRepository", "Fetched ${messages.size} messages")
                messages
            } catch (e: Exception) {
                Log.e("DiscordRepository", "Error fetching history: ${e.message}", e)
                emptyList()
            }
        }

        override suspend fun sendMessage(
            config: DiscordConfig,
            content: String,
            username: String,
        ) {
            val activeKord = kordManager.kord ?: return
            val webhookId = config.webhookId ?: return
            val webhookToken = config.webhookToken ?: return

            try {
                activeKord.rest.webhook.executeWebhook(webhookId, webhookToken) {
                    this.content = content
                    this.username = username
                }
            } catch (e: Exception) {
                // Log error
            }
        }

        override fun isSentByMe(
            config: DiscordConfig,
            message: Message,
        ): Boolean {
            val myWebhookId = config.webhookId ?: return false
            return message.webhookId == myWebhookId
        }
    }
