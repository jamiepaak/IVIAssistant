package com.ivi.assistant.capability.impl

import com.ivi.assistant.capability.*

class GetVehicleStatusCapability : Capability {
    override val name = "get_vehicle_status"
    override val description = "차량 상태(연료, 배터리, 주행거리 등)를 조회합니다"
    override val category = CapabilityCategory.VEHICLE
    override val parameters = emptyList<Parameter>()

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val status = mapOf(
            "fuel_percent" to 68,
            "battery_12v" to 12.6,
            "odometer_km" to 23450,
            "tire_pressure_fl" to 32,
            "tire_pressure_fr" to 32,
            "tire_pressure_rl" to 31,
            "tire_pressure_rr" to 31
        )
        return CapabilityResult.Success(
            "연료 68%, 배터리 정상, 주행거리 23,450km",
            status
        )
    }
}

class SetDrivingModeCapability : Capability {
    override val name = "set_driving_mode"
    override val description = "드라이빙 모드를 변경합니다"
    override val category = CapabilityCategory.VEHICLE
    override val parameters = listOf(
        Parameter("mode", "string", "드라이빙 모드", true, listOf("에코", "컴포트", "스포츠", "스노우"))
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val mode = args["mode"]?.toString() ?: return CapabilityResult.Failure("모드가 필요합니다")
        return CapabilityResult.Success(
            "${mode} 모드로 변경했습니다",
            mapOf("mode" to mode)
        )
    }
}

class ToggleLightsCapability : Capability {
    override val name = "toggle_lights"
    override val description = "차량 조명을 제어합니다"
    override val category = CapabilityCategory.VEHICLE
    override val parameters = listOf(
        Parameter("type", "string", "조명 종류", true, listOf("전조등", "안개등", "실내등", "비상등")),
        Parameter("enabled", "boolean", "켜기(true) / 끄기(false)", true)
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val type = args["type"]?.toString() ?: return CapabilityResult.Failure("조명 종류가 필요합니다")
        val enabled = args["enabled"]?.toString()?.toBooleanStrictOrNull()
            ?: return CapabilityResult.Failure("on/off 값이 필요합니다")
        return CapabilityResult.Success(
            "${type}을 ${if (enabled) "켰습니다" else "껐습니다"}",
            mapOf("type" to type, "enabled" to enabled)
        )
    }
}
