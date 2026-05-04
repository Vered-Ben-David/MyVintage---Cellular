package com.example.myvintage.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.myvintage.data.local.db.AppDatabase
import com.example.myvintage.model.Post
import com.google.firebase.auth.FirebaseAuth

class MyListingsViewModel(application: Application) : AndroidViewModel(application) {

    private val postDao = AppDatabase.Companion.getInstance(application).postDao()
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    val myPosts: LiveData<List<Post>> = if (currentUserId != null) {
        postDao.getPostsByUser(currentUserId)
    } else {
        MutableLiveData(emptyList())
    }
}