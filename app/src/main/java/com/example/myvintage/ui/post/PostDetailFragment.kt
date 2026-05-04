package com.example.myvintage.ui.post

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.myvintage.databinding.FragmentPostDetailBinding
import com.example.myvintage.ui.chat.ChatViewModel
import com.google.firebase.auth.FirebaseAuth
import com.squareup.picasso.Picasso

class PostDetailFragment : Fragment() {

    private var binding: FragmentPostDetailBinding? = null
    private val args: PostDetailFragmentArgs by navArgs()
    private val viewModel: PostDetailViewModel by viewModels()
    private val chatViewModel: ChatViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPostDetailBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.loadPost(args.postId)
        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        viewModel.post.observe(viewLifecycleOwner) { post ->
            post?.let {
                binding?.postTitle?.text = it.title
                binding?.postPrice?.text = "₪${it.price.toInt()}"
                binding?.postCondition?.text = it.condition
                binding?.postCategory?.text = it.category
                binding?.postDescription?.text = it.description
                binding?.postLocation?.text = it.location
                binding?.sellerName?.text = it.userName

                if (it.imageUrl.isNotEmpty()) {
                    binding?.postImage?.let { imageView ->
                        Picasso.get()
                            .load(it.imageUrl)
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .error(android.R.drawable.ic_menu_gallery)
                            .into(imageView)
                    }
                } else {
                    binding?.postImage?.setImageDrawable(null)
                }

                val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

                if (it.userId == currentUserId) {
                    binding?.editButton?.visibility = View.VISIBLE
                    binding?.deleteButton?.visibility = View.VISIBLE
                    binding?.contactButton?.visibility = View.GONE
                    binding?.distanceText?.visibility = View.GONE
                } else {
                    binding?.editButton?.visibility = View.GONE
                    binding?.deleteButton?.visibility = View.GONE
                    binding?.contactButton?.visibility = View.VISIBLE
                    binding?.distanceText?.visibility = View.VISIBLE

                    if (it.lat.isNotEmpty() && it.lng.isNotEmpty()) {
                        viewModel.calculateDistanceFromUserProfile(it.lat, it.lng)
                    } else {
                        binding?.distanceText?.text = "Distance unavailable"
                    }
                }
            }
        }

        viewModel.distance.observe(viewLifecycleOwner) { distance ->
            binding?.distanceText?.text = distance
        }

        viewModel.postDeleted.observe(viewLifecycleOwner) { deleted ->
            if (deleted) {
                findNavController().popBackStack()
            }
        }
    }

    private fun setupClickListeners() {
        binding?.backButton?.setOnClickListener {
            findNavController().popBackStack()
        }

        binding?.editButton?.setOnClickListener {
            val action = PostDetailFragmentDirections
                .actionPostDetailFragmentToEditPostFragment(args.postId)
            findNavController().navigate(action)
        }

        binding?.deleteButton?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Listing")
                .setMessage("Are you sure you want to delete this listing?")
                .setPositiveButton("Delete") { _, _ ->
                    viewModel.deletePost()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding?.contactButton?.setOnClickListener {
            viewModel.post.value?.let { post ->
                chatViewModel.getOrCreateChat(
                    otherUserId = post.userId,
                    otherUserName = post.userName,
                    postId = post.id,
                    postTitle = post.title,
                    postImageUrl = post.imageUrl,
                    postPrice = post.price
                ) { chatId ->
                    val action = PostDetailFragmentDirections
                        .actionPostDetailFragmentToChatFragment(
                            chatId = chatId,
                            otherUserName = post.userName
                        )
                    findNavController().navigate(action)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}