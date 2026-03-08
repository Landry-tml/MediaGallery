package com.example.mediagallery.ui.favorites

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
import com.example.mediagallery.databinding.FragmentFavoritesBinding

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FavoritesViewModel by viewModels()
    private lateinit var adapter: MediaAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MediaAdapter(
            onItemClick = { item, position ->
                if (item.isVideo) {
                    findNavController().navigate(
                        R.id.action_favorites_to_videoPlayer,
                        bundleOf("uri" to item.uri, "title" to item.name)
                    )
                } else {
                    val items = viewModel.favorites.value ?: return@MediaAdapter
                    val uris = items.filter { it.isImage }.map { it.uri }.toTypedArray()
                    val ids = items.filter { it.isImage }.map { it.id }.toLongArray()
                    val pos = uris.indexOf(item.uri).coerceAtLeast(0)
                    findNavController().navigate(
                        R.id.action_favorites_to_imageViewer,
                        bundleOf("uris" to uris, "position" to pos, "itemIds" to ids)
                    )
                }
            },
            onFavoriteClick = { item -> viewModel.removeFromFavorites(item) }
        )

        binding.rvFavorites.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = this@FavoritesFragment.adapter
        }

        viewModel.favorites.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            adapter.updateFavorites(items.map { it.id }.toSet())
            binding.tvEmptyState.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
