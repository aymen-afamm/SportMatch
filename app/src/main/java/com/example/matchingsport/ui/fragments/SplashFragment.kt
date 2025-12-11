package com.example.matchingsport.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.matchingsport.R
import com.example.matchingsport.data.models.AuthState
import com.example.matchingsport.databinding.FragmentSplashBinding
import com.example.matchingsport.ui.viewmodels.AuthViewModel
import com.example.matchingsport.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * SplashFragment displays the app logo and loading indicator on app launch.
 * Checks authentication state and navigates to appropriate screen:
 * - If authenticated with complete profile → DiscoveryFragment
 * - If authenticated but incomplete profile → AgeVerificationFragment
 * - If not authenticated → LoginFragment
 */
@AndroidEntryPoint
class SplashFragment : Fragment() {

    private lateinit var binding: FragmentSplashBinding
    private val authViewModel: AuthViewModel by viewModels()

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Delay splash screen for 2 seconds, then navigate
        viewLifecycleOwner.lifecycleScope.launch {
            delay(2000)
            navigateBasedOnAuthState()
        }
    }

    /**
     * Navigates to appropriate screen based on user's authentication state.
     */
    private fun navigateBasedOnAuthState() {
        if (authViewModel.isUserAuthenticated()) {
            // User is authenticated
            if (sessionManager.isProfileComplete()) {
                // Profile complete - go to main discovery screen
                findNavController().navigate(R.id.action_splashFragment_to_discoveryFragment)
            } else {
                // Profile incomplete - go to age verification
                findNavController().navigate(R.id.action_splashFragment_to_ageVerificationFragment)
            }
        } else {
            // Not authenticated - go to login
            findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
        }
    }
}

