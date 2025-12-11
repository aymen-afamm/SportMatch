package com.example.matchingsport.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

/**
 * Room entity representing cached user data.
 * Synced with Firestore whenever user profile is updated.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val uid: String,
    val email: String = "",
    val name: String = "",
    val dateOfBirth: Long = 0, // timestamp
    val age: Int = 0,
    val bio: String = "",
    val gender: String = "",
    val interestedIn: String = "",
    val sports: String = "", // JSON string
    val photos: String = "", // JSON string (list of URLs)
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val preferenceAgeMin: Int = 18,
    val preferenceAgeMax: Int = 100,
    val preferenceDistanceMax: Int = 50,
    val preferredSports: String = "", // JSON string
    val createdAt: Long = 0,
    val lastActive: Long = 0,
    val fcmToken: String = "",
    val isVerified: Boolean = false,
    val isPhotoVerified: Boolean = false
)

