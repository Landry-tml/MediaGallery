package com.example.mediagallery.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.mediagallery.R
import com.example.mediagallery.data.model.Album
import com.example.mediagallery.databinding.ItemAlbumBinding

class AlbumAdapter(
    private val onAlbumClick: (Album) -> Unit
) : ListAdapter<Album, AlbumAdapter.AlbumViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlbumViewHolder {
        val binding = ItemAlbumBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AlbumViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlbumViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AlbumViewHolder(private val binding: ItemAlbumBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(album: Album) {
            binding.tvAlbumName.text = album.name
            binding.tvMediaCount.text = binding.root.context
                .getString(R.string.album_count, album.mediaCount)

            Glide.with(binding.ivCover)
                .load(Uri.parse(album.coverUri))
                .centerCrop()
                .transition(DrawableTransitionOptions.withCrossFade(200))
                .placeholder(R.drawable.ic_image_placeholder)
                .into(binding.ivCover)

            binding.root.setOnClickListener { onAlbumClick(album) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Album>() {
            override fun areItemsTheSame(old: Album, new: Album) = old.id == new.id
            override fun areContentsTheSame(old: Album, new: Album) = old == new
        }
    }
}
