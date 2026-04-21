package com.ivi.assistant.model

import com.ivi.assistant.capability.CapabilityCategory

data class ChatMessage(
    val id: Long = System.currentTimeMillis(),
    val text: String,
    val sender: Sender,
    val capabilityCall: CapabilityCall? = null
)

enum class Sender { USER, ASSISTANT }
