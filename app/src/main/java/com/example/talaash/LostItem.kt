package com.example.talaash

data class LostItem(
    val itemId: String = "",
    val ownerName: String = "",
    val ownerEmail: String = "",
    val place: String = "",
    val imageUri: String = "",
    val description: String = "",
    val timestamp: Long = 0L,
    val status: String = "lost"
)
