package com.ivi.assistant.capability

data class Parameter(
    val name: String,
    val type: String,
    val description: String,
    val required: Boolean,
    val enum: List<String>? = null
)

sealed class CapabilityResult {
    data class Success(
        val message: String,
        val data: Map<String, Any> = emptyMap()
    ) : CapabilityResult()

    data class Failure(val error: String) : CapabilityResult()
}

interface Capability {
    val name: String
    val description: String
    val category: CapabilityCategory
    val parameters: List<Parameter>
    suspend fun execute(args: Map<String, Any>): CapabilityResult
}

enum class CapabilityCategory(val label: String, val emoji: String) {
    HVAC("공조", "❄️"),
    MEDIA("미디어", "🎵"),
    NAVIGATION("내비게이션", "🗺️"),
    PHONE("전화", "📞"),
    VEHICLE("차량", "🚗"),
    SYSTEM("시스템", "⚙️")
}
