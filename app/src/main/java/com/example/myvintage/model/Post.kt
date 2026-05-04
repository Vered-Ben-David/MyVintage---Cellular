package com.example.myvintage.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userProfileImage: String = "",
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val category: String = "",
    val condition: String = "",
    val imageUrl: String = "",
    val location: String = "",
    val lat: String = "",
    val lng: String = "",
    val isSold: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdated: Long = System.currentTimeMillis()
)