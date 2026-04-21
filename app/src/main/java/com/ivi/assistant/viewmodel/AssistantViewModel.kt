package com.ivi.assistant.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivi.assistant.capability.CapabilityRegistry
import com.ivi.assistant.capability.CapabilityRouter
import com.ivi.assistant.capability.EngineMode
import com.ivi.assistant.model.ChatMessage
import com.ivi.assistant.model.Sender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AssistantUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val engineMode: EngineMode = EngineMode.OFFLINE,
    val inputText: String = "",
    val isListening: Boolean = false
)

class AssistantViewModel : ViewModel() {

    private val router = CapabilityRouter()

    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    init {
        CapabilityRegistry.registerDefaults()
        addWelcomeMessage()
    }

    private fun addWelcomeMessage() {
        addAssistantMessage(
            "안녕하세요! IVI 어시스턴트입니다.\n" +
            "온도, 음악, 내비게이션, 전화 등 차량 기능을 자연어로 제어할 수 있습니다.\n" +
            "예: \"에어컨 22도로 맞춰줘\", \"다음 곡 틀어\", \"가까운 주유소 찾아줘\""
        )
    }

    fun onInputChange(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text)
    }

    fun onSendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isEmpty()) return
        processInput(text)
        _uiState.value = _uiState.value.copy(inputText = "")
    }

    fun onVoiceInput(recognizedText: String) {
        if (recognizedText.isNotBlank()) processInput(recognizedText)
    }

    fun onListeningChange(listening: Boolean) {
        _uiState.value = _uiState.value.copy(isListening = listening)
    }

    fun onSuggestionClick(suggestion: String) {
        processInput(suggestion)
    }

    fun setEngineMode(mode: EngineMode, apiKey: String = "") {
        router.setMode(mode, apiKey)
        _uiState.value = _uiState.value.copy(engineMode = mode)
    }

    private fun processInput(text: String) {
        val userMessage = ChatMessage(text = text, sender = Sender.USER)
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + userMessage,
            isLoading = true
        )

        viewModelScope.launch {
            val response = router.process(text)
            val assistantMessage = ChatMessage(
                text = response.text,
                sender = Sender.ASSISTANT,
                capabilityCall = response.capabilityCall
            )
            _uiState.value = _uiState.value.copy(
                messages = _uiState.value.messages + assistantMessage,
                isLoading = false
            )
        }
    }

    private fun addAssistantMessage(text: String) {
        val msg = ChatMessage(text = text, sender = Sender.ASSISTANT)
        _uiState.value = _uiState.value.copy(messages = _uiState.value.messages + msg)
    }

    fun getCapabilities() = CapabilityRegistry.getAll()
}
