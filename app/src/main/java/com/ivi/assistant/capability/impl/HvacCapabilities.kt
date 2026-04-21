package com.ivi.assistant.capability.impl

import com.ivi.assistant.capability.*

class SetHvacTemperatureCapability : Capability {
    override val name = "set_hvac_temperature"
    override val description = "차량 에어컨/히터 온도를 설정합니다"
    override val category = CapabilityCategory.HVAC
    override val parameters = listOf(
        Parameter("zone", "string", "제어할 구역", false, listOf("전체", "운전석", "동승석")),
        Parameter("temperature", "number", "설정 온도 (섭씨, 16~30)", true)
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val temp = args["temperature"]?.toString()?.toDoubleOrNull()
            ?: return CapabilityResult.Failure("온도 값이 필요합니다")
        if (temp < 16 || temp > 30) return CapabilityResult.Failure("온도는 16~30°C 범위여야 합니다")
        val zone = args["zone"]?.toString() ?: "전체"
        return CapabilityResult.Success(
            "${zone} 온도를 ${temp}°C로 설정했습니다",
            mapOf("zone" to zone, "temperature" to temp)
        )
    }
}

class SetHvacFanSpeedCapability : Capability {
    override val name = "set_hvac_fan_speed"
    override val description = "차량 에어컨 풍량을 설정합니다"
    override val category = CapabilityCategory.HVAC
    override val parameters = listOf(
        Parameter("zone", "string", "제어할 구역", false, listOf("전체", "운전석", "동승석")),
        Parameter("speed", "string", "풍량 단계", true, listOf("자동", "1단", "2단", "3단", "4단", "최대"))
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val speed = args["speed"]?.toString() ?: return CapabilityResult.Failure("풍량 값이 필요합니다")
        val zone = args["zone"]?.toString() ?: "전체"
        return CapabilityResult.Success(
            "${zone} 풍량을 ${speed}으로 설정했습니다",
            mapOf("zone" to zone, "speed" to speed)
        )
    }
}

class ToggleHvacAcCapability : Capability {
    override val name = "toggle_hvac_ac"
    override val description = "에어컨(A/C)을 켜거나 끕니다"
    override val category = CapabilityCategory.HVAC
    override val parameters = listOf(
        Parameter("enabled", "boolean", "켜기(true) / 끄기(false)", true)
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val enabled = args["enabled"]?.toString()?.toBooleanStrictOrNull()
            ?: return CapabilityResult.Failure("enabled 값이 필요합니다")
        return CapabilityResult.Success(
            "A/C를 ${if (enabled) "켰습니다" else "껐습니다"}",
            mapOf("enabled" to enabled)
        )
    }
}

class ToggleHvacSeatHeaterCapability : Capability {
    override val name = "toggle_hvac_seat_heater"
    override val description = "시트 히터를 설정합니다"
    override val category = CapabilityCategory.HVAC
    override val parameters = listOf(
        Parameter("zone", "string", "좌석 위치", true, listOf("운전석", "동승석")),
        Parameter("level", "string", "히터 단계", true, listOf("끄기", "1단", "2단", "3단"))
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val zone = args["zone"]?.toString() ?: return CapabilityResult.Failure("좌석 위치가 필요합니다")
        val level = args["level"]?.toString() ?: return CapabilityResult.Failure("단계가 필요합니다")
        return CapabilityResult.Success(
            "${zone} 시트 히터를 ${level}로 설정했습니다",
            mapOf("zone" to zone, "level" to level)
        )
    }
}
