package com.panotv.streaming.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.panotv.streaming.BuildConfig
import com.panotv.streaming.R
import com.panotv.streaming.data.local.PreferencesManager
import com.panotv.streaming.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var preferencesManager: PreferencesManager
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        preferencesManager = PreferencesManager(requireContext())
        
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        // Set current dark mode state
        binding.darkModeSwitch.isChecked = preferencesManager.isDarkModeEnabled()
        
        // Set app version
        binding.versionTextView.text = getString(R.string.about_version, BuildConfig.VERSION_NAME)
    }
    
    private fun setupClickListeners() {
        // Dark mode toggle
        binding.darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            preferencesManager.setDarkModeEnabled(isChecked)
            applyTheme(isChecked)
        }
        
        binding.darkModeLayout.setOnClickListener {
            binding.darkModeSwitch.isChecked = !binding.darkModeSwitch.isChecked
        }
        
        // About section
        binding.aboutLayout.setOnClickListener {
            showAboutDialog()
        }
        
        // Feedback
        binding.feedbackLayout.setOnClickListener {
            sendFeedback()
        }
        
        // Version info (easter egg - double tap to show debug info)
        var clickCount = 0
        binding.versionLayout.setOnClickListener {
            clickCount++
            if (clickCount >= 7) {
                showDebugInfo()
                clickCount = 0
            }
        }
    }
    
    private fun applyTheme(isDarkMode: Boolean) {
        val mode = if (isDarkMode) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }
    
    private fun showAboutDialog() {
        val aboutDialog = AboutDialogFragment()
        aboutDialog.show(parentFragmentManager, "about_dialog")
    }
    
    private fun sendFeedback() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf("support@panotv.com"))
            putExtra(Intent.EXTRA_SUBJECT, "PanoTV - Feedback")
            putExtra(
                Intent.EXTRA_TEXT,
                "Bonjour,\n\nVoici mes commentaires sur l'application PanoTV:\n\n" +
                "Version: ${BuildConfig.VERSION_NAME}\n" +
                "Android: ${android.os.Build.VERSION.RELEASE}\n" +
                "Appareil: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}\n\n"
            )
        }
        
        try {
            startActivity(intent)
        } catch (e: Exception) {
            // Fallback to web form or show message
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://panotv.com/feedback"))
            try {
                startActivity(webIntent)
            } catch (e: Exception) {
                // Show toast or dialog
            }
        }
    }
    
    private fun showDebugInfo() {
        val debugInfo = """
            Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})
            Build Type: ${BuildConfig.BUILD_TYPE}
            Android: ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})
            Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}
            Favorites: ${preferencesManager.getFavoriteChannels().size}
            Dark Mode: ${preferencesManager.isDarkModeEnabled()}
            First Launch: ${preferencesManager.isFirstLaunch()}
        """.trimIndent()
        
        val debugDialog = DebugInfoDialogFragment.newInstance(debugInfo)
        debugDialog.show(parentFragmentManager, "debug_dialog")
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}