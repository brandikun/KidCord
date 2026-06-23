package com.brandonhimes.kidcord.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val aead: Aead,
    ) {
        internal var dataStoreFile: File =
            File(context.filesDir, "datastore/$DATASTORE_FILE_NAME")

        private val credentialsDataStore: DataStore<Credentials> by lazy {
            DataStoreFactory.create(
                serializer =
                    AeadSerializer(
                        aead = aead,
                        wrappedSerializer = JsonSerializer(
                            Credentials.serializer(),
                            Credentials(
                                botToken = "",
                                webhookUrl = "",
                                channelId = "",
                                displayName = ""
                            )
                        ),
                        associatedData = ASSOCIATED_DATA.encodeToByteArray(),
                    ),
                scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
                produceFile = { dataStoreFile },
            )
        }

        val credentials: Flow<Credentials> = credentialsDataStore.data

        suspend fun saveCredentials(credentials: Credentials) {
            credentialsDataStore.updateData { credentials }
        }

        companion object {
            private const val DATASTORE_FILE_NAME = "credentials.bin"
            private const val ASSOCIATED_DATA = "kidcord_credentials"
        }
    }
