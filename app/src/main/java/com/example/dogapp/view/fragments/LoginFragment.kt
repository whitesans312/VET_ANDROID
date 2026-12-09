package com.example.dogapp.view.fragments

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentLoginBinding
import com.example.dogapp.viewmodel.LoginUiEvent
import com.example.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = checkNotNull(_binding)
    private val viewModel: LoginViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLoginBinding.bind(view)

        setupInputListeners()
        setupButtons()
        observeViewModel()
    }

    private fun setupInputListeners() {
        val checkInput = {
            val email = binding.etEmail.text?.toString().orEmpty().trim()
            val pass = binding.etPassword.text?.toString().orEmpty().trim()
            viewModel.onInputChanged(email, pass)
        }

        binding.etEmail.doOnTextChanged { _, _, _, _ -> checkInput() }
        binding.etPassword.doOnTextChanged { _, _, _, _ -> checkInput() }
    }

    private fun setupButtons() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text?.toString().orEmpty().trim()
            val pass = binding.etPassword.text?.toString().orEmpty().trim()
            viewModel.login(email, pass)
        }

        binding.tvRegister.setOnClickListener {
            val email = binding.etEmail.text?.toString().orEmpty().trim()
            val pass = binding.etPassword.text?.toString().orEmpty().trim()
            viewModel.register(email, pass)
        }
    }

    private fun observeViewModel() {
        viewModel.isInputValid.observe(viewLifecycleOwner) { isValid ->
            binding.btnLogin.isEnabled = isValid
            binding.tvRegister.isEnabled = isValid
            binding.tvRegister.alpha = if (isValid) 1.0f else 0.5f
        }

        viewModel.isEmailPatternValid.observe(viewLifecycleOwner) { isPatternValid ->
            if (!isPatternValid) {
                binding.tilEmail.error = "Correo electrónico no válido"
            } else {
                binding.tilEmail.error = null
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect(::handleEvent)
            }
        }
    }

    private fun handleEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.ShowToast -> {
                Toast.makeText(requireContext(), event.message, Toast.LENGTH_SHORT).show()
            }
            LoginUiEvent.NavigateToHome -> {
                val navController = findNavController()
                if (navController.currentDestination?.id == R.id.loginFragment) {
                    navController.navigate(R.id.action_loginFragment_to_homeFragment)
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
