package com.simats.orcare.data.model

data class ChatHistoryRequest(
    val sessionId: String,
    val title: String? = null,
    val messages: List<RemoteChatMessage>
)

data class RemoteChatMessage(
    val text: String,
    val isFromUser: Boolean
)

data class ChatHistoryResponse(
    val success: Boolean,
    val message: String? = null
)

data class RemoteChatSession(
    val _id: String,
    val sessionId: String,
    val title: String,
    val messages: List<RemoteChatMessage>,
    val updatedAt: String
)

data class ChatBotRequest(
    val message: String,
    val history: List<GeminiContent>,
    val sessionId: String
)

data class ChatBotResponse(
    val text: String
)

data class GeminiContent(
    val role: String,
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String
)
