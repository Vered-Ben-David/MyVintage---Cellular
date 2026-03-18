package com.example.myvintage.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myvintage.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class EditProfileViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isSaved = MutableLiveData<Boolean>()
    val isSaved: LiveData<Boolean> = _isSaved

    fun loadUserData() {
        val currentUser = auth.currentUser ?: return
        _isLoading.value = true

        db.collection("users").document(currentUser.uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    _user.value = doc.toObject(User::class.java)
                } else {
                    _user.value = User(
                        id = currentUser.uid,
                        name = currentUser.displayName ?: "",
                        email = currentUser.email ?: ""
                    )
                }
                _isLoading.value = false
            }
            .addOnFailureListener {
                _isLoading.value = false
            }
    }

    fun saveProfile(name: String, bio: String, location: String, lat: String, lng: String) {
        val currentUser = auth.currentUser ?: return
        _isLoading.value = true

        val profileUpdates = userProfileChangeRequest {
            displayName = name
        }

        currentUser.updateProfile(profileUpdates)
            .addOnSuccessListener {
                val userData = mapOf(
                    "id" to currentUser.uid,
                    "name" to name,
                    "email" to currentUser.email,
                    "bio" to bio,
                    "location" to location,
                    "lat" to lat,
                    "lng" to lng
                )

                db.collection("users").document(currentUser.uid)
                    .set(userData)
                    .addOnSuccessListener {
                        _isLoading.value = false
                        _isSaved.value = true
                    }
                    .addOnFailureListener {
                        _isLoading.value = false
                    }
            }
            .addOnFailureListener {
                _isLoading.value = false
            }
    }
}