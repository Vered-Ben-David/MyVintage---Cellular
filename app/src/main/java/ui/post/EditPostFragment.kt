package com.example.myvintage.ui.post


import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.myvintage.databinding.FragmentEditPostBinding
import com.example.myvintage.viewmodel.EditPostViewModel
import com.squareup.picasso.Picasso

class EditPostFragment : Fragment() {

    private var binding: FragmentEditPostBinding? = null
    private val viewModel: EditPostViewModel by viewModels()
    private val args: EditPostFragmentArgs by navArgs()
    private var selectedImageUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedImageUri = it
            binding?.postImagePreview?.setImageURI(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentEditPostBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupDropdowns()
        setupObservers()
        setupClickListeners()
        viewModel.loadPost(args.postId)

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    findNavController().popBackStack()
                }
            }
        )
    }

    private fun setupDropdowns() {
        val categories = listOf("Vintage", "Furniture", "Electronics", "Lighting", "Clothing", "Decor")
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        binding?.categoryInput?.setAdapter(categoryAdapter)

        val conditions = listOf("New", "Like New", "Excellent", "Good", "Fair")
        val conditionAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, conditions)
        binding?.conditionInput?.setAdapter(conditionAdapter)
    }

    private fun setupObservers() {
        viewModel.post.observe(viewLifecycleOwner) { post ->
            post?.let {
                binding?.titleInput?.setText(it.title)
                binding?.descriptionInput?.setText(it.description)
                binding?.priceInput?.setText(it.price.toString())
                binding?.categoryInput?.setText(it.category, false)
                binding?.conditionInput?.setText(it.condition, false)
                binding?.locationInput?.setText(it.location)

                if (it.imageUrl.isNotEmpty()) {
                    Picasso.get().load(it.imageUrl).into(binding?.postImagePreview)
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding?.progressBar?.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding?.saveButton?.isEnabled = !isLoading
        }

        viewModel.postUpdated.observe(viewLifecycleOwner) { updated ->
            if (updated) {
                findNavController().popBackStack()
            }
        }
    }

    private fun setupClickListeners() {
        binding?.backButton?.setOnClickListener {
            findNavController().popBackStack()
        }

        binding?.imageCard?.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding?.saveButton?.setOnClickListener {
            val title = binding?.titleInput?.text.toString()
            val description = binding?.descriptionInput?.text.toString()
            val price = binding?.priceInput?.text.toString().toDoubleOrNull() ?: 0.0
            val category = binding?.categoryInput?.text.toString()
            val condition = binding?.conditionInput?.text.toString()
            val location = binding?.locationInput?.text.toString()

            viewModel.updatePost(
                title = title,
                description = description,
                price = price,
                category = category,
                condition = condition,
                location = location,
                imageUri = selectedImageUri
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}