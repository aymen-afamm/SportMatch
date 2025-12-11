package com.example.matchingsport.ui.viewmodels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matchingsport.data.models.ProfileState
import com.example.matchingsport.data.models.User
import com.example.matchingsport.data.repositories.FirebaseStorageRepository
import com.example.matchingsport.data.repositories.ProfileRepository
import com.example.matchingsport.utils.Constants
import com.example.matchingsport.utils.ImageCompressionUtil
import com.example.matchingsport.utils.ValidationUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

/**
 * ViewModel for profile management operations.
 * Handles profile creation, editing, and photo uploads.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val storageRepository: FirebaseStorageRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _profileState = MutableLiveData<ProfileState>(ProfileState())
    val profileState: LiveData<ProfileState> = _profileState

    /**
     * Sets date of birth and calculates age.
     */
    fun setDateOfBirth(dateOfBirthMillis: Long) {
        val age = calculateAge(dateOfBirthMillis)
        val currentState = _profileState.value ?: ProfileState()
        _profileState.value = currentState.copy(
            dateOfBirth = dateOfBirthMillis,
            age = age
        )
    }

    /**
     * Calculates age from timestamp.
     */
    private fun calculateAge(dateOfBirthMillis: Long): Int {
        val dob = Calendar.getInstance().apply { timeInMillis = dateOfBirthMillis }
        val today = Calendar.getInstance()
        var age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)

        if (today.get(Calendar.MONTH) < dob.get(Calendar.MONTH) ||
            (today.get(Calendar.MONTH) == dob.get(Calendar.MONTH) &&
             today.get(Calendar.DAY_OF_MONTH) < dob.get(Calendar.DAY_OF_MONTH))
        ) {
            age--
        }

        return age
    }

    /**
     * Validates age (must be 18+).
     */
    fun validateAge(): Boolean {
        val state = _profileState.value ?: ProfileState()
        return if (!ValidationUtil.isValidAge(state.age)) {
            _profileState.value = state.copy(error = "You must be at least 18 years old")
            false
        } else {
            _profileState.value = state.copy(error = null)
            true
        }
    }

    /**
     * Adds a photo URI to the list of selected photos.
     */
    fun addPhoto(uri: Uri) {
        val currentState = _profileState.value ?: ProfileState()
        if (currentState.photos.size >= Constants.MAX_PROFILE_PHOTOS) {
            _profileState.value = currentState.copy(
                error = "Maximum ${Constants.MAX_PROFILE_PHOTOS} photos allowed"
            )
            return
        }

        val newPhotos = currentState.photos.toMutableList()
        newPhotos.add(uri)
        _profileState.value = currentState.copy(photos = newPhotos, error = null)
    }

    /**
     * Removes a photo from selected photos.
     */
    fun removePhoto(uri: Uri) {
        val currentState = _profileState.value ?: ProfileState()
        val newPhotos = currentState.photos.toMutableList()
        newPhotos.remove(uri)
        _profileState.value = currentState.copy(photos = newPhotos)
    }

    /**
     * Uploads all selected photos to Firebase Storage.
     */
    fun uploadPhotos(userId: String) {
        val currentState = _profileState.value ?: ProfileState()

        // Validate at least one photo
        if (currentState.photos.isEmpty()) {
            _profileState.value = currentState.copy(
                error = "Please select at least one photo"
            )
            return
        }

        viewModelScope.launch {
            _profileState.value = currentState.copy(isLoading = true, error = null)

            try {
                val uploadedUrls = mutableListOf<String>()

                currentState.photos.forEachIndexed { index, photoUri ->
                    // Compress image
                    val compressedFile = ImageCompressionUtil.compressImage(
                        context,
                        photoUri,
                        quality = 80,
                        maxWidth = 1080,
                        maxHeight = 1080
                    )

                    // Upload to Firebase Storage
                    val downloadUrl = storageRepository.uploadProfilePhoto(
                        userId,
                        compressedFile
                    ) { progress ->
                        // Update progress for last photo being uploaded
                        val totalProgress = ((index * 100 + progress) / currentState.photos.size)
                        _profileState.value = _profileState.value?.copy(uploadProgress = totalProgress)
                    }

                    if (downloadUrl.isNotEmpty()) {
                        uploadedUrls.add(downloadUrl)
                        // Save URL to Firestore
                        profileRepository.addProfilePhoto(userId, downloadUrl)
                    } else {
                        throw Exception("Failed to upload photo ${index + 1}")
                    }

                    // Clean up compressed file
                    compressedFile.delete()
                }

                _profileState.value = currentState.copy(
                    isLoading = false,
                    uploadProgress = 100,
                    success = true,
                    error = null
                )
            } catch (e: Exception) {
                _profileState.value = currentState.copy(
                    isLoading = false,
                    error = "Failed to upload photos: ${e.message}"
                )
            }
        }
    }

    /**
     * Updates bio text.
     */
    fun setBio(bio: String) {
        if (bio.length <= Constants.MAX_BIO_LENGTH) {
            val currentState = _profileState.value ?: ProfileState()
            _profileState.value = currentState.copy(bio = bio)
        }
    }

    /**
     * Sets gender selection.
     */
    fun setGender(gender: String) {
        if (ValidationUtil.isValidGender(gender)) {
            val currentState = _profileState.value ?: ProfileState()
            _profileState.value = currentState.copy(gender = gender)
        }
    }

    /**
     * Sets interested-in preference.
     */
    fun setInterestedIn(interestedIn: String) {
        if (ValidationUtil.isValidInterestedIn(interestedIn)) {
            val currentState = _profileState.value ?: ProfileState()
            _profileState.value = currentState.copy(interestedIn = interestedIn)
        }
    }

    /**
     * Adds a sport to selected sports list.
     */
    fun addSport(sport: String) {
        val currentState = _profileState.value ?: ProfileState()
        val newSports = currentState.selectedSports.toMutableList()
        if (!newSports.contains(sport)) {
            newSports.add(sport)
            _profileState.value = currentState.copy(selectedSports = newSports)
        }
    }

    /**
     * Removes a sport from selected sports list.
     */
    fun removeSport(sport: String) {
        val currentState = _profileState.value ?: ProfileState()
        val newSports = currentState.selectedSports.toMutableList()
        newSports.remove(sport)
        _profileState.value = currentState.copy(selectedSports = newSports)
    }

    /**
     * Sets preference age minimum.
     */
    fun setPreferenceAgeMin(ageMin: Int) {
        val currentState = _profileState.value ?: ProfileState()
        if (ageMin >= 18 && ageMin <= currentState.preferenceAgeMax) {
            _profileState.value = currentState.copy(preferenceAgeMin = ageMin)
        }
    }

    /**
     * Sets preference age maximum.
     */
    fun setPreferenceAgeMax(ageMax: Int) {
        val currentState = _profileState.value ?: ProfileState()
        if (ageMax <= 100 && ageMax >= currentState.preferenceAgeMin) {
            _profileState.value = currentState.copy(preferenceAgeMax = ageMax)
        }
    }

    /**
     * Sets preference distance maximum.
     */
    fun setPreferenceDistance(distance: Int) {
        if (ValidationUtil.isValidDistance(distance)) {
            val currentState = _profileState.value ?: ProfileState()
            _profileState.value = currentState.copy(preferenceDistanceMax = distance)
        }
    }

    /**
     * Adds a sport to preferred sports list.
     */
    fun addPreferredSport(sport: String) {
        val currentState = _profileState.value ?: ProfileState()
        val newSports = currentState.preferredSports.toMutableList()
        if (!newSports.contains(sport)) {
            newSports.add(sport)
            _profileState.value = currentState.copy(preferredSports = newSports)
        }
    }

    /**
     * Removes a sport from preferred sports list.
     */
    fun removePreferredSport(sport: String) {
        val currentState = _profileState.value ?: ProfileState()
        val newSports = currentState.preferredSports.toMutableList()
        newSports.remove(sport)
        _profileState.value = currentState.copy(preferredSports = newSports)
    }

    /**
     * Sets location sharing preference.
     */
    fun setLocationSharing(enabled: Boolean) {
        val currentState = _profileState.value ?: ProfileState()
        _profileState.value = currentState.copy(locationSharingEnabled = enabled)
    }

    /**
     * Validates complete profile before saving.
     */
    fun validateProfile(): Boolean {
        val state = _profileState.value ?: ProfileState()

        return when {
            state.dateOfBirth == 0L -> {
                _profileState.value = state.copy(error = "Please set your birth date")
                false
            }
            state.age < 18 -> {
                _profileState.value = state.copy(error = "You must be at least 18 years old")
                false
            }
            state.bio.isEmpty() -> {
                _profileState.value = state.copy(error = "Please enter a bio")
                false
            }
            state.gender.isEmpty() -> {
                _profileState.value = state.copy(error = "Please select your gender")
                false
            }
            state.interestedIn.isEmpty() -> {
                _profileState.value = state.copy(error = "Please select who you're interested in")
                false
            }
            state.selectedSports.isEmpty() -> {
                _profileState.value = state.copy(error = "Please select at least one sport")
                false
            }
            state.photos.isEmpty() -> {
                _profileState.value = state.copy(error = "Please upload at least one photo")
                false
            }
            else -> {
                _profileState.value = state.copy(error = null)
                true
            }
        }
    }

    /**
     * Saves complete profile to Firestore.
     */
    fun saveProfile(userId: String) {
        if (!validateProfile()) return

        val state = _profileState.value ?: ProfileState()
        viewModelScope.launch {
            try {
                _profileState.value = state.copy(isLoading = true)

                val user = User(
                    uid = userId,
                    email = "", // Already in Firestore from auth
                    name = "", // Already in Firestore from auth
                    dateOfBirth = Date(state.dateOfBirth),
                    age = state.age,
                    bio = state.bio,
                    gender = state.gender,
                    interestedIn = state.interestedIn,
                    sports = state.selectedSports,
                    preferenceAgeMin = state.preferenceAgeMin,
                    preferenceAgeMax = state.preferenceAgeMax,
                    preferenceDistanceMax = state.preferenceDistanceMax,
                    preferredSports = state.preferredSports,
                    isPhotoVerified = false,
                    isVerified = false
                )

                if (profileRepository.saveUserProfile(user)) {
                    profileRepository.markProfileComplete(userId)
                    _profileState.value = state.copy(
                        isLoading = false,
                        success = true,
                        error = null
                    )
                } else {
                    throw Exception("Failed to save profile")
                }
            } catch (e: Exception) {
                _profileState.value = state.copy(
                    isLoading = false,
                    error = "Error saving profile: ${e.message}"
                )
            }
        }
    }

    /**
     * Clears error message.
     */
    fun clearError() {
        val currentState = _profileState.value ?: ProfileState()
        _profileState.value = currentState.copy(error = null)
    }
}

