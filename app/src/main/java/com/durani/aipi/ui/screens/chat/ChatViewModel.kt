package com.durani.aipi.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.durani.aipi.data.local.dao.ChatDao
import com.durani.aipi.data.local.entity.ChatMessageEntity
import com.durani.aipi.data.repository.AiRepository
import com.durani.aipi.domain.model.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatDao: ChatDao,
    private val aiRepository: AiRepository
) : ViewModel() {

    val messages: Flow<List<ChatMessage>> = chatDao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val userMessage = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                role = ChatMessage.Role.USER.name,
                content = text,
                timestamp = System.currentTimeMillis()
            )
            chatDao.insert(userMessage)
            _isTyping.value = true

            val conversationId = UUID.randomUUID().toString()
            val aiResult = aiRepository.chat(text, conversationId)
            
            val replyText = if (aiResult.isSuccess && !aiResult.getOrNull()?.reply.isNullOrBlank()) {
                aiResult.getOrNull()!!.reply
            } else {
                "Hello! I am Durani AI. I can help you with Facebook Page strategy, post captions, viral video ideas, and schedule automation."
            }

            val aiMessage = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                role = ChatMessage.Role.ASSISTANT.name,
                content = replyText,
                timestamp = System.currentTimeMillis()
            )
            chatDao.insert(aiMessage)
            _isTyping.value = false
        }
    }
}

private fun ChatMessageEntity.toDomain() = ChatMessage(
    id = id,
    role = ChatMessage.Role.valueOf(role),
    content = content,
    timestamp = timestamp
)
