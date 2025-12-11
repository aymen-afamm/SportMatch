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
import com.example.matchingsport.databinding.FragmentEditPreferencesBinding
import com.example.matchingsport.ui.viewmodels.AuthViewModel
import com.example.matchingsport.ui.viewmodels.ProfileViewModel
import com.example.matchingsport.utils.Constants
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * EditPreferencesFragment allows users to set their search preferences.
 * Includes age range, distance, preferred sports, and location sharing.
 */
@AndroidEntryPoint
class EditPreferencesFragment : Fragment() {

    private lateinit var binding: FragmentEditPreferencesBinding
    private val profileViewModel: ProfileViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEditPreferencesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSliders()
        setupSportsChips()
        setupClickListeners()
        observeProfileState()
    }

    /**
     * Setup age and distance sliders.
     */
    private fun setupSliders() {
        binding.ageMinSlider.addOnChangeListener { _, value, _ ->
            profileViewModel.setPreferenceAgeMin(value.toInt())
            binding.ageMinValue.text = value.toInt().toString()
        }

        binding.ageMaxSlider.addOnChangeListener { _, value, _ ->
            profileViewModel.setPreferenceAgeMax(value.toInt())
            binding.ageMaxValue.text = value.toInt().toString()
        }

        binding.distanceSlider.addOnChangeListener { _, value, _ ->
            profileViewModel.setPreferenceDistance(value.toInt())
            binding.distanceValue.text = value.toInt().toString()
        }
    }

    /**
     * Setup preferred sports chips.
     */
    private fun setupSportsChips() {
        for (sport in Constants.AVAILABLE_SPORTS) {
            val chip = Chip(requireContext()).apply {
                text = sport
                isCheckable = true
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        profileViewModel.addPreferredSport(sport)
                    } else {
                        profileViewModel.removePreferredSport(sport)
                    }
                }
            }
            binding.preferredSportsChipGroup.addView(chip)
        }
    }

    /**
     * Setup button click listeners.
     */
    private fun setupClickListeners() {
        binding.locationSharingSwitch.setOnCheckedChangeListener { _, isChecked ->
            profileViewModel.setLocationSharing(isChecked)
        }

        binding.completeBtn.setOnClickListener {
            val userId = authViewModel.getCurrentUserId()
            if (userId != null && profileViewModel.validateProfile()) {
                profileViewModel.saveProfile(userId)
            }
        }

        binding.backBtn.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    /**
     * Observes profile state changes.
     */
    private fun observeProfileState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.profileState.observe(viewLifecycleOwner) { state ->
                    if (state.error != null) {
                        binding.errorMsg.text = state.error
                        binding.errorMsg.visibility = View.VISIBLE
                    } else {
                        binding.errorMsg.visibility = View.GONE
                    }

                    // Show loading state
                    if (state.isLoading) {
                        binding.completeBtn.isEnabled = false
                        binding.completeBtn.text = "Saving..."
                    } else {
                        binding.completeBtn.isEnabled = true
                        binding.completeBtn.text = "Complete Profile"
                    }

                    // Navigate on success
                    if (state.success) {
                        findNavController().navigate(
                            R.id.action_editPreferencesFragment_to_discoveryFragment
                        )
                    }
                }
            }
        }
    }
}

