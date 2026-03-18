package com.example.myvintage.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myvintage.api.CloudinaryService
import com.example.myvintage.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class EditProfileViewModel(application: Application) : AndroidViewModel(application) {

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
                Log.e("EditProfile", "Failed to load user: ${it.message}")
                _isLoading.value = false
            }
    }

    fun saveProfile(
        name: String,
        bio: String,
        location: String,
        lat: String,
        lng: String,
        imageUri: Uri? = null
    ) {
        val currentUser = auth.currentUser ?: return
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val imageUrl = if (imageUri != null) {
                    Log.d("EditProfile", "Uploading image to Cloudinary...")
                    val url = CloudinaryService.uploadImage(getApplication(), imageUri)
                    Log.d("EditProfile", "Cloudinary URL: $url")
                    url ?: _user.value?.profileImageUrl ?: ""
                } else {
                    _user.value?.profileImageUrl ?: ""
                }
                saveProfileData(name, bio, location, lat, lng, imageUrl)
            } catch (e: Exception) {
                Log.e("EditProfile", "Error: ${e.message}")
                _isLoading.value = false
            }
        }
    }

    private fun saveProfileData(
        name: String, bio: String, location: String,
        lat: String, lng: String, profileImageUrl: String
    ) {
        val currentUser = auth.currentUser ?: return
        Log.d("EditProfile", "saveProfileData called with imageUrl: $profileImageUrl")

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
                    "lng" to lng,
                    "profileImageUrl" to profileImageUrl
                )

                db.collection("users").document(currentUser.uid)
                    .set(userData)
                    .addOnSuccessListener {
                        Log.d("EditProfile", "Saved successfully!")
                        _isLoading.value = false
                        _isSaved.value = true
                    }
                    .addOnFailureListener {
                        Log.e("EditProfile", "Firestore failed: ${it.message}")
                        _isLoading.value = false
                    }
            }
            .addOnFailureListener {
                Log.e("EditProfile", "Auth update failed: ${it.message}")
                _isLoading.value = false
            }
    }
}