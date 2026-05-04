package com.example.myvintage.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myvintage.data.local.db.AppDatabase
import com.example.myvintage.model.Post
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class PostViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FirebaseFirestore.getInstance()
    private val postDao = AppDatabase.Companion.getInstance(application).postDao()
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
        _error.value = null
        _isLoading.value = true
        listenerRegistration?.remove()

        listenerRegistration = db.collection("posts")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _error.value = error.message ?: "Failed to load posts"
                    _isLoading.value = false
                    return@addSnapshotListener
                }

                if (snapshot == null) {
                    _isLoading.value = false
                    return@addSnapshotListener
                }

                viewModelScope.launch {
                    snapshot.documentChanges.forEach { change ->
                        when (change.type) {
                            DocumentChange.Type.ADDED,
                            DocumentChange.Type.MODIFIED -> {
                                val post = change.document.toObject(Post::class.java)
                                    .copy(id = change.document.id)
                                postDao.insertPost(post)
                            }

                            DocumentChange.Type.REMOVED -> {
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