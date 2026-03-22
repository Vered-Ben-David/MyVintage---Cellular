package com.example.myvintage.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _currentUser = MutableLiveData<FirebaseUser?>()
    val currentUser: LiveData<FirebaseUser?> = _currentUser

    private val _authError = MutableLiveData<String?>()
    val authError: LiveData<String?> = _authError

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        _currentUser.value = auth.currentUser
    }

    fun login(email: String, password: String) {
        _authError.value = null

        if (email.isBlank() || password.isBlank()) {
            _authError.value = "Please fill in all fields"
            return
        }

        _isLoading.value = true

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                _currentUser.value = it.user
                _isLoading.value = false
            }
            .addOnFailureListener {
                _authError.value = it.message ?: "Login failed"
                _isLoading.value = false
            }
    }

    fun register(email: String, password: String, name: String) {
        _authError.value = null

        if (email.isBlank() || password.isBlank() || name.isBlank()) {
            _authError.value = "Please fill in all fields"
            return
        }

        _isLoading.value = true

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val user = result.user

                val profileUpdates = userProfileChangeRequest {
                    displayName = name
                }

                user?.updateProfile(profileUpdates)?.addOnCompleteListener {
                    _currentUser.value = user
                    _isLoading.value = false
                }
            }
            .addOnFailureListener {
                _authError.value = it.message ?: "Registration failed"
                _isLoading.value = false
            }
    }

    fun logout() {
        auth.signOut()
        _currentUser.value = null
    }

    fun clearError() {
        _authError.value = null
    }
}