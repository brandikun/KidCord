package com.brandonhimes.kidcord.data

import android.content.Context
import android.util.Log
import com.brandonhimes.kidcord.R
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.kord.core.Kord
import dev.kord.core.event.gateway.ReadyEvent
import dev.kord.gateway.Intent
import dev.kord.gateway.PrivilegedIntent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KordManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val managerScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private var _kord: Kord? = null
    val kord: Kord? get() = _kord

    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Disconnected)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    suspend fun initAndLogin(token: String) {
        if (_kord != null && _connectionStatus.value == ConnectionStatus.Connected) {
            Log.d("KordManager", "Already connected, skipping login.")
            return
        }

        try {
            Log.d("KordManager", "Initializing Kord...")
            _connectionStatus.value = ConnectionStatus.Connecting
            val newKord = Kord(token)
            _kord = newKord

            // Observe ReadyEvent BEFORE login to catch the successful connection
            newKord.events
                .filterIsInstance<ReadyEvent>()
                .onEach {
                    Log.d("KordManager", "Gateway Ready! Connected as ${it.self.username}")
                    _connectionStatus.value = ConnectionStatus.Connected
                }
                .launchIn(managerScope)

            managerScope.launch {
                try {
                    Log.d("KordManager", "Starting login...")
                    newKord.login {
                        @OptIn(PrivilegedIntent::class)
                        intents += Intent.MessageContent
                    }
                } catch (e: Exception) {
                    Log.e("KordManager", "Login failed: ${e.message}", e)
                    _connectionStatus.value = ConnectionStatus.Error(
                        e.message ?: context.getString(R.string.error_initialization_failed)
                    )
                    _kord = null
                }
            }
        } catch (e: Exception) {
            Log.e("KordManager", "Initialization failed: ${e.message}", e)
            _connectionStatus.value = ConnectionStatus.Error(
                e.message ?: context.getString(R.string.error_initialization_failed)
            )
        }
    }

    suspend fun logout() {
        Log.d("KordManager", "Logging out...")
        _kord?.logout()
        _kord = null
        _connectionStatus.value = ConnectionStatus.Disconnected
    }
}
