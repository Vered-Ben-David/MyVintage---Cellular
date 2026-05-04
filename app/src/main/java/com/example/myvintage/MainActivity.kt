package com.example.myvintage

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.example.myvintage.databinding.ActivityMainBinding
import com.google.android.libraries.places.api.Places

class MainActivity : AppCompatActivity() {

    private var binding: ActivityMainBinding? = null
    private var navController: NavController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, BuildConfig.MAPS_API_KEY)
       }
        setupNavigation()
    }

    private fun setupNavigation() {
        val navHost = supportFragmentManager
            .findFragmentById(R.id.mainNavHost) as? NavHostFragment
        navController = navHost?.navController

        navController?.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.loginFragment,
                R.id.registerFragment,
                R.id.addPostFragment,
                R.id.chatFragment -> {
                    binding?.bottomAppBar?.visibility = View.GONE
                    binding?.fabAddPost?.visibility = View.GONE
                }
                else -> {
                    binding?.bottomAppBar?.visibility = View.VISIBLE
                    binding?.fabAddPost?.visibility = View.VISIBLE
                }
            }
        }

        binding?.fabAddPost?.setOnClickListener {
            navController?.navigate(R.id.addPostFragment)
        }

        binding?.navHome?.setOnClickListener {
            navController?.navigate(R.id.homeFragment)
        }

        binding?.navMyListings?.setOnClickListener {
            navController?.navigate(R.id.myListingsFragment)
        }

        binding?.navChats?.setOnClickListener {
            navController?.navigate(R.id.chatListFragment)
        }

        binding?.navProfile?.setOnClickListener {
            navController?.navigate(R.id.profileFragment)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController?.navigateUp() ?: super.onSupportNavigateUp()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding = null
    }
}