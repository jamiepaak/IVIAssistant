package com.ivi.assistant.model

import com.ivi.assistant.capability.CapabilityResult

data class AssistantResponse(
    val text: String,
    val capabilityCall: CapabilityCall? = null
)

data class CapabilityCall(
    val capabilityName: String,
    val args: Map<String, Any>,
    val result: CapabilityResult
)
