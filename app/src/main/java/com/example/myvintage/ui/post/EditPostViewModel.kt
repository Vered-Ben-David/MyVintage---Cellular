package com.example.myvintage.ui.post

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myvintage.data.local.db.AppDatabase
import com.example.myvintage.data.remote.api.CloudinaryService
import com.example.myvintage.model.Post
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class EditPostViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FirebaseFirestore.getInstance()
    private val postDao = AppDatabase.Companion.getInstance(application).postDao()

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
        _postUpdated.value = false

        viewModelScope.launch {
            try {
                val imageUrl = if (imageUri != null) {
                    CloudinaryService.uploadImage(getApplication(), imageUri) ?: currentPost.imageUrl
                } else {
                    currentPost.imageUrl
                }

                saveUpdatedPost(
                    currentPost = currentPost,
                    title = title,
                    description = description,
                    price = price,
                    category = category,
                    condition = condition,
                    location = location,
                    imageUrl = imageUrl
                )
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }

    private fun saveUpdatedPost(
        currentPost: Post,
        title: String,
        description: String,
        price: Double,
        category: String,
        condition: String,
        location: String,
        imageUrl: String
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