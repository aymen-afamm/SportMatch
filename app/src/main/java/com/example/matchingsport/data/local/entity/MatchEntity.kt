package com.example.matchingsport.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a cached match.
 */
@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey
    val matchId: String,
    val userId1: String = "",
    val userId2: String = "",
    val createdAt: Long = 0,
    val lastMessage: String = "",
    val lastMessageTime: Long = 0,
    val unreadCount: Int = 0
)

