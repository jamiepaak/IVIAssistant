package com.ivi.assistant.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val DEFAULT_SUGGESTIONS = listOf(
    "에어컨 22도로 맞춰줘",
    "다음 곡 틀어",
    "볼륨 올려",
    "가까운 주유소 찾아줘",
    "날씨 알려줘",
    "차량 상태 알려줘",
    "에코 모드로 바꿔줘",
    "음악 멈춰"
)

@Composable
fun SuggestionChips(
    suggestions: List<String> = DEFAULT_SUGGESTIONS,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        suggestions.forEach { suggestion ->
            SuggestionChip(
                onClick = { onSuggestionClick(suggestion) },
                label = {
                    Text(
                        text = suggestion,
                        fontSize = 12.sp,
                        color = Color(0xFFD1D5DB)
                    )
                },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = Color(0xFF1E1E3A)
                ),
                border = SuggestionChipDefaults.suggestionChipBorder(
                    enabled = true,
                    borderColor = Color(0xFF7C3AED).copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}
