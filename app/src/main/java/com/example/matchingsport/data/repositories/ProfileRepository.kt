package com.example.matchingsport.data.repositories

import com.example.matchingsport.data.models.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Timestamp
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Repository for user profile operations.
 * Handles Firestore CRUD operations for user profiles.
 */
class ProfileRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    /**
     * Saves or updates user profile in Firestore.
     *
     * @param user User object with all profile information
     * @return True if successful, false otherwise
     */
    suspend fun saveUserProfile(user: User): Boolean {
        return try {
            firestore.collection("users")
                .document(user.uid)
                .set(user.toFirestoreMap())
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Gets user profile from Firestore.
     *
     * @param userId User's unique ID
     * @return User object or null if not found
     */
    suspend fun getUserProfile(userId: String): User? {
        return try {
            val doc = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            doc.toObject(User::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Updates specific fields of user profile.
     *
     * @param userId User's unique ID
     * @param updates Map of field names to values
     * @return True if successful
     */
    suspend fun updateUserProfile(userId: String, updates: Map<String, Any>): Boolean {
        return try {
            firestore.collection("users")
                .document(userId)
                .update(updates)
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Adds a photo URL to user's photos array.
     *
     * @param userId User's unique ID
     * @param photoUrl Firebase Storage download URL
     * @return True if successful
     */
    suspend fun addProfilePhoto(userId: String, photoUrl: String): Boolean {
        return try {
            firestore.collection("users")
                .document(userId)
                .update("photos", com.google.firebase.firestore.FieldValue.arrayUnion(photoUrl))
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Removes a photo URL from user's photos array.
     *
     * @param userId User's unique ID
     * @param photoUrl Photo URL to remove
     * @return True if successful
     */
    suspend fun removeProfilePhoto(userId: String, photoUrl: String): Boolean {
        return try {
            firestore.collection("users")
                .document(userId)
                .update("photos", com.google.firebase.firestore.FieldValue.arrayRemove(photoUrl))
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Marks user profile as complete.
     * Called after user completes all profile setup steps.
     *
     * @param userId User's unique ID
     * @return True if successful
     */
    suspend fun markProfileComplete(userId: String): Boolean {
        return try {
            firestore.collection("users")
                .document(userId)
                .update(mapOf(
                    "isProfileComplete" to true,
                    "lastActive" to Timestamp.now()
                ))
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Marks user's photos as verified.
     * Used after photo verification/moderation.
     *
     * @param userId User's unique ID
     * @return True if successful
     */
    suspend fun markPhotosVerified(userId: String): Boolean {
        return try {
            firestore.collection("users")
                .document(userId)
                .update("isPhotoVerified" to true)
                .await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Searches for users based on criteria (Phase 3).
     * Filters by gender preference, age range, distance, sports.
     */
    suspend fun searchUsers(
        currentUserId: String,
        interestedGender: String,
        ageMin: Int,
        ageMax: Int,
        maxDistance: Int,
        sports: List<String>
    ): List<User> {
        // TODO: Implement in Phase 3 with proper geohashing
        return emptyList()
    }

    /**
     * Helper function to convert User to Firestore map.
     */
    private fun User.toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "uid" to this.uid,
            "email" to this.email,
            "name" to this.name,
            "dateOfBirth" to this.dateOfBirth?.let { Timestamp(it) },
            "age" to this.age,
            "bio" to this.bio,
            "gender" to this.gender,
            "interestedIn" to this.interestedIn,
            "sports" to this.sports,
            "photos" to this.photos,
            "latitude" to this.latitude,
            "longitude" to this.longitude,
            "preferenceAgeMin" to this.preferenceAgeMin,
            "preferenceAgeMax" to this.preferenceAgeMax,
            "preferenceDistanceMax" to this.preferenceDistanceMax,
            "preferredSports" to this.preferredSports,
            "createdAt" to this.createdAt ?: Timestamp.now(),
            "lastActive" to Timestamp.now(),
            "fcmToken" to this.fcmToken,
            "isVerified" to this.isVerified,
            "isPhotoVerified" to this.isPhotoVerified,
            "isProfileComplete" to this.isProfileComplete ||
                (this.bio.isNotEmpty() && this.gender.isNotEmpty() &&
                 this.interestedIn.isNotEmpty() && this.sports.isNotEmpty())
        )
    }
}

