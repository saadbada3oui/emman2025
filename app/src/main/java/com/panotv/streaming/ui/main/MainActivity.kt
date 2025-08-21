package com.panotv.streaming.ui.main

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.panotv.streaming.R
import com.panotv.streaming.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupNavigation()
        setupUI()
    }
    
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_activity_main) as NavHostFragment
        navController = navHostFragment.navController
        
        // Setup the bottom navigation with NavController
        binding.navView.setupWithNavController(navController)
        
        // Configure top-level destinations (fragments that don't show back button)
        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.navigation_home, R.id.navigation_favorites, R.id.navigation_settings)
        )
        
        // Hide action bar since we're using custom toolbar
        supportActionBar?.hide()
        
        // Listen for navigation changes to show/hide bottom nav
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.navigation_home,
                R.id.navigation_favorites,
                R.id.navigation_settings -> {
                    binding.navView.visibility = View.VISIBLE
                }
                else -> {
                    binding.navView.visibility = View.GONE
                }
            }
        }
    }
    
    private fun setupUI() {
        // Set status bar color
        window.statusBarColor = getColor(R.color.primary_dark_blue)
        
        // Make status bar icons light (for dark background)
        window.decorView.systemUiVisibility = 
            window.decorView.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
    
    fun hideBottomNavigation() {
        binding.navView.visibility = View.GONE
    }
    
    fun showBottomNavigation() {
        binding.navView.visibility = View.VISIBLE
    }
}