package com.example.mediagallery.ui.imageviewer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.mediagallery.adapter.ImagePagerAdapter
import com.example.mediagallery.data.model.MediaItem
import com.example.mediagallery.databinding.FragmentImageViewerBinding

class ImageViewerFragment : Fragment() {

    private var _binding: FragmentImageViewerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentImageViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val uris = arguments?.getStringArray("uris") ?: emptyArray()
        val ids = arguments?.getLongArray("itemIds") ?: LongArray(uris.size) { it.toLong() }
        val startPosition = arguments?.getInt("position") ?: 0

        val items = uris.mapIndexed { i, uri ->
            MediaItem(
                id = if (i < ids.size) ids[i] else i.toLong(),
                uri = uri,
                name = uri.substringAfterLast("/"),
                mimeType = "image/jpeg",
                size = 0, dateAdded = 0, dateModified = 0,
                bucketId = 0, bucketName = "", width = 0, height = 0
            )
        }

        val adapter = ImagePagerAdapter(items)
        binding.viewPager.adapter = adapter
        binding.viewPager.setCurrentItem(startPosition, false)

        // Compteur
        binding.tvCounter.text = "${startPosition + 1} / ${items.size}"
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.tvCounter.text = "${position + 1} / ${items.size}"
            }
        })

        // Bouton retour
        binding.btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        // Affichage plein écran (masquer bars au tap)
        binding.viewPager.setOnClickListener {
            val isVisible = binding.tvCounter.visibility == View.VISIBLE
            binding.tvCounter.visibility = if (isVisible) View.GONE else View.VISIBLE
            binding.btnBack.visibility = if (isVisible) View.GONE else View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
