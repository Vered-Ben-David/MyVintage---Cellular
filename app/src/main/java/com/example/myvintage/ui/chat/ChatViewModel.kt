package com.example.myvintage.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.myvintage.model.Chat
import com.example.myvintage.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val currentUser = FirebaseAuth.getInstance().currentUser

    private val _messages = MutableLiveData<List<Message>>()
    val messages: LiveData<List<Message>> = _messages

    private val _chat = MutableLiveData<Chat?>()
    val chat: LiveData<Chat?> = _chat

    fun loadChat(chatId: String) {
        db.collection("chats").document(chatId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) {
                    return@addSnapshotListener
                }

                _chat.value = snapshot.toObject(Chat::class.java)?.copy(id = snapshot.id)
            }
    }

    fun loadMessages(chatId: String) {
        db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                val messageList = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Message::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                _messages.value = messageList
            }
    }

    fun sendMessage(chatId: String, text: String) {
        val cleanText = text.trim()
        val user = currentUser ?: return

        if (cleanText.isBlank()) return

        val messageId = db.collection("chats").document(chatId)
            .collection("messages").document().id

        val message = Message(
            id = messageId,
            senderId = user.uid,
            senderName = user.displayName ?: "",
            text = cleanText,
            timestamp = System.currentTimeMillis()
        )

        db.collection("chats").document(chatId)
            .collection("messages")
            .document(messageId)
            .set(message)

        db.collection("chats").document(chatId)
            .update(
                mapOf(
                    "lastMessage" to cleanText,
                    "lastMessageTime" to message.timestamp
                )
            )
    }

    fun getOrCreateChat(
        otherUserId: String,
        otherUserName: String,
        postId: String,
        postTitle: String,
        postImageUrl: String,
        postPrice: Double,
        onChatReady: (String) -> Unit
    ) {
        val currentUserId = currentUser?.uid ?: return
        val currentUserName = currentUser.displayName ?: ""

        db.collection("chats")
            .whereArrayContains("participants", currentUserId)
            .get()
            .addOnSuccessListener { snapshot ->
                val existingChat = snapshot.documents.firstOrNull { doc ->
                    val participants = doc.get("participants") as? List<*>
                    val existingPostId = doc.getString("postId")

                    participants?.contains(otherUserId) == true &&
                            existingPostId == postId
                }

                if (existingChat != null) {
                    onChatReady(existingChat.id)
                } else {
                    val chatId = db.collection("chats").document().id

                    val chatData = mapOf(
                        "participants" to listOf(currentUserId, otherUserId),
                        "lastMessage" to "",
                        "lastMessageTime" to System.currentTimeMillis(),
                        "otherUserName" to otherUserName,
                        "otherUserId" to otherUserId,
                        "buyerName" to currentUserName,
                        "buyerId" to currentUserId,
                        "sellerName" to otherUserName,
                        "sellerId" to otherUserId,
                        "postId" to postId,
                        "postTitle" to postTitle,
                        "postImageUrl" to postImageUrl,
                        "postPrice" to postPrice
                    )

                    db.collection("chats").document(chatId)
                        .set(chatData)
                        .addOnSuccessListener {
                            onChatReady(chatId)
                        }
                }
            }
    }
}