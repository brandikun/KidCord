package com.brandonhimes.kidcord.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreBuilder
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val aead: Aead
) {
    private val credentialsDataStore: DataStore<Credentials> by lazy {
        DataStoreBuilder(
            serializer = AeadSerializer(
                aead = aead,
                delegate = JsonSerializer(Credentials.serializer(), Credentials()),
                associatedData = "kidcord_credentials".encodeToByteArray()
            ),
            fileName = "credentials.bin"
        ).build()
    }

    val credentials: Flow<Credentials> = credentialsDataStore.data

    suspend fun saveCredentials(credentials: Credentials) {
        credentialsDataStore.updateData { credentials }
    }
}
