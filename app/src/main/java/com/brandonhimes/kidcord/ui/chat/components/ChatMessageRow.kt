package com.brandonhimes.kidcord.ui.chat.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.brandonhimes.kidcord.domain.model.ChatMessage
import dev.kord.common.entity.Snowflake
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.Instant

@Composable
fun ChatMessageRow(
    message: ChatMessage,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // Gutter for Timestamp
        Text(
            text = message.timestamp.toLocalTimeString(),
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray,
            modifier = Modifier
                .width(40.dp)
                .padding(top = 4.sp.value.dp),
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = message.authorName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (message.isSentByMe) MaterialTheme.colorScheme.primary else Color.Unspecified,
            )

            if (message.content.isNotBlank()) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }

            if (message.attachments.isNotEmpty()) {
                message.attachments.forEach { url ->
                    AsyncImage(
                        model = url,
                        contentDescription = "Attachment",
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .fillMaxWidth()
                            .heightIn(max = 400.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
        }
    }
}

private fun Instant.toLocalTimeString(): String {
    val localDateTime = this.toLocalDateTime(TimeZone.currentSystemDefault())
    return "${localDateTime.hour.toString().padStart(2, '0')}:${localDateTime.minute.toString().padStart(2, '0')}"
}

@Preview(showBackground = true)
@Composable
fun ChatMessageRowPreview() {
    val now = Instant.fromEpochMilliseconds(System.currentTimeMillis())
    MaterialTheme {
        Column {
            ChatMessageRow(
                message = ChatMessage(
                    id = Snowflake(1L),
                    content = "Hello from the other side!",
                    authorName = "Other User",
                    isSentByMe = false,
                    timestamp = now,
                    attachments = emptyList(),
                ),
            )
            ChatMessageRow(
                message = ChatMessage(
                    id = Snowflake(2L),
                    content = "Hey! I'm sending this from KidCord.",
                    authorName = "KidName",
                    isSentByMe = true,
                    timestamp = now,
                    attachments = emptyList(),
                ),
            )
            ChatMessageRow(
                message = ChatMessage(
                    id = Snowflake(3L),
                    content = "Check out this logo!",
                    authorName = "Coil",
                    isSentByMe = false,
                    timestamp = now,
                    attachments = listOf("https://coil-kt.github.io/coil/logo.svg"),
                ),
            )
        }
    }
}
