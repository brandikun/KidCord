package com.brandonhimes.kidcord.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadConfig
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class SecurityRepositoryTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var context: Context

    @Before
    fun setup() {
        AeadConfig.register()
        context = ApplicationProvider.getApplicationContext()
    }

    private fun createAead(): Aead =
        KeysetHandle
            .generateNew(KeyTemplates.get("AES256_GCM"))
            .getPrimitive(Aead::class.java)

    @Test
    fun `save and read credentials successfully`() =
        runTest {
            val aead = createAead()
            val repository =
                SecurityRepository(context, aead).apply {
                    dataStoreFile = File(tempFolder.root, "creds.bin")
                }

            val credentials = Credentials("token123", "webhook456", "channel789")
            repository.saveCredentials(credentials)

            val saved = repository.credentials.first()
            assertEquals(credentials, saved)
        }

    @Test
    fun `data is unreadable with different key`() =
        runTest {
            val file = File(tempFolder.root, "secure.bin")

            // Write with Key A
            val aeadA = createAead()
            val repoA =
                SecurityRepository(context, aeadA).apply {
                    dataStoreFile = file
                }
            repoA.saveCredentials(Credentials(botToken = "secret", webhookUrl = "", channelId = ""))

            // Attempt read with Key B
            val aeadB = createAead()
            val repoB =
                SecurityRepository(context, aeadB).apply {
                    dataStoreFile = file
                }

            try {
                repoB.credentials.first()
                fail("Should have thrown an exception due to decryption failure")
            } catch (e: Exception) {
                // Success: Exception expected when keys don't match
            }
        }
}
