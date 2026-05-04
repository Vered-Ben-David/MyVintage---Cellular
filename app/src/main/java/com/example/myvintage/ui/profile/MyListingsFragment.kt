package com.example.myvintage.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.myvintage.databinding.FragmentMyListingsBinding
import com.example.myvintage.ui.home.PostsAdapter
import com.example.myvintage.ui.profile.MyListingsViewModel

class MyListingsFragment : Fragment() {

    private var binding: FragmentMyListingsBinding? = null
    private val viewModel: MyListingsViewModel by viewModels()
    private lateinit var adapter: PostsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMyListingsBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = PostsAdapter { post ->
            val action = MyListingsFragmentDirections
                .actionMyListingsFragmentToPostDetailFragment(post.id)
            findNavController().navigate(action)
        }
        binding?.myListingsRecyclerView?.apply {
            this.adapter = this@MyListingsFragment.adapter
            layoutManager = GridLayoutManager(requireContext(), 2)
        }
    }

    private fun setupObservers() {
        viewModel.myPosts.observe(viewLifecycleOwner) { posts ->
            adapter.submitList(posts)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}