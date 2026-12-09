package com.example.dogapp.view.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.data.repository.AuthRepository
import com.example.dogapp.databinding.FragmentSplashBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SplashFragment : Fragment(R.layout.fragment_splash) {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = checkNotNull(_binding)

    @Inject
    lateinit var authRepository: AuthRepository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSplashBinding.bind(view)

        viewLifecycleOwner.lifecycleScope.launch {
            delay(5000L)
            if (isAdded) {
                val navController = findNavController()
                if (navController.currentDestination?.id == R.id.splashFragment) {
                    if (authRepository.isUserLoggedIn()) {
                        navController.navigate(R.id.action_splashFragment_to_homeFragment)
                    } else {
                        navController.navigate(R.id.action_splashFragment_to_loginFragment)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
