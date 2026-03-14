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
import com.example.myvintage.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileFragment : Fragment() {

    private var binding: FragmentProfileBinding? = null
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUserInfo()
        setupClickListeners()
        setupObservers()
    }

    private fun setupUserInfo() {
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

        binding?.changePhotoButton?.setOnClickListener {

        }

        binding?.editProfileButton?.setOnClickListener {

        }
    }

    private fun setupObservers() {
        authViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            if (user == null) {
                findNavController().navigate(R.id.loginFragment)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}