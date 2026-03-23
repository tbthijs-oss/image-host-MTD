package com.smartreply.wear.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.smartreply.shared.ReplyAction
import com.smartreply.shared.SuggestedReplies
import kotlinx.coroutines.delay

@Composable
fun SmartReplyWatchScreen(
    currentMessage: SuggestedReplies?,
    replySentTimestamp: Long,
    onReplySelected: (ReplyAction) -> Unit,
    onDismiss: () -> Unit
) {
    var showSentConfirmation by remember { mutableStateOf(false) }

    // Show "Sent!" confirmation briefly
    LaunchedEffect(replySentTimestamp) {
        if (replySentTimestamp > 0) {
            showSentConfirmation = true
            delay(1500)
            showSentConfirmation = false
            onDismiss()
        }
    }

    MaterialTheme {
        TimeText()

        when {
            showSentConfirmation -> SentConfirmation()
            currentMessage != null -> MessageWithReplies(currentMessage, onReplySelected, onDismiss)
            else -> WaitingScreen()
        }
    }
}

@Composable
private fun WaitingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "SmartReply",
            fontSize = 16.sp,
            color = Color(0xFF25D366),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Waiting for\nWhatsApp messages…",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MessageWithReplies(
    message: SuggestedReplies,
    onReplySelected: (ReplyAction) -> Unit,
    onDismiss: () -> Unit
) {
    ScalingLazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sender name
        item {
            Text(
                text = message.sender,
                fontSize = 14.sp,
                color = Color(0xFF25D366),
                modifier = Modifier.padding(top = 24.dp)
            )
        }

        // Message preview
        item {
            Text(
                text = message.messageText,
                fontSize = 13.sp,
                color = Color.White,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Reply chips
        items(message.suggestions) { suggestion ->
            Chip(
                onClick = {
                    onReplySelected(
                        ReplyAction(
                            notificationKey = message.notificationKey,
                            replyText = suggestion,
                            conversationId = message.conversationId
                        )
                    )
                },
                label = {
                    Text(
                        text = suggestion,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 13.sp
                    )
                },
                colors = ChipDefaults.chipColors(
                    backgroundColor = Color(0xFF1B5E20)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        // Dismiss button
        item {
            Chip(
                onClick = onDismiss,
                label = {
                    Text(
                        text = "Dismiss",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                },
                colors = ChipDefaults.chipColors(
                    backgroundColor = Color(0xFF333333)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun SentConfirmation() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Sent!",
            fontSize = 20.sp,
            color = Color(0xFF25D366),
            textAlign = TextAlign.Center
        )
    }
}
