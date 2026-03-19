package com.example.myvintage.model

data class Chat(
    val id: String = "",
    val participants: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastMessageTime: Long = 0,
    val otherUserName: String = "",
    val otherUserId: String = "",
    val buyerName: String = "",
    val buyerId: String = "",
    val sellerName: String = "",
    val sellerId: String = ""
)