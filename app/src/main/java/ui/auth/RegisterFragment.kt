package com.example.myvintage.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.myvintage.R
import com.example.myvintage.databinding.FragmentRegisterBinding
import com.example.myvintage.viewmodel.AuthViewModel

class RegisterFragment : Fragment() {

    private var binding: FragmentRegisterBinding? = null
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        authViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                findNavController().navigate(R.id.homeFragment)
            }
        }

        authViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding?.progressBar?.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding?.registerButton?.isEnabled = !isLoading
        }

        authViewModel.authError.observe(viewLifecycleOwner) { error ->
            binding?.nameLayout?.error = null
            binding?.emailLayout?.error = null
            binding?.passwordLayout?.error = null

            error?.let {
                binding?.passwordLayout?.error = it
                authViewModel.clearError()
            }
        }
    }

    private fun setupClickListeners() {
        binding?.registerButton?.setOnClickListener {
            val name = binding?.nameInput?.text.toString()
            val email = binding?.emailInput?.text.toString()
            val password = binding?.passwordInput?.text.toString()
            authViewModel.register(email, password, name)
        }

        binding?.loginLink?.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}