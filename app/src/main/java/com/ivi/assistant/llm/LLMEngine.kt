package com.ivi.assistant.llm

import com.ivi.assistant.capability.Capability
import com.ivi.assistant.model.AssistantResponse

interface LLMEngine {
    suspend fun process(
        userInput: String,
        capabilities: List<Capability>
    ): AssistantResponse
}
