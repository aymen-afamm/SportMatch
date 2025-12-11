package com.example.matchingsport.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.matchingsport.R
import com.example.matchingsport.data.models.AuthState
import com.example.matchingsport.databinding.FragmentSignupBinding
import com.example.matchingsport.ui.viewmodels.AuthViewModel
import com.example.matchingsport.utils.SessionManager
import com.example.matchingsport.utils.ValidationUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * SignUpFragment handles user registration with email, password, and name.
 * Validates inputs, calls AuthViewModel to register, and navigates on success.
 */
@AndroidEntryPoint
class SignUpFragment : Fragment() {

    private lateinit var binding: FragmentSignupBinding
    private val authViewModel: AuthViewModel by viewModels()

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeAuthState()
    }

    /**
     * Setup button click listeners.
     */
    private fun setupClickListeners() {
        binding.signUpBtn.setOnClickListener {
            performSignUp()
        }

        binding.loginTv.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    /**
     * Validates input and initiates sign up.
     */
    private fun performSignUp() {
        val name = binding.nameInput.text.toString().trim()
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString()
        val confirmPassword = binding.confirmPasswordInput.text.toString()

        // Validate inputs
        if (!ValidationUtil.isValidName(name)) {
            binding.errorMsg.text = getString(R.string.error_invalid_name)
            binding.errorMsg.visibility = View.VISIBLE
            return
        }

        if (!ValidationUtil.isValidEmail(email)) {
            binding.errorMsg.text = getString(R.string.error_invalid_email)
            binding.errorMsg.visibility = View.VISIBLE
            return
        }

        if (!ValidationUtil.isValidPassword(password)) {
            binding.errorMsg.text = getString(R.string.error_weak_password)
            binding.errorMsg.visibility = View.VISIBLE
            return
        }

        if (password != confirmPassword) {
            binding.errorMsg.text = getString(R.string.error_password_mismatch)
            binding.errorMsg.visibility = View.VISIBLE
            return
        }

        if (!binding.termsCheckbox.isChecked) {
            binding.errorMsg.text = getString(R.string.error_terms_not_accepted)
            binding.errorMsg.visibility = View.VISIBLE
            return
        }

        binding.errorMsg.visibility = View.GONE

        // Attempt sign up
        authViewModel.registerUser(email, password, name)
    }

    /**
     * Observes authentication state and responds to changes.
     */
    private fun observeAuthState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.authState.observe(viewLifecycleOwner) { state ->
                    when (state) {
                        is AuthState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.signUpBtn.isEnabled = false
                        }
                        is AuthState.Authenticated -> {
                            binding.progressBar.visibility = View.GONE
                            sessionManager.saveUserSession(
                                state.userId,
                                binding.emailInput.text.toString(),
                                binding.nameInput.text.toString()
                            )
                            findNavController().navigate(R.id.action_signUpFragment_to_ageVerificationFragment)
                        }
                        is AuthState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.signUpBtn.isEnabled = true
                            binding.errorMsg.text = state.message
                            binding.errorMsg.visibility = View.VISIBLE
                        }
                        else -> {
                            binding.progressBar.visibility = View.GONE
                            binding.signUpBtn.isEnabled = true
                        }
                    }
                }
            }
        }
    }
}

