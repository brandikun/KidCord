package com.brandonhimes.kidcord.domain.usecase

import com.brandonhimes.kidcord.data.SecurityRepository
import com.brandonhimes.kidcord.data.toDomainModel
import com.brandonhimes.kidcord.domain.model.DiscordConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetDiscordConfigUseCase
    @Inject
    constructor(
        private val securityRepository: SecurityRepository,
    ) {
        operator fun invoke(): Flow<DiscordConfig> = securityRepository.credentials.map { it.toDomainModel() }
    }
