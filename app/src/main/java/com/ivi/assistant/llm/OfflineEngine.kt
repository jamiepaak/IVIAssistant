package com.ivi.assistant.llm

import com.ivi.assistant.capability.Capability
import com.ivi.assistant.capability.CapabilityResult
import com.ivi.assistant.model.AssistantResponse
import com.ivi.assistant.model.CapabilityCall

/**
 * API 키 없이 동작하는 한국어 키워드 매칭 엔진.
 * 실제 프로덕션에서는 OpenAI/Gemini function calling으로 교체.
 */
class OfflineEngine : LLMEngine {

    data class MatchRule(
        val capabilityName: String,
        val patterns: List<Regex>,
        val argExtractor: (String) -> Map<String, Any>
    )

    private val rules: List<MatchRule> = listOf(
        // HVAC 온도
        MatchRule(
            "set_hvac_temperature",
            listOf(
                Regex("(에어컨|온도|냉방|난방|히터).{0,10}(\\d{2})\\s*도"),
                Regex("(\\d{2})\\s*도.{0,10}(에어컨|온도|맞춰)")
            )
        ) { input ->
            val temp = Regex("(\\d{2})\\s*도").find(input)?.groupValues?.get(1)?.toDouble() ?: 22.0
            val zone = when {
                input.contains("운전석") -> "운전석"
                input.contains("동승석") -> "동승석"
                else -> "전체"
            }
            mapOf("temperature" to temp, "zone" to zone)
        },

        // A/C 토글
        MatchRule(
            "toggle_hvac_ac",
            listOf(
                Regex("(에어컨|냉방|AC).{0,5}(꺼|끄|오프|off)", RegexOption.IGNORE_CASE),
                Regex("(에어컨|냉방|AC).{0,5}(켜|틀어|온|on)", RegexOption.IGNORE_CASE)
            )
        ) { input ->
            val enabled = !input.contains(Regex("꺼|끄|오프|off", RegexOption.IGNORE_CASE))
            mapOf("enabled" to enabled)
        },

        // 풍량
        MatchRule(
            "set_hvac_fan_speed",
            listOf(Regex("(바람|풍량|팬).{0,10}(세게|강하게|높여|약하게|낮춰|자동|최대)"))
        ) { input ->
            val speed = when {
                input.contains(Regex("세게|강하게|높여|최대")) -> "최대"
                input.contains(Regex("약하게|낮춰")) -> "1단"
                input.contains("자동") -> "자동"
                else -> "자동"
            }
            mapOf("speed" to speed)
        },

        // 다음 곡
        MatchRule(
            "next_track",
            listOf(Regex("다음\\s*(곡|노래|트랙)|넥스트|스킵|skip", RegexOption.IGNORE_CASE))
        ) { _ -> emptyMap() },

        // 이전 곡
        MatchRule(
            "previous_track",
            listOf(Regex("이전\\s*(곡|노래|트랙)|뒤로|프리비어스"))
        ) { _ -> emptyMap() },

        // 재생
        MatchRule(
            "play_music",
            listOf(Regex("(음악|노래).{0,5}(틀어|재생|플레이)|플레이|재생"))
        ) { _ -> emptyMap() },

        // 일시정지
        MatchRule(
            "pause_music",
            listOf(Regex("(음악|노래).{0,5}(멈춰|정지|pause|일시정지)|멈춰|정지"))
        ) { _ -> emptyMap() },

        // 볼륨 올려
        MatchRule(
            "set_volume",
            listOf(Regex("(볼륨|소리).{0,5}(올려|높여|크게|업|up)", RegexOption.IGNORE_CASE))
        ) { _ -> mapOf("level" to 70) },

        // 볼륨 줄여
        MatchRule(
            "set_volume",
            listOf(Regex("(볼륨|소리).{0,5}(줄여|낮춰|작게|다운|down)", RegexOption.IGNORE_CASE))
        ) { _ -> mapOf("level" to 30) },

        // 볼륨 숫자
        MatchRule(
            "set_volume",
            listOf(Regex("(볼륨|소리).{0,10}(\\d+)"))
        ) { input ->
            val level = Regex("(\\d+)").find(input)?.groupValues?.get(1)?.toInt() ?: 50
            mapOf("level" to level)
        },

        // 음악 검색
        MatchRule(
            "search_music",
            listOf(Regex("(검색|찾아).{0,10}(곡|노래|음악)|(.+)(틀어|재생해줘)"))
        ) { input ->
            val query = Regex("\"(.+)\"").find(input)?.groupValues?.get(1)
                ?: input.replace(Regex("(검색|찾아|틀어|재생해줘|음악|노래|곡)"), "").trim()
            mapOf("query" to query)
        },

        // 내비게이션
        MatchRule(
            "navigate_to",
            listOf(Regex("(.+)(으로|에|까지)\\s*(가자|가줘|가고싶어|안내|네비|내비)"))
        ) { input ->
            val dest = Regex("(.+?)(으로|에|까지)").find(input)?.groupValues?.get(1)?.trim() ?: "목적지"
            mapOf("destination" to dest)
        },

        // 주변 검색
        MatchRule(
            "search_nearby",
            listOf(Regex("(가까운|근처|주변).{0,5}(주유소|충전소|편의점|음식점|카페|주차장|병원|약국)"))
        ) { input ->
            val categories = listOf("주유소", "충전소", "편의점", "음식점", "카페", "주차장", "병원", "약국")
            val cat = categories.firstOrNull { input.contains(it) } ?: "음식점"
            mapOf("category" to cat)
        },

        // ETA
        MatchRule(
            "get_eta",
            listOf(Regex("(도착|목적지).{0,10}(얼마나|몇 분|언제|시간)|(남은\\s*시간|ETA)"))
        ) { _ -> emptyMap() },

        // 경로 취소
        MatchRule(
            "cancel_navigation",
            listOf(Regex("(경로|내비|안내).{0,5}(취소|중단|끄기)"))
        ) { _ -> emptyMap() },

        // 전화
        MatchRule(
            "make_call",
            listOf(Regex("(.+)(에게|한테|에)\\s*(전화|콜|통화)|전화\\s*(.+)"))
        ) { input ->
            val contact = Regex("(.+?)(?:에게|한테|에)\\s*(?:전화|콜)").find(input)?.groupValues?.get(1)?.trim()
                ?: Regex("전화\\s*(.+)").find(input)?.groupValues?.get(1)?.trim()
                ?: "연락처"
            mapOf("contact" to contact)
        },

        // 차량 상태
        MatchRule(
            "get_vehicle_status",
            listOf(Regex("(연료|기름|배터리|타이어|차량\\s*상태|주행거리|남은\\s*연료)"))
        ) { _ -> emptyMap() },

        // 드라이빙 모드
        MatchRule(
            "set_driving_mode",
            listOf(Regex("(에코|경제|스포츠|컴포트|스노우)\\s*(모드|주행)"))
        ) { input ->
            val mode = when {
                input.contains(Regex("에코|경제")) -> "에코"
                input.contains("스포츠") -> "스포츠"
                input.contains("컴포트") -> "컴포트"
                input.contains("스노우") -> "스노우"
                else -> "컴포트"
            }
            mapOf("mode" to mode)
        },

        // 날씨
        MatchRule(
            "get_weather",
            listOf(Regex("(날씨|기온|온도|비|눈|맑음|흐림).{0,10}(알려|어때|어떠|뭐야|확인)|(날씨|기온)"))
        ) { _ -> emptyMap() },

        // 밝기
        MatchRule(
            "set_brightness",
            listOf(Regex("(화면|밝기).{0,10}(올려|높여|밝게|줄여|낮춰|어둡게)|(\\d+).{0,5}(밝기)"))
        ) { input ->
            val level = when {
                input.contains(Regex("올려|높여|밝게")) -> 80
                input.contains(Regex("줄여|낮춰|어둡게")) -> 20
                else -> Regex("(\\d+)").find(input)?.groupValues?.get(1)?.toInt() ?: 50
            }
            mapOf("level" to level)
        }
    )

