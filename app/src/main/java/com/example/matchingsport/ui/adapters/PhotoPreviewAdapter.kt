package com.example.matchingsport.ui.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.matchingsport.databinding.ItemPhotoPreviewBinding

/**
 * Adapter for displaying preview of selected photos in a grid.
 * Allows deletion of photos via click listener.
 */
class PhotoPreviewAdapter(
    private val onDeleteClick: (Uri) -> Unit
) : ListAdapter<Uri, PhotoPreviewAdapter.PhotoViewHolder>(PhotoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val binding = ItemPhotoPreviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PhotoViewHolder(binding, onDeleteClick)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /**
     * ViewHolder for individual photo preview.
     */
    class PhotoViewHolder(
        private val binding: ItemPhotoPreviewBinding,
        private val onDeleteClick: (Uri) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(photoUri: Uri) {
            // Load photo using Coil
            binding.photoImage.load(photoUri)

            // Delete button click listener
            binding.deleteBtn.setOnClickListener {
                onDeleteClick(photoUri)
            }
        }
    }

    /**
     * DiffUtil callback for efficient list updates.
     */
    class PhotoDiffCallback : DiffUtil.ItemCallback<Uri>() {
        override fun areItemsTheSame(oldItem: Uri, newItem: Uri) = oldItem == newItem
        override fun areContentsTheSame(oldItem: Uri, newItem: Uri) = oldItem == newItem
    }
}

