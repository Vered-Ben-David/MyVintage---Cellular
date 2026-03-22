package com.example.myvintage.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myvintage.local.AppDatabase
import com.example.myvintage.model.Post
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class PostViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FirebaseFirestore.getInstance()
    private val postDao = AppDatabase.getInstance(application).postDao()
    private var listenerRegistration: ListenerRegistration? = null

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

        listenerRegistration = db.collection("posts")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _error.value = error.message
                    _isLoading.value = false
                    return@addSnapshotListener
                }

                viewModelScope.launch {
                    snapshot?.documentChanges?.forEach { change ->
                        when (change.type) {
                            com.google.firebase.firestore.DocumentChange.Type.ADDED,
                            com.google.firebase.firestore.DocumentChange.Type.MODIFIED -> {
                                val post = change.document.toObject(Post::class.java)
                                    .copy(id = change.document.id)
                                postDao.insertPost(post)
                            }
                            com.google.firebase.firestore.DocumentChange.Type.REMOVED -> {
                                postDao.deletePostById(change.document.id)
                            }
                        }
                    }
                    _isLoading.value = false
                }
            }
    }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }
}