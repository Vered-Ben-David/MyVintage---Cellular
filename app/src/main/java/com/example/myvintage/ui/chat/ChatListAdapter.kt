package com.example.myvintage.ui.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myvintage.model.Chat
import com.example.myvintage.databinding.ItemChatBinding
import com.google.firebase.auth.FirebaseAuth
import com.squareup.picasso.Picasso
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatListAdapter(
    private val onChatClick: (Chat) -> Unit
) : ListAdapter<Chat, ChatListAdapter.ChatViewHolder>(DiffCallback()) {

    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemChatBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ChatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ChatViewHolder(
        private val binding: ItemChatBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(chat: Chat) {
            val otherUserName = if (currentUserId == chat.sellerId) {
                chat.buyerName
            } else {
                chat.sellerName
            }.ifEmpty { chat.otherUserName }

            binding.userName.text = otherUserName
            binding.lastMessage.text = chat.lastMessage.ifEmpty {
                "No messages yet"
            }

            if (chat.lastMessageTime > 0) {
                val date = Date(chat.lastMessageTime)
                val format = SimpleDateFormat("HH:mm", Locale.getDefault())
                binding.messageTime.text = format.format(date)
            } else {
                binding.messageTime.text = ""
            }

            if (chat.postImageUrl.isNotEmpty()) {
                Picasso.get()
                    .load(chat.postImageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(binding.postImage)
            } else {
                binding.postImage.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            binding.root.setOnClickListener {
                onChatClick(chat)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Chat>() {
        override fun areItemsTheSame(oldItem: Chat, newItem: Chat) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Chat, newItem: Chat) =
            oldItem == newItem
    }
}