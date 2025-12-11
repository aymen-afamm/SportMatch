package com.example.matchingsport.utils

import android.text.TextUtils
import android.util.Patterns

/**
 * Utility class for form validation.
 * Provides methods to validate user inputs like email, password, name, etc.
 */
object ValidationUtil {

    /**
     * Validates email format.
     */
    fun isValidEmail(email: String): Boolean {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Validates password (minimum 6 characters).
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    /**
     * Validates name (non-empty, at least 2 characters).
     */
    fun isValidName(name: String): Boolean {
        return name.trim().length >= 2
    }

    /**
     * Validates bio (maximum 500 characters).
     */
    fun isValidBio(bio: String): Boolean {
        return bio.length <= 500
    }

    /**
     * Validates age (18-100).
     */
    fun isValidAge(age: Int): Boolean {
        return age >= 18 && age <= 100
    }

    /**
     * Validates distance preference (1-100 km).
     */
    fun isValidDistance(distance: Int): Boolean {
        return distance >= 1 && distance <= 100
    }

    /**
     * Checks if sports list is not empty.
     */
    fun isValidSports(sports: List<String>): Boolean {
        return sports.isNotEmpty()
    }

    /**
     * Validates gender selection.
     */
    fun isValidGender(gender: String): Boolean {
        return gender in listOf("male", "female", "other")
    }

    /**
     * Validates interestedIn selection.
     */
    fun isValidInterestedIn(interestedIn: String): Boolean {
        return interestedIn in listOf("male", "female", "both")
    }
}

