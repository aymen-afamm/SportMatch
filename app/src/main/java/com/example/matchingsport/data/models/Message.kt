package com.example.matchingsport.data.models

import com.google.firebase.Timestamp

/**
 * Domain model representing a chat message between two users.
 */
data class Message(
    val messageId: String = "",
    val senderId: String = "",
    val text: String = "",
    val imageUrl: String = "",
    val timestamp: Timestamp? = null,
    val isRead: Boolean = false,
    val syncStatus: String = "pending" // "pending", "sent", "failed"
)

