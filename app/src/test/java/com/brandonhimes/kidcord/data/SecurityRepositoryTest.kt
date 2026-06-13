package com.brandonhimes.kidcord.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadConfig
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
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

    private fun createAead(): Aead {
        return KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))
            .getPrimitive(Aead::class.java)
    }

    @Test
    fun `save and read credentials successfully`() = runTest {
        val aead = createAead()
        val repository = SecurityRepository(context, aead)
        
        // Override the file location to use the temporary folder
        val testFile = File(tempFolder.root, "test_credentials.bin")
        // We need to inject the file location or use a test-specific factory
        // For this test, we'll use a modified SecurityRepository that allows setting the file
    }
}
