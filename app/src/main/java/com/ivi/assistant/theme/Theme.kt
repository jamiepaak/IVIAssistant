package com.ivi.assistant.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFF7C3AED)
val PurpleGrey80 = Color(0xFF9D80D9)
val Purple40 = Color(0xFF6D28D9)

val BackgroundDark = Color(0xFF0A0A0A)
val SurfaceDark = Color(0xFF1A1A2E)
val SurfaceVariantDark = Color(0xFF16213E)
val UserBubbleColor = Color(0xFF7C3AED)
val AssistantBubbleColor = Color(0xFF1E1E3A)
val CardBackground = Color(0xFF1A1A2E)

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Purple40,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun IVIAssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
