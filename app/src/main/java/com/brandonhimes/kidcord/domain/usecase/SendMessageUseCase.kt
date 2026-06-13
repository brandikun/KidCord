package com.brandonhimes.kidcord.domain.usecase

import com.brandonhimes.kidcord.data.DiscordRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SendMessageUseCase @Inject constructor(
    private val discordRepository: DiscordRepository,
    private val getDiscordConfigUseCase: GetDiscordConfigUseCase
) {
    suspend operator fun invoke(content: String, username: String) {
        val config = getDiscordConfigUseCase().first()
        if (config.isValid) {
            discordRepository.sendMessage(config, content, username)
        }
    }
}
