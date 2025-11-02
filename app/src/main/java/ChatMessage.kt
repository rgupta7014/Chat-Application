package com.example.chatapplication

data class ChatMessage(
    val messageId : String ="",
    val senderId: String = "",
    val receiverId: String = "",
    val message: String = "",
    val timestamp: Long = 0
)
