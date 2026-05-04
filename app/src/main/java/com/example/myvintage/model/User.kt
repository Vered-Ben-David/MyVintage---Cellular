package com.example.myvintage.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val email: String = "",
    val profileImageUrl: String = "",
    val bio: String = "",
    val location: String = "",
    val lat: String = "",
    val lng: String = "",
    val createdAt: Long = System.currentTimeMillis()
)