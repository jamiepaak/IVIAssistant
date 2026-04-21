package com.ivi.assistant.capability.impl

import com.ivi.assistant.capability.*

class MakeCallCapability : Capability {
    override val name = "make_call"
    override val description = "연락처 이름 또는 번호로 전화를 겁니다"
    override val category = CapabilityCategory.PHONE
    override val parameters = listOf(
        Parameter("contact", "string", "연락처 이름 또는 전화번호", true)
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val contact = args["contact"]?.toString() ?: return CapabilityResult.Failure("연락처가 필요합니다")
        return CapabilityResult.Success(
            "${contact}에게 전화를 겁니다",
            mapOf("contact" to contact, "action" to "calling")
        )
    }
}

class SendMessageCapability : Capability {
    override val name = "send_message"
    override val description = "연락처에게 문자 메시지를 보냅니다"
    override val category = CapabilityCategory.PHONE
    override val parameters = listOf(
        Parameter("contact", "string", "수신자 이름 또는 번호", true),
        Parameter("message", "string", "보낼 메시지 내용", true)
    )

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val contact = args["contact"]?.toString() ?: return CapabilityResult.Failure("수신자가 필요합니다")
        val message = args["message"]?.toString() ?: return CapabilityResult.Failure("메시지 내용이 필요합니다")
        return CapabilityResult.Success(
            "${contact}에게 메시지를 보냈습니다: \"${message}\"",
            mapOf("contact" to contact, "message" to message)
        )
    }
}

class ReadMessagesCapability : Capability {
    override val name = "read_messages"
    override val description = "읽지 않은 문자 메시지를 읽어줍니다"
    override val category = CapabilityCategory.PHONE
    override val parameters = emptyList<Parameter>()

    override suspend fun execute(args: Map<String, Any>): CapabilityResult {
        val messages = listOf(
            mapOf("from" to "엄마", "content" to "언제 와?", "time" to "5분 전"),
            mapOf("from" to "김철수", "content" to "회의 시간 변경됐어요", "time" to "12분 전")
        )
        return CapabilityResult.Success(
            "읽지 않은 메시지 ${messages.size}개가 있습니다",
            mapOf("messages" to messages)
        )
    }
}
