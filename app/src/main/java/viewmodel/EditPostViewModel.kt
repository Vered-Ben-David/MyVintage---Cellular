package com.example.myvintage.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myvintage.local.AppDatabase
import com.example.myvintage.model.Post
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import java.util.UUID

class EditPostViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val postDao = AppDatabase.getInstance(application).postDao()

    private val _post = MutableLiveData<Post?>()
    val post: LiveData<Post?> = _post

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _postUpdated = MutableLiveData<Boolean>()
    val postUpdated: LiveData<Boolean> = _postUpdated

    fun loadPost(postId: String) {
        viewModelScope.launch {
            _post.value = postDao.getPostById(postId)
        }
    }

    fun updatePost(
        title: String,
        description: String,
        price: Double,
        category: String,
        condition: String,
        location: String,
        imageUri: Uri?
    ) {
        val currentPost = _post.value ?: return
        _isLoading.value = true

        if (imageUri != null) {
            uploadImageAndUpdate(currentPost, title, description, price, category, condition, location, imageUri)
        } else {
            saveUpdatedPost(currentPost, title, description, price, category, condition, location, currentPost.imageUrl)
        }
    }

    private fun uploadImageAndUpdate(
        currentPost: Post, title: String, description: String, price: Double,
        category: String, condition: String, location: String, imageUri: Uri
    ) {
        val imageRef = storage.reference.child("posts/${UUID.randomUUID()}.jpg")
        imageRef.putFile(imageUri)
            .addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener { url ->
                    saveUpdatedPost(currentPost, title, description, price, category, condition, location, url.toString())
                }
            }
            .addOnFailureListener {
                _isLoading.value = false
            }
    }

    private fun saveUpdatedPost(
        currentPost: Post, title: String, description: String, price: Double,
        category: String, condition: String, location: String, imageUrl: String
    ) {
        val updatedPost = currentPost.copy(
            title = title,
            description = description,
            price = price,
            category = category,
            condition = condition,
            location = location,
            imageUrl = imageUrl,
            lastUpdated = System.currentTimeMillis()
        )

        db.collection("posts").document(updatedPost.id)
            .set(updatedPost)
            .addOnSuccessListener {
                viewModelScope.launch {
                    postDao.updatePost(updatedPost)
                    _isLoading.value = false
                    _postUpdated.value = true
                }
            }
            .addOnFailureListener {
                _isLoading.value = false
            }
    }
}