package com.ivi.assistant.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivi.assistant.model.ChatMessage
import com.ivi.assistant.model.Sender
import com.ivi.assistant.theme.AssistantBubbleColor
import com.ivi.assistant.theme.UserBubbleColor

@Composable
fun ChatBubble(message: ChatMessage, modifier: Modifier = Modifier) {
    val isUser = message.sender == Sender.USER
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            AssistantAvatar()
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column(
            modifier = Modifier.widthIn(max = 300.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = if (isUser) 18.dp else 4.dp,
                    topEnd = if (isUser) 4.dp else 18.dp,
                    bottomStart = 18.dp,
                    bottomEnd = 18.dp
                ),
                color = if (isUser) UserBubbleColor else AssistantBubbleColor
            ) {
                Text(
                    text = message.text,
                    color = Color.White,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
            if (message.capabilityCall != null) {
                Spacer(modifier = Modifier.height(4.dp))
                CapabilityCard(capabilityCall = message.capabilityCall)
            }
        }
        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            UserAvatar()
        }
    }
}

@Composable
private fun AssistantAvatar() {
    Surface(
        modifier = Modifier.size(32.dp),
        shape = RoundedCornerShape(50),
        color = Color(0xFF7C3AED)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text("AI", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun UserAvatar() {
    Surface(
        modifier = Modifier.size(32.dp),
        shape = RoundedCornerShape(50),
        color = Color(0xFF374151)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text("나", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
