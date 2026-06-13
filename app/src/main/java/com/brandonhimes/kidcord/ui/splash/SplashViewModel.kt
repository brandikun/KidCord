package com.brandonhimes.kidcord.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brandonhimes.kidcord.domain.usecase.GetDiscordConfigUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SplashViewModel
    @Inject
    constructor(
        getDiscordConfigUseCase: GetDiscordConfigUseCase,
    ) : ViewModel() {
        val navigationState: StateFlow<SplashNavigation?> =
            getDiscordConfigUseCase()
                .map { if (it.isValid) SplashNavigation.ToChat else SplashNavigation.ToSetup }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    }

sealed interface SplashNavigation {
    data object ToSetup : SplashNavigation

    data object ToChat : SplashNavigation
}
