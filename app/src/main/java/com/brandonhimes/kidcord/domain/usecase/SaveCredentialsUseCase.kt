package com.brandonhimes.kidcord.domain.usecase

import com.brandonhimes.kidcord.data.Credentials
import com.brandonhimes.kidcord.data.SecurityRepository
import javax.inject.Inject

class SaveCredentialsUseCase
    @Inject
    constructor(
        private val securityRepository: SecurityRepository,
    ) {
        suspend operator fun invoke(credentials: Credentials) {
            securityRepository.saveCredentials(credentials)
        }
    }
