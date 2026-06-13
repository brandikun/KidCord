package com.brandonhimes.kidcord.ui.chat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brandonhimes.kidcord.R
import com.brandonhimes.kidcord.data.ConnectionStatus

@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = hiltViewModel(),
) {
    val connectionStatus by viewModel.connectionStatus.collectAsStateWithLifecycle()

    val statusText =
        when (val status = connectionStatus) {
            is ConnectionStatus.Connected -> stringResource(R.string.chat_status_connected)
            is ConnectionStatus.Connecting -> stringResource(R.string.chat_status_connecting)
            is ConnectionStatus.Disconnected -> stringResource(R.string.chat_status_disconnected)
            is ConnectionStatus.Error -> stringResource(R.string.chat_status_error, status.message)
        }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = stringResource(R.string.chat_status_label, statusText))
    }
}
