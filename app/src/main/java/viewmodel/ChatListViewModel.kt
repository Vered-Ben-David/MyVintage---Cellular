package com.example.myvintage.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.myvintage.model.Chat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ChatListViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _chats = MutableLiveData<List<Chat>>()
    val chats: LiveData<List<Chat>> = _chats

    init {
        loadChats()
    }

    private fun loadChats() {
        db.collection("chats")
            .whereArrayContains("participants", currentUserId)
            .orderBy("lastMessageTime", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val chatList = snapshot?.documents?.mapNotNull { doc ->
                    val chat = doc.toObject(Chat::class.java)?.copy(id = doc.id)
                    chat?.let {
                        val otherUserId = it.participants.firstOrNull { id -> id != currentUserId } ?: ""
                        it.copy(otherUserId = otherUserId)
                    }
                } ?: emptyList()
                _chats.value = chatList
            }
    }
}