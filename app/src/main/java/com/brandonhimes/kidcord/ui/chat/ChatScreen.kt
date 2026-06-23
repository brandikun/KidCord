package com.brandonhimes.kidcord.ui.chat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brandonhimes.kidcord.R
import com.brandonhimes.kidcord.ui.chat.components.MessageInput
import com.brandonhimes.kidcord.ui.chat.components.MessageList

@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            MessageInput(onSendMessage = { viewModel.sendMessage(it) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                when (val state = uiState) {
                    is ChatUiState.Loading -> {
                        CircularProgressIndicator()
                    }
                    is ChatUiState.Success -> {
                        if (state.messages.isEmpty()) {
                            Text(text = "No messages yet")
                        } else {
                            MessageList(messages = state.messages)
                        }
                    }
                    is ChatUiState.Error -> {
                        Text(text = stringResource(R.string.chat_status_error, state.message))
                    }
                }
            }
        }
    }
}
