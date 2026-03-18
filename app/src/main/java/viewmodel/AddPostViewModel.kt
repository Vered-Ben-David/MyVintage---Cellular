package com.example.myvintage.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myvintage.local.AppDatabase
import com.example.myvintage.model.Post
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import java.util.UUID

class AddPostViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val postDao = AppDatabase.getInstance(application).postDao()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _postAdded = MutableLiveData<Boolean>()
    val postAdded: LiveData<Boolean> = _postAdded

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun addPost(
        title: String,
        description: String,
        price: Double,
        category: String,
        condition: String,
        location: String,
        imageUri: Uri?,
        lat: String = "",
        lng: String = ""
    ) {
        if (title.isBlank() || category.isBlank() || condition.isBlank()) {
            _error.value = "Please fill in all required fields"
            return
        }

        _isLoading.value = true
        val currentUser = auth.currentUser

        if (imageUri != null) {
            uploadImageAndSavePost(
                title, description, price, category,
                condition, location, imageUri, currentUser?.uid ?: "", lat, lng
            )
        } else {
            savePost(
                title, description, price, category,
                condition, location, "", currentUser?.uid ?: "", lat, lng
            )
        }
    }

    private fun uploadImageAndSavePost(
        title: String, description: String, price: Double,
        category: String, condition: String, location: String,
        imageUri: Uri, userId: String, lat: String, lng: String
    ) {
        val imageRef = storage.reference.child("posts/${UUID.randomUUID()}.jpg")

        imageRef.putFile(imageUri)
            .addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener { url ->
                    savePost(title, description, price, category,
                        condition, location, url.toString(), userId, lat, lng)
                }
            }
            .addOnFailureListener {
                _error.value = it.message
                _isLoading.value = false
            }
    }

    private fun savePost(
        title: String, description: String, price: Double,
        category: String, condition: String, location: String,
        imageUrl: String, userId: String, lat: String, lng: String
    ) {
        val postId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val post = Post(
            id = postId,
            userId = userId,
            userName = auth.currentUser?.displayName ?: "",
            title = title,
            description = description,
            price = price,
            category = category,
            condition = condition,
            location = location,
            lat = lat,
            lng = lng,
            imageUrl = imageUrl,
            createdAt = now,
            lastUpdated = now
        )

        db.collection("posts").document(postId)
            .set(post)
            .addOnSuccessListener {
                viewModelScope.launch {
                    postDao.insertPost(post)
                    _isLoading.value = false
                    _postAdded.value = true
                }
            }
            .addOnFailureListener {
                _error.value = it.message
                _isLoading.value = false
            }
    }
}