package com.ivi.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ivi.assistant.theme.IVIAssistantTheme
import com.ivi.assistant.ui.AssistantScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IVIAssistantTheme {
                AssistantScreen()
            }
        }
    }
}
