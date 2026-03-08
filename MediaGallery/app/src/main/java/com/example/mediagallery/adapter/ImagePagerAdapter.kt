package com.example.mediagallery.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.mediagallery.R
import com.example.mediagallery.data.model.MediaItem
import com.example.mediagallery.databinding.ItemImagePagerBinding

/**
 * Adapter for full-screen swipeable image viewer (ViewPager2).
 */
class ImagePagerAdapter(
    private val items: List<MediaItem>
) : RecyclerView.Adapter<ImagePagerAdapter.ImageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val binding = ItemImagePagerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ImageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ImageViewHolder(private val binding: ItemImagePagerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MediaItem) {
            Glide.with(binding.photoView)
                .load(Uri.parse(item.uri))
                .transition(DrawableTransitionOptions.withCrossFade(300))
                .placeholder(R.drawable.ic_image_placeholder)
                .into(binding.photoView)
        }
    }
}
