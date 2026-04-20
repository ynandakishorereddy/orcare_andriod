package com.simats.orcare.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.simats.orcare.data.ChatMessage
import com.simats.orcare.data.api.RetrofitClient
import com.simats.orcare.data.model.ChatBotRequest
import com.simats.orcare.data.model.GeminiContent
import com.simats.orcare.data.model.GeminiPart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.UnknownHostException

class ChatbotViewModel(application: Application) : AndroidViewModel(application) {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _generatingMessage = MutableStateFlow<String?>(null)
    val generatingMessage: StateFlow<String?> = _generatingMessage.asStateFlow()

    // Full conversation history for Gemini (backend format)
    private val history = mutableListOf<GeminiContent>()

    private var currentSessionId: String = ""

    init { startNewSession() }

    fun startNewSession() {
        currentSessionId = "session-${System.currentTimeMillis()}-${java.util.UUID.randomUUID().toString().substring(0, 8)}"
        _messages.value = emptyList()
        history.clear()
        // Note: System prompt is handled by backend systemInstruction
    }

    fun sendMessage(text: String) {
        if (_generatingMessage.value != null) return
        viewModelScope.launch {
            addMessageLocally(text, isFromUser = true)
            processResponse(text)
        }
    }

    fun sendSymptomQuery(symptom: String) {
        if (_generatingMessage.value != null) return
        viewModelScope.launch {
            val q = "I have a concern about: $symptom. What are the common causes, symptoms, and home remedies?"
            addMessageLocally(q, isFromUser = true)
            processResponse(q)
        }
    }

    private fun addMessageLocally(text: String, isFromUser: Boolean) {
        _messages.value = _messages.value + ChatMessage(text = text, isFromUser = isFromUser)
    }

    private suspend fun processResponse(query: String) {
        _generatingMessage.value = "..."
        try {
            val response = withContext(Dispatchers.IO) {
                val api = RetrofitClient.getInstance()
                val request = ChatBotRequest(
                    message = query,
                    history = history.toList(),
                    sessionId = currentSessionId
                )
                api.askChatbot(request)
            }

            if (response.isSuccessful && response.body() != null) {
                val responseText = response.body()?.text ?: ""
                
                // Add to history for subsequent turns
                history.add(GeminiContent(role = "user", parts = listOf(GeminiPart(query))))
                history.add(GeminiContent(role = "model", parts = listOf(GeminiPart(responseText))))
                
                addMessageLocally(responseText.trim(), isFromUser = false)
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e("ChatbotVM", "API Error: $errorBody")
                addMessageLocally("I couldn't generate a response. Please try again.", false)
            }
        } catch (e: Exception) {
            Log.e("ChatbotVM", "Communication error", e)
            addMessageLocally(friendlyError(e), false)
        } finally {
            _generatingMessage.value = null
        }
    }

    private fun friendlyError(e: Exception): String {
        val msg = e.message ?: ""
        Log.e("ChatbotVM", "Error: $msg", e)
        return when {
            e is UnknownHostException -> "📡 No internet connection. Please check your network."
            msg.contains("400") -> "⚠️ Invalid request. (400)"
            msg.contains("401") || msg.contains("403") -> "⚠️ Authentication issue. Please log in again."
            msg.contains("429") -> "⚠️ Rate limit reached. Please wait a bit."
            msg.contains("500") -> "⚠️ Server error. We're working on it."
            msg.contains("connect", ignoreCase = true) ||
            msg.contains("timeout", ignoreCase = true) -> "📡 Connection timed out. Check your internet."
            else -> "⚠️ AI Assistant error: ${e.javaClass.simpleName}"
        }
    }
}
