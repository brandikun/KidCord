package com.brandonhimes.kidcord.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brandonhimes.kidcord.data.SecurityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val securityRepository: SecurityRepository
) : ViewModel() {

    private val _navigationEvent = MutableSharedFlow<SplashNavigation>(extraBufferCapacity = 1)
    val navigationEvent: SharedFlow<SplashNavigation> = _navigationEvent.asSharedFlow()

    init {
        checkCredentials()
    }

    private fun checkCredentials() {
        viewModelScope.launch {
            val credentials = securityRepository.credentials.first()
            if (credentials.isValid) {
                _navigationEvent.emit(SplashNavigation.ToChat)
            } else {
                _navigationEvent.emit(SplashNavigation.ToSetup)
            }
        }
    }
}

sealed interface SplashNavigation {
    data object ToSetup : SplashNavigation
    data object ToChat : SplashNavigation
}
