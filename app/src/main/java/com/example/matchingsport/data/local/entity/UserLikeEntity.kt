package com.example.matchingsport.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a user's like/swipe action.
 */
@Entity(tableName = "user_likes")
data class UserLikeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "",
    val targetUserId: String = "",
    val likeType: String = "like", // "like", "pass", "super-like"
    val timestamp: Long = 0,
    val syncStatus: String = "pending" // "pending", "sent", "failed"
)

