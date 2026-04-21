package com.ivi.assistant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ivi.assistant.capability.EngineMode
import com.ivi.assistant.theme.BackgroundDark
import com.ivi.assistant.viewmodel.AssistantViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantScreen(vm: AssistantViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsState()
    val listState = rememberLazyListState()
    var showCapabilityList by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 상단 헤더
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "IVI Assistant",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = when (uiState.engineMode) {
                                EngineMode.OFFLINE -> Color(0xFF374151)
                                EngineMode.OPENAI -> Color(0xFF166534)
                                EngineMode.GEMINI -> Color(0xFF1E3A5F)
                            }
                        ) {
                            Text(
                                text = when (uiState.engineMode) {
                                    EngineMode.OFFLINE -> "● 오프라인"
                                    EngineMode.OPENAI -> "● OpenAI"
                                    EngineMode.GEMINI -> "● Gemini"
                                },
                                color = when (uiState.engineMode) {
                                    EngineMode.OFFLINE -> Color(0xFF9CA3AF)
                                    EngineMode.OPENAI -> Color(0xFF4ADE80)
                                    EngineMode.GEMINI -> Color(0xFF60A5FA)
                                },
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = { showCapabilityList = !showCapabilityList }) {
                    Icon(Icons.Default.ViewList, contentDescription = "Capability 목록", tint = Color(0xFF9CA3AF))
                }
                IconButton(onClick = { showSettings = !showSettings }) {
                    Icon(Icons.Default.Settings, contentDescription = "설정", tint = Color(0xFF9CA3AF))
                }
            }

            HorizontalDivider(color = Color(0xFF1F2937))

            // 메인 콘텐츠
            if (showCapabilityList) {
                CapabilityListPanel(onClose = { showCapabilityList = false })
            } else {
                // 채팅 메시지 목록
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(uiState.messages, key = { it.id }) { message ->
                        ChatBubble(message = message)
                    }
                    if (uiState.isLoading) {
                        item {
                            LoadingIndicator()
                        }
                    }
                }

                // 제안 칩
                SuggestionChips(
                    onSuggestionClick = vm::onSuggestionClick,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // 입력 영역
                InputArea(
                    text = uiState.inputText,
                    onTextChange = vm::onInputChange,
                    onSend = vm::onSendMessage,
                    isListening = uiState.isListening,
                    onListeningChange = vm::onListeningChange,
                    onVoiceResult = vm::onVoiceInput
                )
            }
        }

        // 설정 다이얼로그
        if (showSettings) {
            SettingsDialog(
                currentMode = uiState.engineMode,
                onModeChange = vm::setEngineMode,
                onDismiss = { showSettings = false }
            )
        }
    }
}

@Composable
private fun InputArea(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    isListening: Boolean,
    onListeningChange: (Boolean) -> Unit,
    onVoiceResult: (String) -> Unit
) {
    Surface(
        color = Color(0xFF111827),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text("메시지를 입력하세요...", color = Color(0xFF6B7280), fontSize = 14.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF1F2937),
                    unfocusedContainerColor = Color(0xFF1F2937),
                    focusedBorderColor = Color(0xFF7C3AED),
                    unfocusedBorderColor = Color(0xFF374151),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                trailingIcon = {
                    if (text.isNotEmpty()) {
                        IconButton(onClick = onSend) {
                            Icon(Icons.Default.Send, contentDescription = "전송", tint = Color(0xFF7C3AED))
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.width(8.dp))
            VoiceButton(
                isListening = isListening,
                onListeningChange = onListeningChange,
                onResult = onVoiceResult
            )
        }
    }
}

@Composable
private fun LoadingIndicator() {
    Row(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            color = Color(0xFF7C3AED),
            strokeWidth = 2.dp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("처리 중...", color = Color(0xFF6B7280), fontSize = 13.sp)
    }
}

@Composable
private fun CapabilityListPanel(onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "등록된 Capability",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onClose) {
                Text("닫기", color = Color(0xFF7C3AED))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        androidx.compose.foundation.lazy.LazyColumn {
            item {
                CapabilityListView()
            }
        }
    }
}

@Composable
private fun SettingsDialog(
    currentMode: EngineMode,
    onModeChange: (EngineMode, String) -> Unit,
    onDismiss: () -> Unit
) {
    var apiKey by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(currentMode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1A2E),
        title = { Text("엔진 설정", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("LLM 엔진 선택", color = Color(0xFF9CA3AF), fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                EngineMode.entries.forEach { mode ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF7C3AED))
                        )
                        Text(
                            text = when (mode) {
                                EngineMode.OFFLINE -> "오프라인 (키워드 매칭)"
                                EngineMode.OPENAI -> "OpenAI GPT-4o-mini"
                                EngineMode.GEMINI -> "Google Gemini 1.5 Flash"
                            },
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
                if (selectedMode != EngineMode.OFFLINE) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text("API Key", color = Color(0xFF9CA3AF)) },
                        placeholder = { Text("sk-... or AIza...", color = Color(0xFF4B5563)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF111827),
                            unfocusedContainerColor = Color(0xFF111827),
                            focusedBorderColor = Color(0xFF7C3AED),
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = Color(0xFF7C3AED)
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onModeChange(selectedMode, apiKey)
                onDismiss()
            }) {
                Text("적용", color = Color(0xFF7C3AED))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소", color = Color(0xFF6B7280))
            }
        }
    )
}
