package com.ivi.assistant.llm

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.ivi.assistant.capability.Capability
import com.ivi.assistant.capability.CapabilityResult
import com.ivi.assistant.model.AssistantResponse
import com.ivi.assistant.model.CapabilityCall
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GeminiApi {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

data class GeminiRequest(
    val contents: List<GeminiContent>,
    val tools: List<GeminiTool>
)

data class GeminiContent(val role: String, val parts: List<GeminiPart>)
data class GeminiPart(val text: String? = null)
data class GeminiTool(
    @SerializedName("function_declarations") val functionDeclarations: List<GeminiFunctionDef>
)

data class GeminiFunctionDef(
    val name: String,
    val description: String,
    val parameters: GeminiParameters
)

data class GeminiParameters(
    val type: String = "object",
    val properties: Map<String, GeminiProperty>,
    val required: List<String>
)

data class GeminiProperty(
    val type: String,
    val description: String,
    val enum: List<String>? = null
)

data class GeminiResponse(val candidates: List<GeminiCandidate>)
data class GeminiCandidate(val content: GeminiResponseContent)
data class GeminiResponseContent(val parts: List<GeminiResponsePart>)
data class GeminiResponsePart(
    val text: String? = null,
    @SerializedName("functionCall") val functionCall: GeminiFunctionCall? = null
)
data class GeminiFunctionCall(val name: String, val args: Map<String, Any>)

class GeminiEngine(private val apiKey: String) : LLMEngine {

    private val api: GeminiApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(OkHttpClient.Builder().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApi::class.java)
    }

    override suspend fun process(userInput: String, capabilities: List<Capability>): AssistantResponse {
        val tools = listOf(
            GeminiTool(
                functionDeclarations = capabilities.map { cap ->
                    GeminiFunctionDef(
                        name = cap.name,
                        description = cap.description,
                        parameters = GeminiParameters(
                            properties = cap.parameters.associate { param ->
                                param.name to GeminiProperty(
                                    type = param.type,
                                    description = param.description,
                                    enum = param.enum
                                )
                            },
                            required = cap.parameters.filter { it.required }.map { it.name }
                        )
                    )
                }
            )
        )

        val response = api.generateContent(
            model = "gemini-1.5-flash",
            apiKey = apiKey,
            request = GeminiRequest(
                contents = listOf(GeminiContent("user", listOf(GeminiPart(text = userInput)))),
                tools = tools
            )
        )

        val part = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()
            ?: return AssistantResponse("응답을 받지 못했습니다")

        val fc = part.functionCall
        if (fc != null) {
            val capability = capabilities.find { it.name == fc.name }
            if (capability != null) {
                val result = capability.execute(fc.args)
                return AssistantResponse(
                    text = when (result) {
                        is CapabilityResult.Success -> result.message
                        is CapabilityResult.Failure -> "오류: ${result.error}"
                    },
                    capabilityCall = CapabilityCall(
                        capabilityName = fc.name,
                        args = fc.args,
                        result = result
                    )
                )
            }
        }

        return AssistantResponse(text = part.text ?: "알 수 없는 응답")
    }
}
