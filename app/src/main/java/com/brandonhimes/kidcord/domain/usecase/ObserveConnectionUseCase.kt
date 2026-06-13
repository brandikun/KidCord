package com.brandonhimes.kidcord.domain.usecase

import com.brandonhimes.kidcord.data.ConnectionStatus
import com.brandonhimes.kidcord.data.DiscordRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveConnectionUseCase
    @Inject
    constructor(
        private val discordRepository: DiscordRepository,
    ) {
        operator fun invoke(): Flow<ConnectionStatus> = discordRepository.connectionStatus
    }
