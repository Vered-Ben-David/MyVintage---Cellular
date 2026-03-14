package com.example.myvintage.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myvintage.local.AppDatabase
import com.example.myvintage.model.Post
import kotlinx.coroutines.launch

class PostDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val postDao = AppDatabase.getInstance(application).postDao()

    private val _post = MutableLiveData<Post?>()
    val post: LiveData<Post?> = _post

    fun loadPost(postId: String) {
        viewModelScope.launch {
            val post = postDao.getPostById(postId)
            _post.value = post
        }
    }
}