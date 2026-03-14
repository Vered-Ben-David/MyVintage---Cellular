package com.example.myvintage.ui.post

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.myvintage.databinding.FragmentPostDetailBinding
import com.example.myvintage.viewmodel.PostDetailViewModel
import com.squareup.picasso.Picasso

class PostDetailFragment : Fragment() {

    private var binding: FragmentPostDetailBinding? = null
    private val args: PostDetailFragmentArgs by navArgs()
    private val viewModel: PostDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPostDetailBinding.inflate(inflater, container, false)
        return binding?.root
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
                binding?.postLocation?.text = "📍 ${it.location}"
                binding?.sellerName?.text = "👤 ${it.userName}"

                if (it.imageUrl.isNotEmpty()) {
                    Picasso.get()
                        .load(it.imageUrl)
                        .into(binding?.postImage)
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding?.backButton?.setOnClickListener {
            findNavController().popBackStack()
        }

        binding?.contactButton?.setOnClickListener {

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}