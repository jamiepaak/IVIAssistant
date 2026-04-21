package com.ivi.assistant.capability.impl

import com.ivi.assistant.capability.*

class NavigateToCapability : Capability {
    override val name = "navigate_to"
    override val description = "목적지로 경로를 안내합니다"
    override val category = CapabilityCategory.NAVIGATION
    override val parameters = listOf(
        Parameter("destination", "string", "목적지 이름 또는 주소", true)
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val dest = args["destination"]?.toString() ?: return CapabilityResult.Failure("목적지가 필요합니다")
        return CapabilityResult.Success(
            "\"${dest}\" 경로 안내를 시작합니다",
            mapOf("destination" to dest, "eta" to "약 25분")
        )
    }
}

class SearchNearbyCapability : Capability {
    override val name = "search_nearby"
    override val description = "현재 위치 주변의 시설을 검색합니다"
    override val category = CapabilityCategory.NAVIGATION
    override val parameters = listOf(
        Parameter("category", "string", "검색 카테고리", true,
            listOf("주유소", "충전소", "편의점", "음식점", "카페", "주차장", "병원", "약국"))
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val category = args["category"]?.toString() ?: return CapabilityResult.Failure("카테고리가 필요합니다")
        return CapabilityResult.Success(
            "주변 ${category} 3곳을 찾았습니다",
            mapOf("category" to category, "count" to 3)
        )
    }
}

class GetEtaCapability : Capability {
    override val name = "get_eta"
    override val description = "현재 목적지까지의 도착 예정 시간을 알려줍니다"
    override val category = CapabilityCategory.NAVIGATION
    override val parameters = emptyList<Parameter>()

    override suspend fun execute(args: Map<String, Any>): CapabilityResult =
        CapabilityResult.Success("목적지까지 약 18분 남았습니다", mapOf("eta_minutes" to 18))
}

class CancelNavigationCapability : Capability {
    override val name = "cancel_navigation"
    override val description = "현재 경로 안내를 취소합니다"
    override val category = CapabilityCategory.NAVIGATION
    override val parameters = emptyList<Parameter>()

    override suspend fun execute(args: Map<String, Any>): CapabilityResult =
        CapabilityResult.Success("경로 안내를 취소했습니다", mapOf("cancelled" to true))
}
