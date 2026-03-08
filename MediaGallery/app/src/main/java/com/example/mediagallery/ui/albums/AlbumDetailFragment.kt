package com.example.mediagallery.ui.albums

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
import com.example.mediagallery.databinding.FragmentAlbumDetailBinding

class AlbumDetailFragment : Fragment() {

    private var _binding: FragmentAlbumDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AlbumsViewModel by viewModels()
    private lateinit var mediaAdapter: MediaAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlbumDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bucketId = arguments?.getLong("bucketId") ?: return
        val albumName = arguments?.getString("albumName") ?: "Album"

        binding.tvAlbumTitle.text = albumName
        binding.btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        mediaAdapter = MediaAdapter(
            onItemClick = { item, _ ->
                if (item.isVideo) {
                    findNavController().navigate(
                        R.id.action_albumDetail_to_videoPlayer,
                        bundleOf("uri" to item.uri, "title" to item.name)
                    )
                } else {
                    val items = viewModel.albumMedia.value ?: return@MediaAdapter
                    val uris = items.filter { it.isImage }.map { it.uri }.toTypedArray()
                    val ids = items.filter { it.isImage }.map { it.id }.toLongArray()
                    val pos = uris.indexOf(item.uri).coerceAtLeast(0)
                    findNavController().navigate(
                        R.id.action_albumDetail_to_imageViewer,
                        bundleOf("uris" to uris, "position" to pos, "itemIds" to ids)
                    )
                }
            },
            onFavoriteClick = {}
        )

        binding.rvMedia.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = mediaAdapter
        }

        viewModel.albumMedia.observe(viewLifecycleOwner) { items ->
            mediaAdapter.submitList(items)
            binding.tvCount.text = "${items.size} éléments"
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.loadAlbumMedia(bucketId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
