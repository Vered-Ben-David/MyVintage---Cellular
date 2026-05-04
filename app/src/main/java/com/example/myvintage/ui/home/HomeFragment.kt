package com.example.myvintage.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.myvintage.model.Post
import com.example.myvintage.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var binding: FragmentHomeBinding? = null
    private val postViewModel: PostViewModel by viewModels()
    private lateinit var postsAdapter: PostsAdapter

    private var allPosts: List<Post> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()
        setupSearch()
    }

    private fun setupRecyclerView() {
        postsAdapter = PostsAdapter { post ->
            val action = HomeFragmentDirections
                .actionHomeFragmentToPostDetailFragment(post.id)
            findNavController().navigate(action)
        }

        binding?.postsRecyclerView?.apply {
            adapter = postsAdapter
            layoutManager = GridLayoutManager(requireContext(), 2)
        }
    }

    private fun setupObservers() {
        postViewModel.posts.observe(viewLifecycleOwner) { posts ->
            allPosts = posts
            filterPosts(binding?.searchInput?.text.toString())
        }

        postViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding?.progressBar?.visibility =
                if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun setupSearch() {
        binding?.searchInput?.doAfterTextChanged { text ->
            filterPosts(text.toString())
        }
    }

    private fun filterPosts(query: String) {
        val searchText = query.trim().lowercase()

        val filteredPosts = if (searchText.isEmpty()) {
            allPosts
        } else {
            allPosts.filter { post ->
                post.title.lowercase().contains(searchText) ||
                        post.description.lowercase().contains(searchText) ||
                        post.category.lowercase().contains(searchText) ||
                        post.condition.lowercase().contains(searchText) ||
                        post.location.lowercase().contains(searchText)
            }
        }

        postsAdapter.submitList(filteredPosts)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}