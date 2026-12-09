package com.example.dogapp.view.fragments

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentSplashBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashFragment : Fragment(R.layout.fragment_splash) {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = checkNotNull(_binding)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSplashBinding.bind(view)

        iniciarAnimacion()

        viewLifecycleOwner.lifecycleScope.launch {
            delay(5000L)
            if (isAdded) {
                val navController = findNavController()
                if (navController.currentDestination?.id == R.id.splashFragment) {
                    navController.navigate(R.id.action_splashFragment_to_loginFragment)
                }
            }
        }
    }

    private fun iniciarAnimacion() {
        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 1.0f, 1.10f, 1.0f)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1.0f, 1.10f, 1.0f)

        ObjectAnimator.ofPropertyValuesHolder(binding.ivSplashDog, scaleX, scaleY).apply {
            duration = 1200L
            repeatCount = ObjectAnimator.INFINITE
            start()
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
