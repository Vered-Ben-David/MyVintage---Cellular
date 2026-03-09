package com.example.myvintage.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myvintage.local.AppDatabase
import com.example.myvintage.model.Post
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class PostViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FirebaseFirestore.getInstance()
    private val postDao = AppDatabase.getInstance(application).postDao()

    val posts: LiveData<List<Post>> = postDao.getAllPosts()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        syncPosts()
    }

    fun syncPosts() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val lastUpdated = postDao.getLastUpdated() ?: 0L
                db.collection("posts")
                    .whereGreaterThan("lastUpdated", lastUpdated)
                    .get()
                    .addOnSuccessListener { documents ->
                        val newPosts = documents.mapNotNull { doc ->
                            doc.toObject(Post::class.java).copy(id = doc.id)
                        }
                        viewModelScope.launch {
                            postDao.insertPosts(newPosts)
                            _isLoading.value = false
                        }
                    }
                    .addOnFailureListener {
                        _error.value = it.message
                        _isLoading.value = false
                    }
            } catch (e: Exception) {
                _error.value = e.message
                _isLoading.value = false
            }
        }
    }
}