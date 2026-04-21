# IVI Assistant — LLM Capability 기반 차량 AI 어시스턴트

## LLM Capability 원리

**Capability**란 LLM이 호출할 수 있는 "기능 단위"입니다. OpenAI의 **Function Calling**, Gemini의 **Tool Use**와 동일한 개념입니다.

1. 각 차량 기능을 `Capability` 인터페이스로 정의 (이름, 설명, 파라미터 스키마)
2. LLM에 등록된 Capability 목록을 함께 전달
3. LLM이 사용자 발화를 분석해 "어떤 Capability를 어떤 파라미터로 호출할지" 결정
4. 앱이 해당 Capability를 실제 실행

## 아키텍처

```
사용자 발화
    │
    ▼
AssistantViewModel
    │
    ▼
CapabilityRouter ──── [EngineMode 선택]
    │                       │
    │              ┌────────┼────────┐
    │              │        │        │
    │         Offline   OpenAI   Gemini
    │          Engine   Engine   Engine
    │              │        │        │
    │         키워드    Function  Tool
    │          매칭    Calling    Use
    │              └────────┼────────┘
    │                       │
    ▼                       ▼
CapabilityRegistry   Capability 선택 + 파라미터
    │
    ▼
Capability.execute(args) → CapabilityResult
    │
    ▼
UI 업데이트 (ChatBubble + CapabilityCard)
```

## Capability 추가 방법 (3단계)

### 1단계: Capability 클래스 작성

```kotlin
// capability/impl/MyCapabilities.kt
class TurnOnHeatedWheelCapability : Capability {
    override val name = "toggle_heated_wheel"
    override val description = "스티어링 휠 열선을 켜거나 끕니다"
    override val category = CapabilityCategory.HVAC
    override val parameters = listOf(
        Parameter("enabled", "boolean", "켜기(true) / 끄기(false)", true)
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val enabled = args["enabled"]?.toString()?.toBooleanStrictOrNull()
            ?: return CapabilityResult.Failure("enabled 값이 필요합니다")
        // 실제 차량 API 호출
        return CapabilityResult.Success("핸들 열선을 ${if (enabled) "켰습니다" else "껐습니다"}")
    }
}
```

### 2단계: CapabilityRegistry에 등록

```kotlin
// capability/CapabilityRegistry.kt
fun registerDefaults() {
    // ... 기존 등록
    register(TurnOnHeatedWheelCapability())  // ← 추가
}
```

### 3단계: (오프라인 모드) OfflineEngine에 패턴 추가

```kotlin
// llm/OfflineEngine.kt
MatchRule(
    "toggle_heated_wheel",
    listOf(Regex("(핸들|휠).{0,5}(열선|히터)"))
) { input ->
    val enabled = !input.contains(Regex("꺼|끄|오프"))
    mapOf("enabled" to enabled)
},
```

온라인 모드(OpenAI/Gemini)는 패턴 추가 없이 자동으로 인식됩니다.

## 온라인/오프라인 모드 전환

앱 우측 상단 ⚙️ 설정 버튼 → 엔진 선택:

| 모드 | 설명 | API 키 필요 |
|------|------|------------|
| 오프라인 | 한국어 키워드/정규식 매칭 | ❌ |
| OpenAI | GPT-4o-mini Function Calling | ✅ |
| Gemini | Gemini 1.5 Flash Tool Use | ✅ |

## API 키 설정

앱 내 설정 다이얼로그에서 직접 입력하거나, `local.properties`에 추가:

```properties
# local.properties (git에 커밋하지 마세요)
openai.api.key=sk-...
gemini.api.key=AIzaSy...
```

## 지원 명령어 예시

| 발화 | Capability |
|------|-----------|
| "에어컨 22도로 맞춰줘" | set_hvac_temperature |
| "다음 곡 틀어" | next_track |
| "볼륨 올려" | set_volume(70) |
| "가까운 주유소 찾아줘" | search_nearby(주유소) |
| "강남역으로 가줘" | navigate_to(강남역) |
| "엄마한테 전화해줘" | make_call(엄마) |
| "날씨 어때?" | get_weather |
| "에코 모드로 바꿔줘" | set_driving_mode(에코) |
| "연료 얼마나 남았어?" | get_vehicle_status |

## 빌드 및 실행

```bash
cd IVIAssistant
./gradlew assembleDebug
# 또는 Android Studio에서 프로젝트 열기 후 실행
```

**요구사항:** Android API 26+, Android Studio Ladybug 이상
