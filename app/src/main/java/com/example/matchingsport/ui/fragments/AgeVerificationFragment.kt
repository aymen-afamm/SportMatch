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
import com.example.matchingsport.databinding.FragmentAgeVerificationBinding
import com.example.matchingsport.ui.viewmodels.ProfileViewModel
import com.google.android.material.datepicker.MaterialDatePicker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * AgeVerificationFragment prompts user to enter their date of birth.
 * Validates that user is at least 18 years old before proceeding.
 */
@AndroidEntryPoint
class AgeVerificationFragment : Fragment() {

    private lateinit var binding: FragmentAgeVerificationBinding
    private val profileViewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAgeVerificationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeProfileState()
    }

    /**
     * Setup button click listeners.
     */
    private fun setupClickListeners() {
        binding.datePickerBtn.setOnClickListener {
            showDatePicker()
        }

        binding.nextBtn.setOnClickListener {
            if (profileViewModel.validateAge()) {
                findNavController().navigate(
                    R.id.action_ageVerificationFragment_to_photoUploadFragment
                )
            }
        }

        binding.backBtn.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    /**
     * Shows MaterialDatePicker for date selection.
     */
    private fun showDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitle("Select your birth date")
            .setSelection(MaterialDatePicker.todayInUtcMillis())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            profileViewModel.setDateOfBirth(selection)
        }

        datePicker.show(childFragmentManager, datePicker.toString())
    }

    /**
     * Observes profile state changes and updates UI.
     */
    private fun observeProfileState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.profileState.observe(viewLifecycleOwner) { state ->
                    if (state.dateOfBirth != 0L) {
                        val sdf = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
                        val dateStr = sdf.format(Date(state.dateOfBirth))
                        binding.datePickerBtn.text = dateStr
                        binding.ageDisplay.text = "${state.age} years old"
                        binding.ageDisplay.visibility = View.VISIBLE
                    }

                    if (state.error != null) {
                        binding.errorMsg.text = state.error
                        binding.errorMsg.visibility = View.VISIBLE
                    } else {
                        binding.errorMsg.visibility = View.GONE
                    }

                    binding.nextBtn.isEnabled = state.age >= 18
                }
            }
        }
    }
}

