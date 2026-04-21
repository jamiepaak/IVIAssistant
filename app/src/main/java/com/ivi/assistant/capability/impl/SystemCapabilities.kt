package com.ivi.assistant.capability.impl

import com.ivi.assistant.capability.*

class SetBrightnessCapability : Capability {
    override val name = "set_brightness"
    override val description = "화면 밝기를 설정합니다 (0~100)"
    override val category = CapabilityCategory.SYSTEM
    override val parameters = listOf(
        Parameter("level", "number", "밝기 레벨 (0~100)", true)
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val level = args["level"]?.toString()?.toIntOrNull()
            ?: return CapabilityResult.Failure("밝기 레벨이 필요합니다")
        val clamped = level.coerceIn(0, 100)
        return CapabilityResult.Success("화면 밝기를 ${clamped}%로 설정했습니다", mapOf("level" to clamped))
    }
}

class SetLanguageCapability : Capability {
    override val name = "set_language"
    override val description = "시스템 언어를 변경합니다"
    override val category = CapabilityCategory.SYSTEM
    override val parameters = listOf(
        Parameter("lang", "string", "언어 코드", true, listOf("ko", "en", "ja", "zh", "de", "fr"))
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val lang = args["lang"]?.toString() ?: return CapabilityResult.Failure("언어 코드가 필요합니다")
        val names = mapOf("ko" to "한국어", "en" to "English", "ja" to "日本語", "zh" to "中文", "de" to "Deutsch", "fr" to "Français")
        return CapabilityResult.Success(
            "언어를 ${names[lang] ?: lang}로 변경했습니다",
            mapOf("lang" to lang)
        )
    }
}

class GetWeatherCapability : Capability {
    override val name = "get_weather"
    override val description = "현재 위치의 날씨 정보를 알려줍니다"
    override val category = CapabilityCategory.SYSTEM
    override val parameters = emptyList<Parameter>()

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val weather = mapOf(
            "temperature" to 18,
            "condition" to "맑음",
            "humidity" to 45,
            "wind_speed" to 12,
            "uv_index" to 4
        )
        return CapabilityResult.Success("현재 날씨: 맑음 18°C, 습도 45%", weather)
    }
}
