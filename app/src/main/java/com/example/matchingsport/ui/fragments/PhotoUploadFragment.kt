package com.example.matchingsport.ui.fragments

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.matchingsport.R
import com.example.matchingsport.databinding.FragmentPhotoUploadBinding
import com.example.matchingsport.ui.adapters.PhotoPreviewAdapter
import com.example.matchingsport.ui.viewmodels.AuthViewModel
import com.example.matchingsport.ui.viewmodels.ProfileViewModel
import com.example.matchingsport.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * PhotoUploadFragment allows users to select and upload profile photos.
 * Supports multi-photo selection (1-5 photos) with compression and upload progress.
 */
@AndroidEntryPoint
class PhotoUploadFragment : Fragment() {

    private lateinit var binding: FragmentPhotoUploadBinding
    private val profileViewModel: ProfileViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var photoAdapter: PhotoPreviewAdapter

    @Inject
    lateinit var sessionManager: SessionManager

    private val pickPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { profileViewModel.addPhoto(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPhotoUploadBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeProfileState()
    }

    /**
     * Setup photos grid RecyclerView.
     */
    private fun setupRecyclerView() {
        photoAdapter = PhotoPreviewAdapter { uri ->
            profileViewModel.removePhoto(uri)
        }
        binding.photosGrid.apply {
            adapter = photoAdapter
            layoutManager = GridLayoutManager(requireContext(), 3)
        }
    }

    /**
     * Setup button click listeners.
     */
    private fun setupClickListeners() {
        binding.addPhotoBtn.setOnClickListener {
            pickPhotoLauncher.launch("image/*")
        }

        binding.nextBtn.setOnClickListener {
            val userId = authViewModel.getCurrentUserId()
            if (userId != null) {
                profileViewModel.uploadPhotos(userId)
            }
        }

        binding.backBtn.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    /**
     * Observes profile state and updates UI.
     */
    private fun observeProfileState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.profileState.observe(viewLifecycleOwner) { state ->
                    // Update photos grid
                    photoAdapter.submitList(state.photos)

                    // Update upload progress
                    if (state.isLoading) {
                        binding.uploadProgressContainer.visibility = View.VISIBLE
                        binding.uploadProgressBar.progress = state.uploadProgress
                        binding.uploadProgressText.text = "Uploading... ${state.uploadProgress}%"
                    } else {
                        binding.uploadProgressContainer.visibility = View.GONE
                    }

                    // Show errors
                    if (state.error != null) {
                        binding.errorMsg.text = state.error
                        binding.errorMsg.visibility = View.VISIBLE
                    } else {
                        binding.errorMsg.visibility = View.GONE
                    }

                    // Navigate on success
                    if (state.success && state.uploadProgress == 100) {
                        findNavController().navigate(
                            R.id.action_photoUploadFragment_to_editProfileFragment
                        )
                    }

                    // Disable next button if no photos
                    binding.nextBtn.isEnabled = state.photos.isNotEmpty() && !state.isLoading
                }
            }
        }
    }
}

