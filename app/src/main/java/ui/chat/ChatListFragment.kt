package com.example.myvintage.ui.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myvintage.databinding.FragmentChatListBinding
import com.example.myvintage.viewmodel.ChatListViewModel

class ChatListFragment : Fragment() {

    private var binding: FragmentChatListBinding? = null
    private val viewModel: ChatListViewModel by viewModels()
    private lateinit var adapter: ChatListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentChatListBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = ChatListAdapter { chat ->
            val action = ChatListFragmentDirections
                .actionChatListFragmentToChatFragment(
                    chatId = chat.id,
                    otherUserName = chat.otherUserName
                )
            findNavController().navigate(action)
        }
        binding?.chatsRecyclerView?.apply {
            this.adapter = this@ChatListFragment.adapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupObservers() {
        viewModel.chats.observe(viewLifecycleOwner) { chats ->
            adapter.submitList(chats)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}