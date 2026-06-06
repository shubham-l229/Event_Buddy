package com.example.eventbuddy.models

data class ProfileUiState(
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val gender: String = "",
    val dob: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val genderError: String? = null,
    val dobError: String? = null
)
