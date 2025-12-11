package com.example.matchingsport.data.models

import com.google.firebase.Timestamp
import java.util.*

/**
 * Domain model representing a user profile in the MatchingSport app.
 * This data class is used throughout the app for user-related operations.
 */
data class User(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val dateOfBirth: Date? = null,
    val age: Int = 0,
    val bio: String = "",
    val gender: String = "", // "male", "female", "other"
    val interestedIn: String = "", // "male", "female", "both"
    val sports: List<String> = emptyList(), // e.g., ["tennis", "basketball"]
    val photos: List<String> = emptyList(), // Firebase Storage URLs
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val preferenceAgeMin: Int = 18,
    val preferenceAgeMax: Int = 100,
    val preferenceDistanceMax: Int = 50, // km
    val preferredSports: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val lastActive: Timestamp? = null,
    val fcmToken: String = "",
    val isVerified: Boolean = false,
    val isPhotoVerified: Boolean = false,
    val isBlocked: Boolean = false
)

