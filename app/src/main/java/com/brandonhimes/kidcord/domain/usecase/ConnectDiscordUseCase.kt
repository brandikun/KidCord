package com.brandonhimes.kidcord.domain.usecase

import com.brandonhimes.kidcord.data.KordManager
import com.brandonhimes.kidcord.data.SecurityRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ConnectDiscordUseCase
    @Inject
    constructor(
        private val securityRepository: SecurityRepository,
        private val kordManager: KordManager,
    ) {
        suspend operator fun invoke() {
            val credentials = securityRepository.credentials.first()
            if (credentials.isValid) {
                kordManager.initAndLogin(credentials.botToken)
            }
        }
    }
