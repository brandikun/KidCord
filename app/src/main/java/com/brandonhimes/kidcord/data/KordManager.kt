package com.brandonhimes.kidcord.data

import android.content.Context
import com.brandonhimes.kidcord.R
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.kord.core.Kord
import dev.kord.gateway.Intent
import dev.kord.gateway.PrivilegedIntent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KordManager
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private val managerScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

        private var _kord: Kord? = null
        val kord: Kord? get() = _kord

        private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Disconnected)
        val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

        suspend fun initAndLogin(token: String) {
            if (_kord != null && _connectionStatus.value == ConnectionStatus.Connected) return

            try {
                _connectionStatus.value = ConnectionStatus.Connecting
                val newKord = Kord(token)
                _kord = newKord

                managerScope.launch {
                    try {
                        newKord.login {
                            @OptIn(PrivilegedIntent::class)
                            intents += Intent.MessageContent
                        }
                        _connectionStatus.value = ConnectionStatus.Connected
                    } catch (e: Exception) {
                        _connectionStatus.value =
                            ConnectionStatus.Error(
                                e.message ?: context.getString(R.string.error_initialization_failed),
                            )
                        _kord = null
                    }
                }
            } catch (e: Exception) {
                _connectionStatus.value =
                    ConnectionStatus.Error(
                        e.message ?: context.getString(R.string.error_initialization_failed),
                    )
            }
        }

        suspend fun logout() {
            _kord?.logout()
            _kord = null
            _connectionStatus.value = ConnectionStatus.Disconnected
        }
    }
