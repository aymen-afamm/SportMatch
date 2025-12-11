package com.example.matchingsport.data.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.*
import javax.inject.Inject

/**
 * Repository for handling Firebase Authentication operations.
 * Manages user registration, login, sign-out, and profile updates.
 */
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    /**
     * Gets the current authenticated user's ID.
     */
    fun getCurrentUserId(): String? = firebaseAuth.currentUser?.uid

    /**
     * Checks if user is currently authenticated.
     */
    fun isUserAuthenticated(): Boolean = firebaseAuth.currentUser != null

    /**
     * Registers a new user with email and password.
     *
     * @param email User's email address
     * @param password User's password (minimum 6 characters)
     * @param name User's full name
     * @return UserId if successful
     * @throws Exception if registration fails
     */
    suspend fun registerWithEmailPassword(
        email: String,
        password: String,
        name: String
    ): String {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user ?: throw Exception("User creation failed")

        // Update user profile with name
        val profileUpdate = UserProfileChangeRequest.Builder()
            .setDisplayName(name)
            .build()
        user.updateProfile(profileUpdate).await()

        return user.uid
    }

    /**
     * Logs in user with email and password.
     *
     * @param email User's email address
     * @param password User's password
     * @return UserId if successful
     * @throws Exception if login fails
     */
    suspend fun loginWithEmailPassword(email: String, password: String): String {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        return result.user?.uid ?: throw Exception("Login failed")
    }

    /**
     * Signs out the current user.
     */
    fun signOut() {
        firebaseAuth.signOut()
    }

    /**
     * Updates user profile in Firestore after registration.
     * Creates a new user document with initial profile data.
     *
     * @param userId User's unique ID
     * @param email User's email
     * @param name User's full name
     */
    suspend fun createUserProfile(
        userId: String,
        email: String,
        name: String
    ) {
        val userProfile = mapOf(
            "uid" to userId,
            "email" to email,
            "name" to name,
            "createdAt" to System.currentTimeMillis(),
            "isVerified" to false,
            "isPhotoVerified" to false,
            "age" to 0,
            "gender" to "",
            "interestedIn" to "",
            "bio" to "",
            "sports" to emptyList<String>(),
            "photos" to emptyList<String>(),
            "latitude" to 0.0,
            "longitude" to 0.0,
            "preferenceAgeMin" to 18,
            "preferenceAgeMax" to 100,
            "preferenceDistanceMax" to 50,
            "preferredSports" to emptyList<String>(),
            "lastActive" to System.currentTimeMillis(),
            "fcmToken" to ""
        )

        firestore.collection("users").document(userId).set(userProfile).await()
    }

    /**
     * Gets the current user's email.
     */
    fun getCurrentUserEmail(): String? = firebaseAuth.currentUser?.email

    /**
     * Sends password reset email.
     *
     * @param email User's email address
     */
    suspend fun sendPasswordResetEmail(email: String) {
        firebaseAuth.sendPasswordResetEmail(email).await()
    }

    /**
     * Checks if user's email is verified.
     */
    fun isEmailVerified(): Boolean = firebaseAuth.currentUser?.isEmailVerified ?: false

    /**
     * Sends email verification to the current user.
     */
    suspend fun sendEmailVerification() {
        firebaseAuth.currentUser?.sendEmailVerification()?.await()
            ?: throw Exception("No current user")
    }
}

