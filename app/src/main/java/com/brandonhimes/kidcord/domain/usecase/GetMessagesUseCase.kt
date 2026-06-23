package com.brandonhimes.kidcord.domain.usecase

import com.brandonhimes.kidcord.data.ConnectionStatus
import com.brandonhimes.kidcord.data.DiscordRepository
import com.brandonhimes.kidcord.data.toDomain
import com.brandonhimes.kidcord.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetMessagesUseCase @Inject constructor(
    private val repository: DiscordRepository,
    private val getDiscordConfigUseCase: GetDiscordConfigUseCase,
) {
    operator fun invoke(): Flow<List<ChatMessage>> = flow {
        // Wait for connection to be stable
        repository.connectionStatus.first { it is ConnectionStatus.Connected }

        val config = getDiscordConfigUseCase().first()
        
        // Emit history first
        val history = repository.fetchHistory(config, limit = 50)
            .map { it.toDomain(repository.isSentByMe(config, it), config.displayName) }
        emit(history)

        // Then collect real-time messages and emit them as single-item lists
        // Note: The ViewModel will use scan() to accumulate these.
        repository.incomingMessages.collect { message ->
            emit(listOf(message.toDomain(repository.isSentByMe(config, message), config.displayName)))
        }
    }
}
