package com.example.talaash


data class ChatMessage(
    val senderEmail: String,
    val senderName: String,
    val message: String,
    val timestamp: Long
)
