package com.example.myvintage.ui.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myvintage.databinding.FragmentChatBinding
import com.squareup.picasso.Picasso

class ChatFragment : Fragment() {

    private var binding: FragmentChatBinding? = null
    private val viewModel: ChatViewModel by viewModels()
    private val args: ChatFragmentArgs by navArgs()
    private lateinit var adapter: MessagesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()

        binding?.otherUserName?.text = args.otherUserName

        viewModel.loadChat(args.chatId)
        viewModel.loadMessages(args.chatId)
    }

    private fun setupRecyclerView() {
        adapter = MessagesAdapter()

        binding?.messagesRecyclerView?.apply {
            adapter = this@ChatFragment.adapter
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }
        }
    }

    private fun setupObservers() {
        viewModel.chat.observe(viewLifecycleOwner) { chat ->
            chat?.let {
                binding?.chatPostTitle?.text = it.postTitle
                binding?.chatPostPrice?.text = "₪${it.postPrice.toInt()}"

                if (it.postImageUrl.isNotEmpty()) {
                    binding?.chatPostImage?.let { imageView ->
                        Picasso.get()
                            .load(it.postImageUrl)
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .error(android.R.drawable.ic_menu_gallery)
                            .into(imageView)
                    }
                } else {
                    binding?.chatPostImage?.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            }
        }

        viewModel.messages.observe(viewLifecycleOwner) { messages ->
            adapter.submitList(messages)

            if (messages.isNotEmpty()) {
                binding?.messagesRecyclerView?.scrollToPosition(messages.size - 1)
            }
        }
    }

    private fun setupClickListeners() {
        binding?.sendButton?.setOnClickListener {
            val text = binding?.messageInput?.text.toString().trim()

            if (text.isNotBlank()) {
                viewModel.sendMessage(args.chatId, text)
                binding?.messageInput?.text?.clear()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}