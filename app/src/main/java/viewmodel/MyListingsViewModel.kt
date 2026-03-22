package com.example.myvintage.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.myvintage.local.AppDatabase
import com.example.myvintage.model.Post
import com.google.firebase.auth.FirebaseAuth

class MyListingsViewModel(application: Application) : AndroidViewModel(application) {

    private val postDao = AppDatabase.getInstance(application).postDao()
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    val myPosts: LiveData<List<Post>> = if (currentUserId != null) {
        postDao.getPostsByUser(currentUserId)
    } else {
        MutableLiveData(emptyList())
    }
}