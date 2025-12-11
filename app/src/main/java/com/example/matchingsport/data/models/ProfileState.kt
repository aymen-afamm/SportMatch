package com.example.matchingsport.data.models

import android.net.Uri

/**
 * State data class for profile management.
 * Manages the complete state of the profile creation/editing flow.
 */
data class ProfileState(
    val isLoading: Boolean = false,
    val bio: String = "",
    val gender: String = "", // "male", "female", "other"
    val interestedIn: String = "", // "male", "female", "both"
    val selectedSports: List<String> = emptyList(),
    val photos: List<Uri> = emptyList(),
    val uploadProgress: Int = 0,
    val error: String? = null,
    val success: Boolean = false,
    val dateOfBirth: Long = 0, // timestamp
    val age: Int = 0,
    val preferenceAgeMin: Int = 18,
    val preferenceAgeMax: Int = 100,
    val preferenceDistanceMax: Int = 50, // km
    val preferredSports: List<String> = emptyList(),
    val locationSharingEnabled: Boolean = true
)

