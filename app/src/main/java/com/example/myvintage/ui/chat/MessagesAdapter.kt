package com.example.myvintage.ui.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myvintage.databinding.ItemMessageBinding
import com.example.myvintage.model.Message
import com.google.firebase.auth.FirebaseAuth

class MessagesAdapter : ListAdapter<Message, MessagesAdapter.MessageViewHolder>(DiffCallback()) {

    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMessageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MessageViewHolder(
        private val binding: ItemMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: Message) {
            if (message.senderId == currentUserId) {
                binding.sentLayout.visibility = View.VISIBLE
                binding.receivedLayout.visibility = View.GONE
                binding.sentText.text = message.text
                binding.receivedText.text = ""
            } else {
                binding.sentLayout.visibility = View.GONE
                binding.receivedLayout.visibility = View.VISIBLE
                binding.receivedText.text = message.text
                binding.sentText.text = ""
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Message>() {
        override fun areItemsTheSame(oldItem: Message, newItem: Message) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Message, newItem: Message) =
            oldItem == newItem
    }
}