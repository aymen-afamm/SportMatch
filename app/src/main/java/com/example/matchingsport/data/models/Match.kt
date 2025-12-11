package com.example.matchingsport.data.models

import com.google.firebase.Timestamp

/**
 * Domain model representing a user match (mutual like).
 */
data class Match(
    val matchId: String = "",
    val userIds: List<String> = emptyList(), // [userId1, userId2]
    val createdAt: Timestamp? = null,
    val lastMessage: String = "",
    val lastMessageTime: Timestamp? = null,
    val unreadCount: Map<String, Int> = emptyMap() // {userId: count}
)

