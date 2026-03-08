package com.example.mediagallery.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.mediagallery.R
import com.example.mediagallery.data.model.MediaItem
import com.example.mediagallery.databinding.ItemMediaGridBinding
import java.util.concurrent.TimeUnit

class MediaAdapter(
    private val onItemClick: (MediaItem, Int) -> Unit,
    private val onFavoriteClick: (MediaItem) -> Unit,
    private val onLongClick: (MediaItem) -> Unit = {}
) : ListAdapter<MediaItem, MediaAdapter.MediaViewHolder>(DIFF_CALLBACK) {

    private var favoriteIds: Set<Long> = emptySet()

    fun updateFavorites(ids: Set<Long>) {
        favoriteIds = ids
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MediaViewHolder {
        val binding = ItemMediaGridBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MediaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MediaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MediaViewHolder(private val binding: ItemMediaGridBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MediaItem) {
            val isFav = item.id in favoriteIds

            // Charger la miniature avec Glide
            Glide.with(binding.ivThumbnail)
                .load(Uri.parse(item.uri))
                .centerCrop()
                .transition(DrawableTransitionOptions.withCrossFade(200))
                .placeholder(R.drawable.ic_image_placeholder)
                .into(binding.ivThumbnail)

            // Badge vidéo
            if (item.isVideo) {
                binding.tvDuration.visibility = View.VISIBLE
                binding.ivVideoIcon.visibility = View.VISIBLE
                binding.tvDuration.text = formatDuration(item.duration)
            } else {
                binding.tvDuration.visibility = View.GONE
                binding.ivVideoIcon.visibility = View.GONE
            }

            // Bouton favori
            binding.ibFavorite.setImageResource(
                if (isFav) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline
            )

            binding.ibFavorite.setOnClickListener { onFavoriteClick(item) }
            binding.root.setOnClickListener { onItemClick(item, bindingAdapterPosition) }
            binding.root.setOnLongClickListener { onLongClick(item); true }
        }

        private fun formatDuration(ms: Long): String {
            val minutes = TimeUnit.MILLISECONDS.toMinutes(ms)
            val seconds = TimeUnit.MILLISECONDS.toSeconds(ms) % 60
            return String.format("%d:%02d", minutes, seconds)
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<MediaItem>() {
            override fun areItemsTheSame(old: MediaItem, new: MediaItem) = old.id == new.id
            override fun areContentsTheSame(old: MediaItem, new: MediaItem) =
                old == new && old.isFavorite == new.isFavorite
        }
    }
}
