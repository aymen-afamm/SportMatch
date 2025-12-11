package com.example.matchingsport.data.repositories

import android.content.Context
import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import kotlinx.coroutines.tasks.await
import java.io.File
import javax.inject.Inject

/**
 * Repository for Firebase Storage operations.
 * Handles photo uploads, downloads, and deletions.
 */
class FirebaseStorageRepository @Inject constructor(
    private val firebaseStorage: FirebaseStorage,
    private val context: Context
) {

    /**
     * Uploads a profile photo to Firebase Storage.
     * Path: profile_photos/{userId}/{photoId}.jpg
     *
     * @param userId User's unique ID
     * @param photoFile Compressed photo file to upload
     * @param onProgress Callback for upload progress (0-100)
     * @return Download URL of uploaded photo, or empty string if failed
     */
    suspend fun uploadProfilePhoto(
        userId: String,
        photoFile: File,
        onProgress: (Int) -> Unit
    ): String {
        return try {
            val photoId = System.currentTimeMillis().toString()
            val storagePath = "profile_photos/$userId/$photoId.jpg"
            val fileUri = Uri.fromFile(photoFile)

            val uploadTask = firebaseStorage.reference
                .child(storagePath)
                .putFile(fileUri)

            // Monitor upload progress
            uploadTask.addOnProgressListener { snapshot ->
                val progress = (100 * snapshot.bytesTransferred / snapshot.totalByteCount).toInt()
                onProgress(progress)
            }

            // Wait for upload to complete
            uploadTask.await()

            // Get download URL
            val downloadUrl = firebaseStorage.reference
                .child(storagePath)
                .downloadUrl
                .await()

            downloadUrl.toString()
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    /**
     * Deletes a profile photo from Firebase Storage.
     *
     * @param userId User's unique ID
     * @param photoPath Path to photo (without bucket)
     * @return True if deleted successfully, false otherwise
     */
    suspend fun deleteProfilePhoto(userId: String, photoPath: String): Boolean {
        return try {
            firebaseStorage.reference
                .child(photoPath)
                .delete()
                .await()
            true
        } catch (e: StorageException) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Uploads a chat image to Firebase Storage.
     * Path: chat_images/{matchId}/{messageId}.jpg
     *
     * @param matchId ID of the match/conversation
     * @param imageFile Compressed image file
     * @param onProgress Callback for upload progress (0-100)
     * @return Download URL or empty string if failed
     */
    suspend fun uploadChatImage(
        matchId: String,
        imageFile: File,
        onProgress: (Int) -> Unit
    ): String {
        return try {
            val messageId = System.currentTimeMillis().toString()
            val storagePath = "chat_images/$matchId/$messageId.jpg"
            val fileUri = Uri.fromFile(imageFile)

            val uploadTask = firebaseStorage.reference
                .child(storagePath)
                .putFile(fileUri)

            uploadTask.addOnProgressListener { snapshot ->
                val progress = (100 * snapshot.bytesTransferred / snapshot.totalByteCount).toInt()
                onProgress(progress)
            }

            uploadTask.await()

            firebaseStorage.reference
                .child(storagePath)
                .downloadUrl
                .await()
                .toString()
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    /**
     * Deletes a chat image from Firebase Storage.
     *
     * @param imagePath Path to image
     * @return True if deleted successfully
     */
    suspend fun deleteChatImage(imagePath: String): Boolean {
        return try {
            firebaseStorage.reference.child(imagePath).delete().await()
            true
        } catch (e: StorageException) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Gets the storage reference for a specific path.
     */
    fun getStorageReference(path: String) = firebaseStorage.reference.child(path)
}

