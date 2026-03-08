package com.example.mediagallery.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mediagallery.databinding.FragmentSettingsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences("gallery_prefs", android.content.Context.MODE_PRIVATE)

        // Taille de la grille
        val gridSizes = arrayOf("2 colonnes", "3 colonnes", "4 colonnes")
        val currentGrid = prefs.getInt("grid_size", 1)
        binding.tvGridSizeValue.text = gridSizes[currentGrid]

        binding.rowGridSize.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Taille de la grille")
                .setSingleChoiceItems(gridSizes, prefs.getInt("grid_size", 1)) { dialog, which ->
                    prefs.edit().putInt("grid_size", which).apply()
                    binding.tvGridSizeValue.text = gridSizes[which]
                    dialog.dismiss()
                    Toast.makeText(requireContext(), "Relancer la galerie pour appliquer", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        // Thème
        val themes = arrayOf("Sombre (défaut)", "Clair", "Système")
        val currentTheme = prefs.getInt("theme", 0)
        binding.tvThemeValue.text = themes[currentTheme]

        binding.rowTheme.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Thème")
                .setSingleChoiceItems(themes, prefs.getInt("theme", 0)) { dialog, which ->
                    prefs.edit().putInt("theme", which).apply()
                    binding.tvThemeValue.text = themes[which]
                    dialog.dismiss()
                    Toast.makeText(requireContext(), "Redémarrer l'app pour appliquer", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        // Afficher les vidéos
        binding.switchVideos.isChecked = prefs.getBoolean("show_videos", true)
        binding.switchVideos.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean("show_videos", checked).apply()
        }

        // À propos
        binding.rowAbout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("À propos de Media Gallery")
                .setMessage("Media Gallery v1.0\nDéveloppé avec Kotlin + Material Design 3\n\n© 2025 Mon Application")
                .setPositiveButton("Fermer", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