    override suspend fun process(
        userInput: String,
        capabilities: List<Capability>
    ): AssistantResponse {
        val input = userInput.trim()

        for (rule in rules) {
            val matched = rule.patterns.any { it.containsMatchIn(input) }
            if (matched) {
                val capability = capabilities.find { it.name == rule.capabilityName }
                    ?: continue
                val args = rule.argExtractor(input)
                val result = capability.execute(args)
                return AssistantResponse(
                    text = when (result) {
                        is CapabilityResult.Success -> result.message
                        is CapabilityResult.Failure -> "오류가 발생했습니다: ${result.error}"
                    },
                    capabilityCall = CapabilityCall(
                        capabilityName = rule.capabilityName,
                        args = args,
                        result = result
                    )
                )
            }
        }

        return AssistantResponse(
            text = generateFallbackResponse(input),
            capabilityCall = null
        )
    }

    private fun generateFallbackResponse(input: String): String {
        return when {
            input.contains(Regex("안녕|하이|헬로")) -> "안녕하세요! 무엇을 도와드릴까요?"
            input.contains(Regex("고마워|감사")) -> "천만에요! 다른 도움이 필요하시면 말씀해 주세요."
            input.contains("?") || input.contains("?") -> "죄송합니다, 해당 질문을 이해하지 못했습니다. 차량 제어 기능에 대해 물어봐 주세요."
            else -> "\"${input}\"에 대한 명령을 이해하지 못했습니다. 온도, 음악, 내비게이션, 전화 등의 기능을 요청해 보세요."
        }
    }
}
