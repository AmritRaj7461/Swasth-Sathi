package com.example.swasthsathi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@HiltViewModel
class ChatbotViewModel @Inject constructor() : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping.asStateFlow()

    init {
        // Send initial greeting with menu
        _messages.value = listOf(
            ChatMessage(
                text = "Hello! I'm your SwasthSathi AI Assistant.\n\nPlease reply with a number or keyword for help:\n1. How do I sync data?\n2. Register a new patient\n3. Mark a patient as pregnant\n4. Using the app offline\n5. Reset password",
                isUser = false
            )
        )
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        // Add user message
        val userMsg = ChatMessage(text = text, isUser = true)
        _messages.value = _messages.value + userMsg

        // Simulate network delay and bot typing
        viewModelScope.launch {
            _isTyping.value = true
            delay(1000) // Simulate typing delay
            
            val responseText = generateResponse(text)
            
            val botMsg = ChatMessage(text = responseText, isUser = false)
            _messages.value = _messages.value + botMsg
            _isTyping.value = false
        }
    }

    private fun generateResponse(query: String): String {
        val lowerQuery = query.lowercase().trim()
        val baseResponse = when {
            lowerQuery == "1" || lowerQuery.contains("sync") -> 
                "To sync data, tap the 'Sync Now' button on the Dashboard. It will immediately push all pending records to the server and update their status to 'Synced' (green checkmark)."
            lowerQuery == "2" || lowerQuery.contains("register") || lowerQuery.contains("add patient") -> 
                "Tap the '+' button or 'Add Patient' on the Dashboard. Fill in the required details, select their current disease/status, and save. The record will be queued for syncing."
            lowerQuery == "3" || lowerQuery.contains("pregnant") || lowerQuery.contains("anc") -> 
                "When adding or editing a Female patient, an 'Is Pregnant (ANC)' toggle will appear at the bottom of the form. Switch it on to mark them as an ANC case."
            lowerQuery == "4" || lowerQuery.contains("offline") -> 
                "Yes! SwasthSathi works completely offline. All patients you add will be saved locally and marked as 'Pending sync' (orange). You can sync them later when you have an internet connection."
            lowerQuery == "5" || lowerQuery.contains("password") || lowerQuery.contains("reset") -> 
                "If you need to change your password, please contact your block supervisor or administrator. The app requires your worker ID and secure password to log in."
            lowerQuery.contains("hello") || lowerQuery.contains("hi") ->
                "Hello there! Check the menu below and let me know which number you need help with."
            else -> 
                "I'm sorry, I didn't quite catch that."
        }
        
        return "$baseResponse\n\nDo you need help with anything else?\n1. How do I sync data?\n2. Register a new patient\n3. Mark a patient as pregnant\n4. Using the app offline\n5. Reset password"
    }
}
