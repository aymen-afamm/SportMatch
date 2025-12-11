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
import com.example.matchingsport.databinding.FragmentEditProfileBinding
import com.example.matchingsport.ui.viewmodels.ProfileViewModel
import com.example.matchingsport.utils.Constants
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * EditProfileFragment allows users to enter their bio, gender, and sports interests.
 */
@AndroidEntryPoint
class EditProfileFragment : Fragment() {

    private lateinit var binding: FragmentEditProfileBinding
    private val profileViewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSportsChips()
        setupClickListeners()
        observeProfileState()
    }

    /**
     * Setup sports chips.
     */
    private fun setupSportsChips() {
        for (sport in Constants.AVAILABLE_SPORTS) {
            val chip = Chip(requireContext()).apply {
                text = sport
                isCheckable = true
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        profileViewModel.addSport(sport)
                    } else {
                        profileViewModel.removeSport(sport)
                    }
                }
            }
            binding.sportsChipGroup.addView(chip)
        }
    }

    /**
     * Setup button click listeners.
     */
    private fun setupClickListeners() {
        binding.bioInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                profileViewModel.setBio(s.toString())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        binding.genderGroup.setOnCheckedChangeListener { _, checkedId ->
            val gender = when (checkedId) {
                R.id.maleRadio -> "male"
                R.id.femaleRadio -> "female"
                R.id.otherRadio -> "other"
                else -> ""
            }
            if (gender.isNotEmpty()) {
                profileViewModel.setGender(gender)
            }
        }

        binding.interestedInGroup.setOnCheckedChangeListener { _, checkedId ->
            val interestedIn = when (checkedId) {
                R.id.menRadio -> "male"
                R.id.womenRadio -> "female"
                R.id.bothRadio -> "both"
                else -> ""
            }
            if (interestedIn.isNotEmpty()) {
                profileViewModel.setInterestedIn(interestedIn)
            }
        }

        binding.nextBtn.setOnClickListener {
            findNavController().navigate(
                R.id.action_editProfileFragment_to_editPreferencesFragment
            )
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

                    // Enable next button if required fields are filled
                    binding.nextBtn.isEnabled = state.bio.isNotEmpty() &&
                            state.gender.isNotEmpty() &&
                            state.interestedIn.isNotEmpty() &&
                            state.selectedSports.isNotEmpty()
                }
            }
        }
    }
}

