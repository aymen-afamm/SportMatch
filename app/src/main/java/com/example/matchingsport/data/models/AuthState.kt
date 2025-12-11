package com.example.matchingsport.data.models

/**
 * Sealed class representing different authentication states in the app.
 * Used by AuthViewModel to communicate auth status to UI.
 */
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
    data class Authenticated(val userId: String) : AuthState()
}

