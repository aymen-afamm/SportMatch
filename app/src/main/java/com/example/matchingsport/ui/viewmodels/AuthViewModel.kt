package com.example.matchingsport.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matchingsport.data.models.AuthState
import com.example.matchingsport.data.repositories.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for authentication-related operations.
 * Manages user registration, login, and authentication state.
 *
 * Communicates with AuthRepository for Firebase operations.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    val authState: LiveData<AuthState> = _authState

    /**
     * Registers a new user with email and password.
     *
     * @param email User's email address
     * @param password User's password
     * @param name User's full name
     */
    fun registerUser(email: String, password: String, name: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                val userId = authRepository.registerWithEmailPassword(email, password, name)
                authRepository.createUserProfile(userId, email, name)
                _authState.value = AuthState.Authenticated(userId)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    /**
     * Logs in user with email and password.
     *
     * @param email User's email address
     * @param password User's password
     */
    fun loginUser(email: String, password: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                val userId = authRepository.loginWithEmailPassword(email, password)
                _authState.value = AuthState.Authenticated(userId)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    /**
     * Signs out the current user.
     */
    fun signOut() {
        authRepository.signOut()
        _authState.value = AuthState.Idle
    }

    /**
     * Gets the current authenticated user's ID.
     */
    fun getCurrentUserId(): String? = authRepository.getCurrentUserId()

    /**
     * Checks if user is currently authenticated.
     */
    fun isUserAuthenticated(): Boolean = authRepository.isUserAuthenticated()

    /**
     * Sends password reset email.
     *
     * @param email User's email address
     */
    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                authRepository.sendPasswordResetEmail(email)
                _authState.value = AuthState.Success("Password reset email sent")
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Failed to send reset email")
            }
        }
    }
}

