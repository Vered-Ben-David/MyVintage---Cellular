package com.example.myvintage.ui.post

import android.app.Activity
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
import com.example.myvintage.databinding.FragmentAddPostBinding
import com.example.myvintage.viewmodel.AddPostViewModel
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.AutocompleteActivity
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode

class AddPostFragment : Fragment() {

    private var binding: FragmentAddPostBinding? = null
    private val viewModel: AddPostViewModel by viewModels()
    private var selectedImageUri: Uri? = null
    private var selectedLatLng: LatLng? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedImageUri = it
            binding?.postImagePreview?.setImageURI(it)
            binding?.postImagePreview?.visibility = View.VISIBLE
            binding?.uploadPlaceholder?.visibility = View.GONE
        }
    }

    private val autocompleteLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        when (result.resultCode) {
            Activity.RESULT_OK -> {
                result.data?.let { data ->
                    val place = Autocomplete.getPlaceFromIntent(data)
                    binding?.locationInput?.setText(place.address)
                    selectedLatLng = place.latLng
                }
            }
            AutocompleteActivity.RESULT_ERROR -> {
                binding?.locationInput?.error = "Error selecting location"
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAddPostBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupDropdowns()
        setupClickListeners()
        setupObservers()

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    findNavController().popBackStack()
                }
            }
        )

        binding?.backButton?.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupDropdowns() {
        val categories = listOf("Vintage", "Furniture", "Electronics", "Lighting", "Clothing", "Decor")
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        binding?.categoryInput?.setAdapter(categoryAdapter)

        val conditions = listOf("New", "Like New", "Excellent", "Good", "Fair")
        val conditionAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, conditions)
        binding?.conditionInput?.setAdapter(conditionAdapter)
    }

    private fun setupClickListeners() {
        binding?.imageCard?.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding?.locationLayout?.setOnClickListener {
            openPlacesAutocomplete()
        }

        binding?.locationInput?.setOnClickListener {
            openPlacesAutocomplete()
        }

        binding?.publishButton?.setOnClickListener {
            val title = binding?.titleInput?.text.toString()
            val description = binding?.descriptionInput?.text.toString()
            val price = binding?.priceInput?.text.toString().toDoubleOrNull() ?: 0.0
            val category = binding?.categoryInput?.text.toString()
            val condition = binding?.conditionInput?.text.toString()
            val location = binding?.locationInput?.text.toString()
            val lat = selectedLatLng?.latitude?.toString() ?: ""
            val lng = selectedLatLng?.longitude?.toString() ?: ""

            viewModel.addPost(
                title = title,
                description = description,
                price = price,
                category = category,
                condition = condition,
                location = location,
                imageUri = selectedImageUri,
                lat = lat,
                lng = lng
            )
        }
    }

    private fun openPlacesAutocomplete() {
        val intent = Autocomplete.IntentBuilder(
            AutocompleteActivityMode.OVERLAY,
            listOf(Place.Field.ID, Place.Field.NAME, Place.Field.ADDRESS, Place.Field.LAT_LNG)
        ).build(requireContext())
        autocompleteLauncher.launch(intent)
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding?.progressBar?.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding?.publishButton?.isEnabled = !isLoading
        }

        viewModel.postAdded.observe(viewLifecycleOwner) { added ->
            if (added) {
                findNavController().popBackStack()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            binding?.titleLayout?.error = null
            error?.let {
                binding?.titleLayout?.error = it
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}