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
import com.ivi.assistant.capability.CapabilityCategory
import com.ivi.assistant.capability.CapabilityRegistry
import com.ivi.assistant.capability.CapabilityResult
import com.ivi.assistant.model.CapabilityCall
import com.ivi.assistant.theme.CardBackground

@Composable
fun CapabilityCard(capabilityCall: CapabilityCall, modifier: Modifier = Modifier) {
    val capability = CapabilityRegistry.getByName(capabilityCall.capabilityName)
    val category = capability?.category
    val isSuccess = capabilityCall.result is CapabilityResult.Success

    Surface(
        modifier = modifier.widthIn(max = 280.dp),
        shape = RoundedCornerShape(12.dp),
        color = CardBackground,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSuccess) Color(0xFF4ADE80).copy(alpha = 0.4f) else Color(0xFFF87171).copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = category?.emoji ?: "⚙️",
                fontSize = 20.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = category?.label ?: capabilityCall.capabilityName,
                        color = Color(0xFFBB86FC),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isSuccess) Color(0xFF4ADE80).copy(alpha = 0.2f)
                               else Color(0xFFF87171).copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (isSuccess) "✓ 완료" else "✗ 실패",
                            color = if (isSuccess) Color(0xFF4ADE80) else Color(0xFFF87171),
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = capabilityCall.capabilityName.replace("_", " "),
                    color = Color(0xFF9CA3AF),
                    fontSize = 10.sp
                )
                if (capabilityCall.args.isNotEmpty()) {
                    Text(
                        text = capabilityCall.args.entries.joinToString(", ") { "${it.key}: ${it.value}" },
                        color = Color(0xFF6B7280),
                        fontSize = 10.sp,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
fun CapabilityListView(modifier: Modifier = Modifier) {
    val allCapabilities = CapabilityRegistry.getAll()
    val grouped = allCapabilities.groupBy { it.category }

    Column(modifier = modifier) {
        grouped.forEach { (category, caps) ->
            Row(
                modifier = Modifier.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(category.emoji, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = category.label,
                    color = Color(0xFFBB86FC),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF374151)
                ) {
                    Text(
                        text = "${caps.size}",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            caps.forEach { cap ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, bottom = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1E1E3A)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(
                            text = cap.name,
                            color = Color(0xFFE2E8F0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = cap.description,
                            color = Color(0xFF9CA3AF),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
