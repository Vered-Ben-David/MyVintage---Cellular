package com.example.myvintage.ui.post

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myvintage.BuildConfig
import com.example.myvintage.data.local.db.AppDatabase
import com.example.myvintage.data.remote.api.RetrofitClient
import com.example.myvintage.model.Post
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class PostDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val postDao = AppDatabase.Companion.getInstance(application).postDao()
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _post = MutableLiveData<Post?>()
    val post: LiveData<Post?> = _post

    private val _distance = MutableLiveData<String>()
    val distance: LiveData<String> = _distance

    private val _postDeleted = MutableLiveData<Boolean>()
    val postDeleted: LiveData<Boolean> = _postDeleted

    fun loadPost(postId: String) {
        viewModelScope.launch {
            _post.value = postDao.getPostById(postId)
        }
    }

    fun deletePost() {
        val postId = _post.value?.id ?: return
        _postDeleted.value = false

        db.collection("posts").document(postId)
            .delete()
            .addOnSuccessListener {
                viewModelScope.launch {
                    postDao.deletePostById(postId)
                    _postDeleted.value = true
                }
            }
    }

    fun calculateDistanceFromUserProfile(postLat: String, postLng: String) {
        val currentUserId = auth.currentUser?.uid ?: return
        _distance.value = "Calculating distance..."

        db.collection("users").document(currentUserId)
            .get()
            .addOnSuccessListener { doc ->
                val userLat = doc.getString("lat").orEmpty()
                val userLng = doc.getString("lng").orEmpty()

                if (userLat.isNotEmpty() && userLng.isNotEmpty()) {
                    val userLocation = "$userLat,$userLng"
                    val postLocation = "$postLat,$postLng"
                    calculateDistance(userLocation, postLocation)
                } else {
                    _distance.value = "Set your location in profile to see distance"
                }
            }
            .addOnFailureListener {
                _distance.value = "Distance unavailable"
            }
    }

    private fun calculateDistance(userLocation: String, postLocation: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.distanceApiService.getDistance(
                    origins = userLocation,
                    destinations = postLocation,
                    apiKey = BuildConfig.MAPS_API_KEY
                )

                val element = response.rows.firstOrNull()?.elements?.firstOrNull()
                if (element?.status == "OK") {
                    _distance.value = "📍 ${element.distance?.text} away (${element.duration?.text})"
                } else {
                    _distance.value = "Distance unavailable"
                }
            } catch (e: Exception) {
                _distance.value = "Distance unavailable"
            }
        }
    }
}