package com.ivi.assistant.capability

import com.ivi.assistant.llm.GeminiEngine
import com.ivi.assistant.llm.LLMEngine
import com.ivi.assistant.llm.OfflineEngine
import com.ivi.assistant.llm.OpenAIEngine
import com.ivi.assistant.model.AssistantResponse

enum class EngineMode { OFFLINE, OPENAI, GEMINI }

class CapabilityRouter(
    private var engineMode: EngineMode = EngineMode.OFFLINE,
    private var openAiKey: String = "",
    private var geminiKey: String = ""
) {
    private fun engine(): LLMEngine = when (engineMode) {
        EngineMode.OFFLINE -> OfflineEngine()
        EngineMode.OPENAI -> OpenAIEngine(openAiKey)
        EngineMode.GEMINI -> GeminiEngine(geminiKey)
    }

    fun setMode(mode: EngineMode, apiKey: String = "") {
        engineMode = mode
        when (mode) {
            EngineMode.OPENAI -> openAiKey = apiKey
            EngineMode.GEMINI -> geminiKey = apiKey
            else -> {}
        }
    }

    suspend fun process(userInput: String): AssistantResponse {
        val capabilities = CapabilityRegistry.getAll()
        return try {
            engine().process(userInput, capabilities)
        } catch (e: Exception) {
            AssistantResponse(text = "오류가 발생했습니다: ${e.message}")
        }
    }
}
