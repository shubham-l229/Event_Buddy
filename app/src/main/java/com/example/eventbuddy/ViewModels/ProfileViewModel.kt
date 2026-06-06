package com.example.eventbuddy.ViewModels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventbuddy.DataRepo.AuthRepository
import com.example.eventbuddy.models.ProfileUiState
import com.example.eventbuddy.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(private val authRepository: AuthRepository = AuthRepository()) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        val currentUser = authRepository.getCurrentUser()
        currentUser?.let { user ->
            _uiState.update { it.copy(email = user.email ?: "") }
            viewModelScope.launch {
                try {
                    val userData = authRepository.getUserData(user.uid)
                    if (userData != null) {
                        Log.d("ProfileViewModel", "User data loaded successfully: $userData")
                        _uiState.update {
                            it.copy(
                                username = userData.name,
                                phone = userData.phone,
                                gender = userData.gender,
                                dob = userData.dob
                            )
                        }
                    } else {
                        Log.d("ProfileViewModel", "No user data found in Firestore for UID: ${user.uid}")
                    }
                } catch (e: Exception) {
                    Log.e("ProfileViewModel", "Error loading user profile: ${e.message}")
                }
            }
        } ?: run {
            Log.d("ProfileViewModel", "No current user authenticated")
        }
    }

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, usernameError = null) }
    }

    fun onPhoneChange(value: String) {
        _uiState.update { it.copy(phone = value, phoneError = null) }
    }

    fun onGenderChange(value: String) {
        _uiState.update { it.copy(gender = value, genderError = null) }
    }

    fun onDobChange(value: String) {
        _uiState.update { it.copy(dob = value, dobError = null) }
    }

    private fun validateFields(): Boolean {
        var isValid = true
        val currentState = _uiState.value

        val usernameError = if (currentState.username.isBlank()) "Username cannot be empty"
        else if (currentState.username.length < 3) "Username too short"
        else null

        val phoneError = if (currentState.phone.isBlank()) "Phone cannot be empty"
        else if (currentState.phone.length < 10) "Invalid phone number"
        else null

        val genderError = if (currentState.gender.isBlank()) "Please specify gender" else null
        val dobError = if (currentState.dob.isBlank()) "Date of Birth is required" else null

        if (usernameError != null || phoneError != null || genderError != null || dobError != null) {
            isValid = false
        }

        _uiState.update {
            it.copy(
                usernameError = usernameError,
                phoneError = phoneError,
                genderError = genderError,
                dobError = dobError
            )
        }

        return isValid
    }

    fun saveProfile() {
        if (validateFields()) {
            val currentUser = authRepository.getCurrentUser()
            currentUser?.let { firebaseUser ->
                val state = _uiState.value
                val updatedUser = User(
                    uid = firebaseUser.uid,
                    name = state.username,
                    email = state.email,
                    phone = state.phone,
                    gender = state.gender,
                    dob = state.dob
                )
                viewModelScope.launch {
                    try {
                        val result = authRepository.saveUserData(updatedUser)
                        if (result.isSuccess) {
                            Log.d("ProfileViewModel", "Profile saved successfully")
                        } else {
                            Log.e("ProfileViewModel", "Failed to save profile: ${result.exceptionOrNull()?.message}")
                        }
                    } catch (e: Exception) {
                        Log.e("ProfileViewModel", "Error saving profile: ${e.message}")
                    }
                }
            }
        }
    }

    fun logout(onLogoutSuccess: () -> Unit) {
        authRepository.logout()
        onLogoutSuccess()
    }
}
