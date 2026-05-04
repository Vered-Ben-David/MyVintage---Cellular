package com.example.myvintage.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.myvintage.R
import com.example.myvintage.databinding.FragmentProfileBinding
import com.example.myvintage.ui.auth.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.squareup.picasso.Picasso
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileFragment : Fragment() {

    private var binding: FragmentProfileBinding? = null
    private val authViewModel: AuthViewModel by viewModels()
    private val profileViewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBasicUserInfo()
        setupClickListeners()
        setupObservers()

        profileViewModel.loadUserData()
    }

    override fun onResume() {
        super.onResume()
        profileViewModel.loadUserData()
    }

    private fun setupBasicUserInfo() {
        val user = FirebaseAuth.getInstance().currentUser

        binding?.userName?.text = user?.displayName ?: "User"
        binding?.userEmail?.text = user?.email ?: ""

        user?.metadata?.creationTimestamp?.let { timestamp ->
            val date = Date(timestamp)
            val format = SimpleDateFormat("yyyy", Locale.getDefault())
            binding?.memberSince?.text = format.format(date)
        }
    }

    private fun setupClickListeners() {
        binding?.logoutButton?.setOnClickListener {
            authViewModel.logout()
        }

        binding?.myListingsButton?.setOnClickListener {
            findNavController().navigate(R.id.myListingsFragment)
        }

        binding?.messagesButton?.setOnClickListener {
            findNavController().navigate(R.id.chatListFragment)
        }

        binding?.editProfileButton?.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_editProfileFragment)
        }
    }

    private fun setupObservers() {
        authViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            if (user == null) {
                findNavController().navigate(R.id.loginFragment)
            }
        }

        profileViewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                val currentUser = FirebaseAuth.getInstance().currentUser

                binding?.userName?.text =
                    it.name.ifEmpty { currentUser?.displayName ?: "User" }

                binding?.userLocation?.text =
                    it.location.ifEmpty { "—" }

                if (it.profileImageUrl.isNotEmpty()) {
                    binding?.profileImage?.let { imageView ->
                        Picasso.get()
                            .load(it.profileImageUrl)
                            .placeholder(R.drawable.ic_profile)
                            .error(R.drawable.ic_profile)
                            .into(imageView)
                    }
                } else {
                    binding?.profileImage?.setImageResource(R.drawable.ic_profile)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}