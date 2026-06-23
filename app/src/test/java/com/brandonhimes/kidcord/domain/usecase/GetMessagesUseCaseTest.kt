package com.brandonhimes.kidcord.domain.usecase

import com.brandonhimes.kidcord.data.ConnectionStatus
import com.brandonhimes.kidcord.data.DiscordRepository
import com.brandonhimes.kidcord.domain.model.DiscordConfig
import dev.kord.common.entity.Snowflake
import dev.kord.core.entity.Message
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Instant

class GetMessagesUseCaseTest {

    private val repository: DiscordRepository = mockk()
    private val getDiscordConfigUseCase: GetDiscordConfigUseCase = mockk()
    private val useCase = GetMessagesUseCase(repository, getDiscordConfigUseCase)

    @Test
    fun `invoke should emit history then incoming messages`() = runTest {
        // Given
        val now = Instant.fromEpochMilliseconds(System.currentTimeMillis())
        val config = DiscordConfig("token", Snowflake(1L), Snowflake(2L), "token", "KidName", true)
        val historyMessage = mockk<Message> {
            every { id } returns Snowflake(10L)
            every { content } returns "History"
            every { author } returns null // Simulate missing author for sent message
            every { timestamp } returns now
            every { attachments } returns emptySet()
            every { webhookId } returns Snowflake(2L) // Matches config.webhookId
        }
        val incomingMessage = mockk<Message> {
            every { id } returns Snowflake(11L)
            every { content } returns "Incoming"
            every { author } returns mockk { every { username } returns "OtherUser" }
            every { timestamp } returns now
            every { attachments } returns emptySet()
            every { webhookId } returns null
        }

        every { repository.connectionStatus } returns flowOf(ConnectionStatus.Connected)
        every { getDiscordConfigUseCase() } returns flowOf(config)
        coEvery { repository.fetchHistory(config, 50) } returns listOf(historyMessage)
        every { repository.incomingMessages } returns flowOf(incomingMessage)
        every { repository.isSentByMe(config, historyMessage) } returns true
        every { repository.isSentByMe(config, incomingMessage) } returns false

        // When
        val result = useCase().take(2).toList()

        // Then
        assertEquals(2, result.size)
        assertEquals("KidName", result[0][0].authorName) // Verified persisted name is used
        assertEquals("OtherUser", result[1][0].authorName)
    }
}
