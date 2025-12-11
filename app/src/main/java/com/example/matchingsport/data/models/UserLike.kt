package com.example.matchingsport.data.models

import com.google.firebase.Timestamp

/**
 * Domain model representing a user's swipe action (like/pass/super-like).
 */
data class UserLike(
    val likeId: String = "",
    val userId: String = "",
    val targetUserId: String = "",
    val likeType: String = "like", // "like", "pass", "super-like"
    val timestamp: Timestamp? = null
)

