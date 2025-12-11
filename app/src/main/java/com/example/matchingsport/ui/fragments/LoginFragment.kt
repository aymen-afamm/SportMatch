package com.example.matchingsport.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.matchingsport.R
import com.example.matchingsport.data.models.AuthState
import com.example.matchingsport.databinding.FragmentLoginBinding
import com.example.matchingsport.ui.viewmodels.AuthViewModel
import com.example.matchingsport.utils.SessionManager
import com.example.matchingsport.utils.ValidationUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * LoginFragment handles user login with email and password.
 * Validates input, calls AuthViewModel to authenticate, and navigates on success.
 */
@AndroidEntryPoint
class LoginFragment : Fragment() {

    private lateinit var binding: FragmentLoginBinding
    private val authViewModel: AuthViewModel by viewModels()

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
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
        binding.loginBtn.setOnClickListener {
            performLogin()
        }

        binding.signUpTv.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_signUpFragment)
        }

        binding.forgotPasswordTv.setOnClickListener {
            // TODO: Implement forgot password flow
            Toast.makeText(requireContext(), "Feature coming soon", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Validates input and initiates login.
     */
    private fun performLogin() {
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString()

        // Validate inputs
        if (!ValidationUtil.isValidEmail(email)) {
            binding.errorMsg.text = getString(R.string.error_invalid_email)
            binding.errorMsg.visibility = View.VISIBLE
            return
        }

        if (!ValidationUtil.isValidPassword(password)) {
            binding.errorMsg.text = getString(R.string.error_invalid_password)
            binding.errorMsg.visibility = View.VISIBLE
            return
        }

        binding.errorMsg.visibility = View.GONE

        // Attempt login
        authViewModel.loginUser(email, password)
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
                            binding.loginBtn.isEnabled = false
                        }
                        is AuthState.Authenticated -> {
                            binding.progressBar.visibility = View.GONE
                            sessionManager.saveUserSession(
                                state.userId,
                                binding.emailInput.text.toString(),
                                ""
                            )
                            findNavController().navigate(R.id.action_loginFragment_to_ageVerificationFragment)
                        }
                        is AuthState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.loginBtn.isEnabled = true
                            binding.errorMsg.text = state.message
                            binding.errorMsg.visibility = View.VISIBLE
                        }
                        else -> {
                            binding.progressBar.visibility = View.GONE
                            binding.loginBtn.isEnabled = true
                        }
                    }
                }
            }
        }
    }
}

