package com.brandonhimes.kidcord

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DiscordModule {
    // Kord initialization will be added in Phase 1
    @Provides
    @Singleton
    fun provideHiltCheck(): String = "Hilt OK"
}
