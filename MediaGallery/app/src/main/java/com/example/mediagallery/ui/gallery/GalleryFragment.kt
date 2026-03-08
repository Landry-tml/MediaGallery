package com.example.mediagallery.ui.gallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mediagallery.R
import com.example.mediagallery.adapter.MediaAdapter
import com.example.mediagallery.databinding.FragmentGalleryBinding
import com.google.android.material.chip.Chip

class GalleryFragment : Fragment() {

    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: GalleryViewModel by viewModels()
    private lateinit var mediaAdapter: MediaAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFilterChips()
        setupSortMenu()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        mediaAdapter = MediaAdapter(
            onItemClick = { item, position ->
                if (item.isVideo) {
                    findNavController().navigate(
                        R.id.action_gallery_to_videoPlayer,
                        bundleOf("uri" to item.uri, "title" to item.name)
                    )
                } else {
                    val uris = viewModel.mediaItems.value
                        ?.filter { it.isImage }
                        ?.map { it.uri }
                        ?.toTypedArray() ?: arrayOf(item.uri)
                    val imagePosition = uris.indexOf(item.uri).coerceAtLeast(0)
                    findNavController().navigate(
                        R.id.action_gallery_to_imageViewer,
                        bundleOf("uris" to uris, "position" to imagePosition, "itemIds" to
                            viewModel.mediaItems.value?.filter { it.isImage }?.map { it.id }?.toLongArray())
                    )
                }
            },
            onFavoriteClick = { item -> viewModel.toggleFavorite(item) }
        )

        binding.rvMedia.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = mediaAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupFilterChips() {
        binding.chipAll.setOnClickListener { viewModel.setFilter(MediaFilter.ALL) }
        binding.chipImages.setOnClickListener { viewModel.setFilter(MediaFilter.IMAGES) }
        binding.chipVideos.setOnClickListener { viewModel.setFilter(MediaFilter.VIDEOS) }
    }

    private fun setupSortMenu() {
        binding.btnSort.setOnClickListener {
            val popup = android.widget.PopupMenu(requireContext(), binding.btnSort)
            popup.menu.apply {
                add(0, 0, 0, "Date (Plus récent)")
                add(0, 1, 1, "Date (Plus ancien)")
                add(0, 2, 2, "Nom (A-Z)")
                add(0, 3, 3, "Taille (Plus grand)")
            }
            popup.setOnMenuItemClickListener { menuItem ->
                viewModel.setSortOrder(
                    when (menuItem.itemId) {
                        0 -> SortOrder.DATE_DESC
                        1 -> SortOrder.DATE_ASC
                        2 -> SortOrder.NAME_ASC
                        3 -> SortOrder.SIZE_DESC
                        else -> SortOrder.DATE_DESC
                    }
                )
                true
            }
            popup.show()
        }
    }

    private fun observeViewModel() {
        viewModel.mediaItems.observe(viewLifecycleOwner) { items ->
            mediaAdapter.submitList(items)
            binding.tvEmptyState.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.favoriteIds.observe(viewLifecycleOwner) { ids ->
            mediaAdapter.updateFavorites(ids)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
