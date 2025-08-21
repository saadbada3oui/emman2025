package com.panotv.app.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.panotv.app.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: SettingsViewModel
    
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
        
        setupViewModel()
        setupUI()
        observeData()
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[SettingsViewModel::class.java]
    }
    
    private fun setupUI() {
        binding.darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setDarkMode(isChecked)
        }
        
        binding.aboutButton.setOnClickListener {
            // Show about dialog
            showAboutDialog()
        }
        
        binding.feedbackButton.setOnClickListener {
            // Open feedback form
            openFeedback()
        }
    }
    
    private fun observeData() {
        viewModel.isDarkMode.observe(viewLifecycleOwner) { isDarkMode ->
            binding.darkModeSwitch.isChecked = isDarkMode
        }
        
        viewModel.appVersion.observe(viewLifecycleOwner) { version ->
            binding.versionText.text = version
        }
    }
    
    private fun showAboutDialog() {
        // Implementation for about dialog
    }
    
    private fun openFeedback() {
        // Implementation for feedback
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}