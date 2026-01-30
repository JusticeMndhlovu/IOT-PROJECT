package com.example.iotandmachinelearningmonitoringapp.ui.screens.chatbot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.vertexai.generativeModel
import com.google.firebase.vertexai.ktx.vertexAI
import com.google.firebase.vertexai.type.content
import com.google.firebase.vertexai.type.generationConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatbotViewModel : ViewModel() {

    private val _uiState: MutableStateFlow<ChatbotUiState> = MutableStateFlow(ChatbotUiState())
    val uiState: StateFlow<ChatbotUiState> = _uiState.asStateFlow()

    private val generativeModel = Firebase.vertexAI().generativeModel(
        modelName = "gemini-1.5-flash-latest",
        generationConfig = generationConfig {
            temperature = 0.7f
        }
    )

    fun sendMessage(userMessage: String) {
        // Add user message to UI state for an optimistic update.
        _uiState.update { currentState ->
            currentState.copy(
                messages = currentState.messages + Message(userMessage, "user")
            )
        }

        viewModelScope.launch {
            try {
                // Create the chat history from the current state.
                val chatHistory = _uiState.value.messages.map {
                    content(role = if (it.participant == "user") "user" else "model") { text(it.text) }
                }.toMutableList()

                // Remove the last message from the history, as it's the user's current message
                // and will be sent separately.
                if (chatHistory.isNotEmpty()) {
                    chatHistory.removeLast()
                }

                val chat = generativeModel.startChat(history = chatHistory)

                // Send the user message and get the response.
                val response = chat.sendMessage(userMessage)

                // Add the bot's response to the state.
                response.text?.let {
                    _uiState.update { currentState ->
                        currentState.copy(
                            messages = currentState.messages + Message(it, "assistant")
                        )
                    }
                }

            } catch (e: Exception) {
                // If an error occurs, add an error message.
                _uiState.update { currentState ->
                    currentState.copy(
                        messages = currentState.messages + Message("Error: ${e.message}", "assistant")
                    )
                }
            }
        }
    }
}

data class ChatbotUiState(
    val messages: List<Message> = emptyList()
)

data class Message(
    val text: String,
    val participant: String // "user" or "assistant"
)
