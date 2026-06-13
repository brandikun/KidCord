package com.brandonhimes.kidcord

import android.content.Context
import com.brandonhimes.kidcord.data.DiscordRepository
import com.brandonhimes.kidcord.data.DiscordRepositoryImpl
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DiscordModule {
    private const val KEYSET_NAME = "kidcord_keyset"
    private const val PREFS_NAME = "kidcord_prefs"
    private const val MASTER_KEY_URI = "android-keystore://kidcord_master_key"

    @Provides
    @Singleton
    fun provideAead(
        @ApplicationContext context: Context,
    ): Aead {
        AeadConfig.register()
        return AndroidKeysetManager
            .Builder()
            .withSharedPref(context, KEYSET_NAME, PREFS_NAME)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    @Provides
    @Singleton
    fun provideDiscordRepository(impl: DiscordRepositoryImpl): DiscordRepository = impl
}
