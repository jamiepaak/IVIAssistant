package com.ivi.assistant.capability.impl

import com.ivi.assistant.capability.*

class PlayMusicCapability : Capability {
    override val name = "play_music"
    override val description = "음악을 재생합니다"
    override val category = CapabilityCategory.MEDIA
    override val parameters = emptyList<Parameter>()

    override suspend fun execute(args: Map<String, Any>): CapabilityResult =
        CapabilityResult.Success("음악을 재생합니다", mapOf("action" to "play"))
}

class PauseMusicCapability : Capability {
    override val name = "pause_music"
    override val description = "음악을 일시정지합니다"
    override val category = CapabilityCategory.MEDIA
    override val parameters = emptyList<Parameter>()

    override suspend fun execute(args: Map<String, Any>): CapabilityResult =
        CapabilityResult.Success("음악을 일시정지했습니다", mapOf("action" to "pause"))
}

class NextTrackCapability : Capability {
    override val name = "next_track"
    override val description = "다음 곡으로 넘어갑니다"
    override val category = CapabilityCategory.MEDIA
    override val parameters = emptyList<Parameter>()

    override suspend fun execute(args: Map<String, Any>): CapabilityResult =
        CapabilityResult.Success("다음 곡으로 넘어갑니다", mapOf("action" to "next"))
}

class PreviousTrackCapability : Capability {
    override val name = "previous_track"
    override val description = "이전 곡으로 돌아갑니다"
    override val category = CapabilityCategory.MEDIA
    override val parameters = emptyList<Parameter>()

    override suspend fun execute(args: Map<String, Any>): CapabilityResult =
        CapabilityResult.Success("이전 곡으로 돌아갑니다", mapOf("action" to "previous"))
}

class SetVolumeCapability : Capability {
    override val name = "set_volume"
    override val description = "볼륨을 설정합니다 (0~100)"
    override val category = CapabilityCategory.MEDIA
    override val parameters = listOf(
        Parameter("level", "number", "볼륨 레벨 (0~100)", true)
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val level = args["level"]?.toString()?.toIntOrNull()
            ?: return CapabilityResult.Failure("볼륨 레벨이 필요합니다")
        val clamped = level.coerceIn(0, 100)
        return CapabilityResult.Success("볼륨을 ${clamped}으로 설정했습니다", mapOf("level" to clamped))
    }
}

class SearchMusicCapability : Capability {
    override val name = "search_music"
    override val description = "곡 또는 아티스트를 검색합니다"
    override val category = CapabilityCategory.MEDIA
    override val parameters = listOf(
        Parameter("query", "string", "검색어 (곡명, 아티스트명)", true)
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val query = args["query"]?.toString() ?: return CapabilityResult.Failure("검색어가 필요합니다")
        return CapabilityResult.Success(
            "\"${query}\" 검색 결과를 불러옵니다",
            mapOf("query" to query, "results" to listOf("${query} - 결과1", "${query} - 결과2"))
        )
    }
}
