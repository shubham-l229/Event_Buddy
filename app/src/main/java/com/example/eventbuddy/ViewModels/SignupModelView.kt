package com.example.eventbuddy.ViewModels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventbuddy.DataRepo.AuthRepository
import com.example.eventbuddy.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: FirebaseUser?) : AuthState()
    data class Error(val message: String) : AuthState()
}

class SignupViewModel(private val repository: AuthRepository = AuthRepository()) : ViewModel() {

    private val _authState = mutableStateOf<AuthState>(AuthState.Idle)
    val authState: State<AuthState> = _authState

    fun signUp(name: String, email: String, password: String, gender: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                // 1. Create User in Firebase Auth
                val authResult = FirebaseAuth.getInstance()
                    .createUserWithEmailAndPassword(email, password)
                    .await()
                
                val firebaseUser = authResult.user
                if (firebaseUser != null) {
                    // 2. Prepare User object for Firestore
                    val user = User(
                        uid = firebaseUser.uid,
                        name = name,
                        email = email,
                        gender = gender
                    )
                    
                    // 3. Save to Firestore
                    repository.saveUserData(user)
                    
                    // 4. Update state to Success
                    _authState.value = AuthState.Success(firebaseUser)
                } else {
                    _authState.value = AuthState.Error("Signup failed: User is null")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "An unexpected error occurred")
            }
        }
    }

    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }

}
