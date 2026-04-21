package com.ivi.assistant.llm

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.ivi.assistant.capability.Capability
import com.ivi.assistant.capability.CapabilityResult
import com.ivi.assistant.model.AssistantResponse
import com.ivi.assistant.model.CapabilityCall
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OpenAIApi {
    @POST("v1/chat/completions")
    suspend fun chatCompletion(
        @Header("Authorization") auth: String,
        @Body request: ChatRequest
    ): ChatResponse
}

data class ChatRequest(
    val model: String = "gpt-4o-mini",
    val messages: List<Message>,
    val tools: List<Tool>,
    @SerializedName("tool_choice") val toolChoice: String = "auto"
)

data class Message(val role: String, val content: String)

data class Tool(
    val type: String = "function",
    val function: FunctionDef
)

data class FunctionDef(
    val name: String,
    val description: String,
    val parameters: FunctionParameters
)

data class FunctionParameters(
    val type: String = "object",
    val properties: Map<String, PropertyDef>,
    val required: List<String>
)

data class PropertyDef(
    val type: String,
    val description: String,
    val enum: List<String>? = null
)

data class ChatResponse(val choices: List<Choice>)
data class Choice(val message: ResponseMessage)
data class ResponseMessage(
    val role: String,
    val content: String?,
    @SerializedName("tool_calls") val toolCalls: List<ToolCall>?
)
data class ToolCall(
    val id: String,
    val function: FunctionCall
)
data class FunctionCall(val name: String, val arguments: String)

class OpenAIEngine(private val apiKey: String) : LLMEngine {

    private val api: OpenAIApi by lazy {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder().addInterceptor(logging).build()
        Retrofit.Builder()
            .baseUrl("https://api.openai.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenAIApi::class.java)
    }

    private val gson = Gson()

    override suspend fun process(userInput: String, capabilities: List<Capability>): AssistantResponse {
        val tools = capabilities.map { cap ->
            Tool(
                function = FunctionDef(
                    name = cap.name,
                    description = cap.description,
                    parameters = FunctionParameters(
                        properties = cap.parameters.associate { param ->
                            param.name to PropertyDef(
                                type = param.type,
                                description = param.description,
                                enum = param.enum
                            )
                        },
                        required = cap.parameters.filter { it.required }.map { it.name }
                    )
                )
            )
        }

        val systemPrompt = """당신은 차량 IVI(In-Vehicle Infotainment) AI 어시스턴트입니다.
            |사용자의 한국어 명령을 분석하여 적절한 차량 기능을 호출하세요.
            |항상 한국어로 응답하세요.""".trimMargin()

        val response = api.chatCompletion(
            auth = "Bearer $apiKey",
            request = ChatRequest(
                messages = listOf(
                    Message("system", systemPrompt),
                    Message("user", userInput)
                ),
                tools = tools
            )
        )

        val message = response.choices.firstOrNull()?.message
            ?: return AssistantResponse("응답을 받지 못했습니다")

        val toolCall = message.toolCalls?.firstOrNull()
        if (toolCall != null) {
            val capability = capabilities.find { it.name == toolCall.function.name }
            if (capability != null) {
                @Suppress("UNCHECKED_CAST")
                val args = gson.fromJson(toolCall.function.arguments, Map::class.java) as Map<String, Any>
                val result = capability.execute(args)
                return AssistantResponse(
                    text = when (result) {
                        is CapabilityResult.Success -> result.message
                        is CapabilityResult.Failure -> "오류: ${result.error}"
                    },
                    capabilityCall = CapabilityCall(
                        capabilityName = toolCall.function.name,
                        args = args,
                        result = result
                    )
                )
            }
        }

        return AssistantResponse(text = message.content ?: "알 수 없는 응답")
    }
}
