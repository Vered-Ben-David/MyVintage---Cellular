package com.example.myvintage.ui.profile

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.myvintage.databinding.FragmentEditProfileBinding
import com.example.myvintage.ui.profile.EditProfileViewModel
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.AutocompleteActivity
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode
import com.squareup.picasso.Picasso

class EditProfileFragment : Fragment() {

    private var binding: FragmentEditProfileBinding? = null
    private val viewModel: EditProfileViewModel by viewModels()
    private var selectedLat: String = ""
    private var selectedLng: String = ""
    private var selectedImageUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedImageUri = it
            binding?.profileImage?.setImageURI(it)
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
                    selectedLat = place.latLng?.latitude?.toString() ?: ""
                    selectedLng = place.latLng?.longitude?.toString() ?: ""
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
    ): View? {
        binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupClickListeners()
        viewModel.loadUserData()
    }

    private fun setupObservers() {
        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                binding?.nameInput?.setText(it.name)
                binding?.bioInput?.setText(it.bio)
                binding?.locationInput?.setText(it.location)
                selectedLat = it.lat
                selectedLng = it.lng

                if (it.profileImageUrl.isNotEmpty()) {
                    Picasso.get().load(it.profileImageUrl).into(binding?.profileImage)
                } else {
                    binding?.profileImage?.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding?.progressBar?.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding?.saveButton?.isEnabled = !isLoading
        }

        viewModel.isSaved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                Toast.makeText(requireContext(), "Saved!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun setupClickListeners() {
        binding?.backButton?.setOnClickListener {
            findNavController().popBackStack()
        }

        binding?.profileImage?.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding?.locationLayout?.setOnClickListener {
            openPlacesAutocomplete()
        }

        binding?.locationInput?.setOnClickListener {
            openPlacesAutocomplete()
        }

        binding?.saveButton?.setOnClickListener {
            val name = binding?.nameInput?.text.toString()
            val bio = binding?.bioInput?.text.toString()
            val location = binding?.locationInput?.text.toString()

            viewModel.saveProfile(
                name,
                bio,
                location,
                selectedLat,
                selectedLng,
                selectedImageUri
            )
        }
    }

    private fun openPlacesAutocomplete() {
        val intent = Autocomplete.IntentBuilder(
            AutocompleteActivityMode.OVERLAY,
            listOf(
                Place.Field.ID,
                Place.Field.NAME,
                Place.Field.ADDRESS,
                Place.Field.LAT_LNG
            )
        ).build(requireContext())

        autocompleteLauncher.launch(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}